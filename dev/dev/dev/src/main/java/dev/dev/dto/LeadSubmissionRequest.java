package dev.dev.dto;

import dev.dev.entity.PropertyType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/**
 * Customer solar enquiry form / REST payload with validation and honeypot fields.
 */
public class LeadSubmissionRequest {

    @NotBlank(message = "Full name is required.")
    @Size(min = 2, max = 120, message = "Name must be between 2 and 120 characters.")
    private String customerName;

    @NotBlank(message = "Email address is required.")
    @Email(message = "Please enter a valid email address.")
    @Size(max = 160)
    private String email;

    @NotBlank(message = "Phone number is required.")
    @Pattern(regexp = "^[0-9+\\-\\s()]{8,20}$", message = "Enter a valid phone number (8-20 characters).")
    private String phone;

    @NotBlank(message = "City is required.")
    @Size(min = 2, max = 80, message = "City must be between 2 and 80 characters.")
    private String city;

    @Pattern(regexp = "^$|^[0-9A-Za-z\\-\\s]{4,10}$", message = "Enter a valid postal/PIN code.")
    private String pincode;

    @Size(max = 250, message = "Address cannot exceed 250 characters.")
    private String address;

    @NotNull(message = "Property type is required.")
    private PropertyType propertyType = PropertyType.RESIDENTIAL;

    @DecimalMin(value = "0.0", message = "Monthly electricity bill cannot be negative.")
    @DecimalMax(value = "10000000.0", message = "Monthly electricity bill is out of range.")
    private BigDecimal monthlyElectricityBill;

    @DecimalMin(value = "5.0", message = "Roof area must be at least 5 sq.m.")
    @DecimalMax(value = "100000.0", message = "Roof area cannot exceed 100,000 sq.m.")
    private Double roofAreaSqM;

    @Size(max = 1500, message = "Notes cannot exceed 1,500 characters.")
    private String customerNotes;

    @Size(max = 40)
    private String estimateCode;

    // Honeypot field: must remain blank for genuine human submissions.
    private String websiteUrl;

    // Epoch millis when the enquiry form was rendered (for instant-bot detection).
    private Long formLoadedAtMs;

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getPincode() {
        return pincode;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public PropertyType getPropertyType() {
        return propertyType;
    }

    public void setPropertyType(PropertyType propertyType) {
        this.propertyType = propertyType;
    }

    public BigDecimal getMonthlyElectricityBill() {
        return monthlyElectricityBill;
    }

    public void setMonthlyElectricityBill(BigDecimal monthlyElectricityBill) {
        this.monthlyElectricityBill = monthlyElectricityBill;
    }

    public Double getRoofAreaSqM() {
        return roofAreaSqM;
    }

    public void setRoofAreaSqM(Double roofAreaSqM) {
        this.roofAreaSqM = roofAreaSqM;
    }

    public String getCustomerNotes() {
        return customerNotes;
    }

    public void setCustomerNotes(String customerNotes) {
        this.customerNotes = customerNotes;
    }

    public String getEstimateCode() {
        return estimateCode;
    }

    public void setEstimateCode(String estimateCode) {
        this.estimateCode = estimateCode;
    }

    public String getWebsiteUrl() {
        return websiteUrl;
    }

    public void setWebsiteUrl(String websiteUrl) {
        this.websiteUrl = websiteUrl;
    }

    public Long getFormLoadedAtMs() {
        return formLoadedAtMs;
    }

    public void setFormLoadedAtMs(Long formLoadedAtMs) {
        this.formLoadedAtMs = formLoadedAtMs;
    }
}
