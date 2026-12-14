package com.coworkhub.business.service.impl;

import com.coworkhub.business.exception.BadRequestException;
import com.coworkhub.business.exception.ConflictException;
import com.coworkhub.business.exception.NotFoundException;
import com.coworkhub.business.service.CurrentUserService;
import com.coworkhub.business.service.MemberService;
import com.coworkhub.persistence.entity.BookingStatus;
import com.coworkhub.persistence.entity.Member;
import com.coworkhub.persistence.entity.MemberStatus;
import com.coworkhub.persistence.entity.MembershipPlan;
import com.coworkhub.persistence.entity.Role;
import com.coworkhub.persistence.entity.UserAccount;
import com.coworkhub.persistence.repository.BookingRepository;
import com.coworkhub.persistence.repository.MemberRepository;
import com.coworkhub.persistence.repository.MembershipPlanRepository;
import com.coworkhub.persistence.repository.UserAccountRepository;
import com.coworkhub.presentation.dto.ConsumptionResponse;
import com.coworkhub.presentation.dto.MemberRequest;
import com.coworkhub.presentation.dto.MemberResponse;
import com.coworkhub.presentation.dto.MemberUpdateRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.YearMonth;
import java.util.List;

@Service
public class MemberServiceImpl implements MemberService {

    private static final List<BookingStatus> ESTADOS_CONSUMO =
            List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED, BookingStatus.COMPLETED);

    private final MemberRepository memberRepository;
    private final UserAccountRepository userAccountRepository;
    private final MembershipPlanRepository planRepository;
    private final BookingRepository bookingRepository;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUserService currentUserService;
    private final Clock clock;

    public MemberServiceImpl(MemberRepository memberRepository, UserAccountRepository userAccountRepository,
                             MembershipPlanRepository planRepository, BookingRepository bookingRepository,
                             PasswordEncoder passwordEncoder, CurrentUserService currentUserService, Clock clock) {
        this.memberRepository = memberRepository;
        this.userAccountRepository = userAccountRepository;
        this.planRepository = planRepository;
        this.bookingRepository = bookingRepository;
        this.passwordEncoder = passwordEncoder;
        this.currentUserService = currentUserService;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MemberResponse> listar(String nombre, MemberStatus estado) {
        boolean hayNombre = nombre != null && !nombre.isBlank();
        List<Member> miembros;
        if (hayNombre && estado != null) {
            miembros = memberRepository.findByStatusAndNombreWithPlanAndAccount(estado, nombre.trim());
        } else if (estado != null) {
            miembros = memberRepository.findByStatusWithPlanAndAccount(estado);
        } else if (hayNombre) {
            miembros = memberRepository.findByNombreWithPlanAndAccount(nombre.trim());
        } else {
            miembros = memberRepository.findAllWithPlanAndAccount();
        }
        // La cuenta ya viene cargada con FETCH JOIN: no se consulta el usuario por miembro.
        return miembros.stream()
                .map(m -> MemberResponse.from(m, m.getUserAccount() == null ? null : m.getUserAccount().getUsername()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MemberResponse obtenerPorId(Long id) {
        currentUserService.verificarMiembroPropio(id);
        Member member = memberRepository.findByIdWithPlanAndAccount(id)
                .orElseThrow(() -> new NotFoundException("El miembro no existe"));
        return MemberResponse.from(member, member.getUserAccount() == null ? null : member.getUserAccount().getUsername());
    }

    @Override
    @Transactional
    public MemberResponse crear(MemberRequest request) {
        MembershipPlan plan = buscarPlan(request.planId());
        if (memberRepository.existsByDocumentNumber(request.documentNumber().trim())) {
            throw new ConflictException("Ya existe un miembro con ese documento", "RN-11");
        }
        if (memberRepository.findByEmailIgnoreCase(request.email().trim()).isPresent()) {
            throw new ConflictException("Ya existe un miembro con ese email", "RN-11");
        }
        if (userAccountRepository.existsByUsernameIgnoreCase(request.username().trim())) {
            throw new ConflictException("Ya existe un usuario con ese nombre", "RN-11");
        }
        Member member = new Member();
        member.setDocumentNumber(request.documentNumber().trim());
        member.setFullName(request.fullName().trim());
        member.setEmail(request.email().trim());
        member.setStatus(MemberStatus.ACTIVE);
        member.setPlan(plan);
        Member guardado = memberRepository.save(member);

        // Al registrar el miembro se crea tambien su cuenta de acceso (rol MEMBER).
        UserAccount cuenta = new UserAccount();
        cuenta.setUsername(request.username().trim());
        cuenta.setPassword(passwordEncoder.encode(request.password()));
        cuenta.setRole(Role.MEMBER);
        cuenta.setMember(guardado);
        userAccountRepository.save(cuenta);

        return MemberResponse.from(guardado, cuenta.getUsername());
    }

    @Override
    @Transactional
    public MemberResponse actualizar(Long id, MemberUpdateRequest request) {
        Member member = buscar(id);
        MembershipPlan plan = buscarPlan(request.planId());
        if (memberRepository.existsByEmailIgnoreCaseAndIdNot(request.email().trim(), id)) {
            throw new ConflictException("Ya existe un miembro con ese email", "RN-11");
        }
        member.setFullName(request.fullName().trim());
        member.setEmail(request.email().trim());
        member.setPlan(plan);
        return MemberResponse.from(member, usernameDe(member));
    }

    @Override
    @Transactional
    public MemberResponse suspender(Long id) {
        Member member = buscar(id);
        member.setStatus(MemberStatus.SUSPENDED);
        return MemberResponse.from(member, usernameDe(member));
    }

    @Override
    @Transactional
    public MemberResponse activar(Long id) {
        Member member = buscar(id);
        member.setStatus(MemberStatus.ACTIVE);
        return MemberResponse.from(member, usernameDe(member));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        buscar(id);
        if (bookingRepository.countByMemberId(id) > 0) {
            throw new ConflictException("No se puede eliminar un miembro que tiene reservas", "RN-12");
        }
        userAccountRepository.findByMemberId(id).ifPresent(userAccountRepository::delete);
        memberRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public ConsumptionResponse consumo(Long id, String mes) {
        currentUserService.verificarMiembroPropio(id);
        Member member = buscar(id);
        YearMonth yearMonth = parsearMes(mes);

        BigDecimal usadas = bookingRepository.findByMemberIdAndStatusInAndStartTimeBetweenOrderByStartTimeAsc(
                        id, ESTADOS_CONSUMO,
                        yearMonth.atDay(1).atStartOfDay(),
                        yearMonth.atEndOfMonth().atTime(23, 59, 59))
                .stream()
                .map(b -> BigDecimal.valueOf(Duration.between(b.getStartTime(), b.getEndTime()).toMinutes()))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(60));

        BigDecimal incluidas = BigDecimal.valueOf(member.getPlan().getIncludedHoursPerMonth());
        BigDecimal restantes = incluidas.subtract(usadas).max(BigDecimal.ZERO);
        BigDecimal excedentes = usadas.subtract(incluidas).max(BigDecimal.ZERO);
        return new ConsumptionResponse(id, yearMonth.toString(), incluidas, usadas, restantes, excedentes);
    }

    private YearMonth parsearMes(String mes) {
        if (mes == null || mes.isBlank()) {
            return YearMonth.now(clock);
        }
        try {
            return YearMonth.parse(mes.trim());
        } catch (RuntimeException e) {
            throw new BadRequestException("El parametro mes debe tener formato yyyy-MM");
        }
    }

    private String usernameDe(Member member) {
        return userAccountRepository.findByMemberId(member.getId())
                .map(UserAccount::getUsername)
                .orElse(null);
    }

    private MembershipPlan buscarPlan(Long id) {
        return planRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("El plan de membresia no existe"));
    }

    private Member buscar(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("El miembro no existe"));
    }
}
