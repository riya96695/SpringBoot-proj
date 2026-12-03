package dev.dev.entity;

/**
 * Customer property categories for solar installation enquiries.
 */
public enum PropertyType {
    RESIDENTIAL("Residential Home / Villa"),
    COMMERCIAL("Commercial Office / Retail"),
    INDUSTRIAL("Industrial / Warehouse"),
    INSTITUTIONAL("School / Hospital / Society");

    private final String displayName;

    PropertyType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
