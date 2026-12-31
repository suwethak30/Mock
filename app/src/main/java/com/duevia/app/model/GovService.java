package com.duevia.app.model;

public class GovService {

    public enum Category {
        TAX_FINANCE,
        IDENTITY,
        TRANSPORT,
        UTILITIES
    }

    private final String title;
    private final Category category;
    private final String categoryLabel;
    private final String description;
    private final String dueCycle;
    private final String requiredDocuments;
    private final String referenceAgency;
    private final String portalUrl;
    private final int iconResId;

    public GovService(
            String title,
            Category category,
            String categoryLabel,
            String description,
            String dueCycle,
            String requiredDocuments,
            String referenceAgency,
            String portalUrl,
            int iconResId
    ) {
        this.title = title;
        this.category = category;
        this.categoryLabel = categoryLabel;
        this.description = description;
        this.dueCycle = dueCycle;
        this.requiredDocuments = requiredDocuments;
        this.referenceAgency = referenceAgency;
        this.portalUrl = portalUrl;
        this.iconResId = iconResId;
    }

    public String getTitle() {
        return title;
    }

    public Category getCategory() {
        return category;
    }

    public String getCategoryLabel() {
        return categoryLabel;
    }

    public String getDescription() {
        return description;
    }

    public String getDueCycle() {
        return dueCycle;
    }

    public String getRequiredDocuments() {
        return requiredDocuments;
    }

    public String getReferenceAgency() {
        return referenceAgency;
    }

    public String getPortalUrl() {
        return portalUrl;
    }

    public int getIconResId() {
        return iconResId;
    }
}
