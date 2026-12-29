package com.lockin.api.stats.dto;

/** One bar of the chart: a label code and the focus minutes in that bucket. */
public record BreakdownItem(String label, int minutes) {
}
