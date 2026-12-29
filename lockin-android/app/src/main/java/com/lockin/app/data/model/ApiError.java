package com.lockin.app.data.model;

/** Error body sent by the backend: {"error": "..."} */
public class ApiError {
    private String error;

    public String getError() { return error; }
}
