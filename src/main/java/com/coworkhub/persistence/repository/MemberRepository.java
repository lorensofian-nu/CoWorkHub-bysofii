package com.coworkhub.persistence.repository;

import com.coworkhub.persistence.entity.Member;
import com.coworkhub.persistence.entity.MemberStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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

    // FETCH JOIN de plan y cuenta: listar miembros sin problema N+1 (modulo 04).
    @Query("SELECT m FROM Member m JOIN FETCH m.plan LEFT JOIN FETCH m.userAccount ORDER BY m.fullName")
    List<Member> findAllWithPlanAndAccount();

    @Query("SELECT m FROM Member m JOIN FETCH m.plan LEFT JOIN FETCH m.userAccount "
            + "WHERE m.status = :status ORDER BY m.fullName")
    List<Member> findByStatusWithPlanAndAccount(@Param("status") MemberStatus status);

    @Query("SELECT m FROM Member m JOIN FETCH m.plan LEFT JOIN FETCH m.userAccount "
            + "WHERE LOWER(m.fullName) LIKE LOWER(CONCAT('%', :nombre, '%')) ORDER BY m.fullName")
    List<Member> findByNombreWithPlanAndAccount(@Param("nombre") String nombre);

    @Query("SELECT m FROM Member m JOIN FETCH m.plan LEFT JOIN FETCH m.userAccount "
            + "WHERE m.status = :status AND LOWER(m.fullName) LIKE LOWER(CONCAT('%', :nombre, '%')) "
            + "ORDER BY m.fullName")
    List<Member> findByStatusAndNombreWithPlanAndAccount(@Param("status") MemberStatus status,
                                                           @Param("nombre") String nombre);

    @Query("SELECT m FROM Member m JOIN FETCH m.plan LEFT JOIN FETCH m.userAccount WHERE m.id = :id")
    Optional<Member> findByIdWithPlanAndAccount(@Param("id") Long id);
}
