package com.lockin.api.common;

/** Body of every error response: {"error": "..."} */
public record ErrorResponse(String error) {
}
