package com.lockin.api.subject;

import com.lockin.api.config.AuthInterceptor;
import com.lockin.api.subject.dto.SubjectDto;
import com.lockin.api.subject.dto.SubjectRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/subjects")
public class SubjectController {

    private final SubjectService subjectService;

    public SubjectController(SubjectService subjectService) {
        this.subjectService = subjectService;
    }

    @GetMapping
    public List<SubjectDto> list(@RequestAttribute(AuthInterceptor.USER_ID) Long userId) {
        return subjectService.list(userId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SubjectDto create(@RequestAttribute(AuthInterceptor.USER_ID) Long userId,
                             @Valid @RequestBody SubjectRequest request) {
        return subjectService.create(userId, request);
    }

    @PutMapping("/{id}")
    public SubjectDto update(@RequestAttribute(AuthInterceptor.USER_ID) Long userId,
                             @PathVariable Long id,
                             @Valid @RequestBody SubjectRequest request) {
        return subjectService.update(userId, id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@RequestAttribute(AuthInterceptor.USER_ID) Long userId, @PathVariable Long id) {
        subjectService.delete(userId, id);
    }
}
