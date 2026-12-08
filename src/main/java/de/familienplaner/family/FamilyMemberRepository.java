package de.familienplaner.family;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FamilyMemberRepository extends JpaRepository<FamilyMember, Long> {

    List<FamilyMember> findAllByOrderByRoleDescCreatedAtAsc();

    long countByRole(MemberRole role);

    boolean existsByColor(MemberColor color);

    boolean existsByColorAndIdNot(MemberColor color, Long id);
}
