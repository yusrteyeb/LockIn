package com.lockin.api.subject.dto;

import com.lockin.api.subject.Subject;

public record SubjectDto(Long id, String name, String colorHex) {

    public static SubjectDto from(Subject subject) {
        return new SubjectDto(subject.getId(), subject.getName(), subject.getColorHex());
    }
}
