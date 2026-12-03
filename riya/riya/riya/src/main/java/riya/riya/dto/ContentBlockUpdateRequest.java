package riya.riya.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Form payload for updating a CMS content block.
 */
public class ContentBlockUpdateRequest {

    @NotBlank(message = "Section title is required.")
    @Size(max = 180)
    private String title;

    @NotBlank(message = "Content body is required.")
    private String contentBody;

    @Size(max = 80)
    private String ctaLabel;

    @Size(max = 160)
    private String ctaUrl;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContentBody() {
        return contentBody;
    }

    public void setContentBody(String contentBody) {
        this.contentBody = contentBody;
    }

    public String getCtaLabel() {
        return ctaLabel;
    }

    public void setCtaLabel(String ctaLabel) {
        this.ctaLabel = ctaLabel;
    }

    public String getCtaUrl() {
        return ctaUrl;
    }

    public void setCtaUrl(String ctaUrl) {
        this.ctaUrl = ctaUrl;
    }
}
