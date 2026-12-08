package de.familienplaner.family;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface MemberPhotoRepository extends JpaRepository<MemberPhoto, Long> {

    /** IDs of the given members that have a photo, without loading the images. */
    @Query("select p.memberId from MemberPhoto p where p.memberId in :memberIds")
    List<Long> findMemberIdsWithPhoto(Collection<Long> memberIds);
}
