package de.familienplaner.family;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Photo of a family member, stored in the database (decision 0002) so that deleting the member removes it
 * completely (NFA-32).
 */
@Entity
@Table(name = "member_photo")
public class MemberPhoto {

    @Id
    @Column(name = "member_id")
    private Long memberId;

    @Column(name = "content_type", nullable = false, length = 50)
    private String contentType;

    @Column(nullable = false)
    private byte[] content;

    protected MemberPhoto() {
        // for JPA
    }

    public MemberPhoto(Long memberId, String contentType, byte[] content) {
        this.memberId = memberId;
        this.contentType = contentType;
        this.content = content;
    }

    public Long getMemberId() {
        return memberId;
    }

    public String getContentType() {
        return contentType;
    }

    public byte[] getContent() {
        return content;
    }

    public void replace(String contentType, byte[] content) {
        this.contentType = contentType;
        this.content = content;
    }
}
