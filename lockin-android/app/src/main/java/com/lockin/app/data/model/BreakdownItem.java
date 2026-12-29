package com.lockin.app.data.model;

/** One bar of the statistics chart. The label is a code: "MON", "W1", "08h"... */
public class BreakdownItem {
    private String label;
    private int minutes;

    public String getLabel() { return label; }
    public int getMinutes() { return minutes; }
}
