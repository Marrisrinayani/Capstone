package org.example.crop_d.entity;

import org.example.crop_d.enums.DocumentType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClaimDocumentTest {

    @Test
    void testClaimDocumentBuilderAndGetters() {
        Claim claim = Claim.builder().claimId(1L).build();
        User uploader = User.builder().userId(2L).build();

        ClaimDocument doc = ClaimDocument.builder()
                .documentId(50L)
                .claim(claim)
                .documentType(DocumentType.DAMAGE_PHOTO)
                .documentName("field_damage_1.jpg")
                .documentUrl("/uploads/claims/2023/07/field_damage_1.jpg")
                .fileSize(2048576L)
                .uploadedBy(uploader)
                .build();

        assertNotNull(doc);
        assertEquals(50L, doc.getDocumentId());
        assertEquals(claim, doc.getClaim());
        assertEquals(DocumentType.DAMAGE_PHOTO, doc.getDocumentType());
        assertEquals("field_damage_1.jpg", doc.getDocumentName());
        assertEquals("/uploads/claims/2023/07/field_damage_1.jpg", doc.getDocumentUrl());
        assertEquals(2048576L, doc.getFileSize());
        assertEquals(uploader, doc.getUploadedBy());
    }
}
