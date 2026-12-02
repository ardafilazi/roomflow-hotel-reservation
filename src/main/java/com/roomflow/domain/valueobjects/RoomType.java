package com.roomflow.domain.valueobjects;

/** Room category — drives base pricing and capacity defaults. */
public enum RoomType {
    SINGLE("Single Room"),
    DOUBLE("Double Room"),
    SUITE("Suite");

    private final String displayName;
    RoomType(String displayName) { this.displayName = displayName; }
    public String getDisplayName() { return displayName; }
}
