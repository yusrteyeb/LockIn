package com.lockin.app.data.model;

/** A school subject. Also used as the request body to create or edit one. */
public class Subject {
    private Long id;
    private String name;
    private String colorHex;

    public Subject(String name, String colorHex) {
        this.name = name;
        this.colorHex = colorHex;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getColorHex() { return colorHex; }

    /** Shown by Spinner adapters. */
    @Override
    public String toString() { return name; }
}
