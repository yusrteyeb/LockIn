package com.lockin.api.focus;

import com.lockin.api.config.AuthInterceptor;
import com.lockin.api.focus.dto.SessionDto;
import com.lockin.api.focus.dto.SessionRequest;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/sessions")
public class FocusController {

    private final FocusService focusService;

    public FocusController(FocusService focusService) {
        this.focusService = focusService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SessionDto record(@RequestAttribute(AuthInterceptor.USER_ID) Long userId,
                             @Valid @RequestBody SessionRequest request) {
        return focusService.record(userId, request);
    }

    @GetMapping
    public List<SessionDto> history(@RequestAttribute(AuthInterceptor.USER_ID) Long userId,
                                    @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                    @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return focusService.history(userId, from, to);
    }
}
