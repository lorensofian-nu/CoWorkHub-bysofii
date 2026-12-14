package com.coworkhub.persistence.repository;

import com.coworkhub.persistence.entity.Member;
import com.coworkhub.persistence.entity.MemberStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {

    List<Member> findByFullNameContainingIgnoreCaseOrderByFullNameAsc(String nombre);

    List<Member> findByStatusOrderByFullNameAsc(MemberStatus status);

    List<Member> findByStatusAndFullNameContainingIgnoreCaseOrderByFullNameAsc(MemberStatus status, String nombre);

    List<Member> findAllByOrderByFullNameAsc();

    Optional<Member> findByEmailIgnoreCase(String email);

    Optional<Member> findByDocumentNumber(String documentNumber);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    boolean existsByDocumentNumber(String documentNumber);

    long countByPlanId(Long planId);
}
