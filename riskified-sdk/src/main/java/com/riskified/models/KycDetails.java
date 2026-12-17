package com.riskified.models;

import com.google.gson.annotations.SerializedName;
import com.riskified.validations.FieldBadFormatException;
import com.riskified.validations.IValidated;
import com.riskified.validations.Validation;

import java.util.Date;

public class KycDetails implements IValidated {

    private String vendorName;
    // updated_at is the documented key. The SDK also sends it as update_at, the original key, until it is removed in a
    // future major version (DEV-149310 phase 2); see JSONFormater.kycDetailsSerializer. Either key reads into this field.
    @SerializedName(value = "updated_at", alternate = {"update_at"})
    private Date updatedAt;
    private Boolean kyc_verified;
    private String kycType;


    public KycDetails() {
    }

    public void validate(Validation validationType)
            throws FieldBadFormatException {
    }

    public String getVendorName() {
        return vendorName;
    }

    public void setVendorName(String vendorName) {
        this.vendorName = vendorName;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    /**
     * @return the same value as {@link #getUpdatedAt()}
     * @deprecated The documented key is {@code updated_at}; use {@link #getUpdatedAt()}. This method will be removed
     * in a future major version (DEV-149310 phase 2).
     */
    @Deprecated
    public Date getUpdateAt() {
        return updatedAt;
    }

    /**
     * Sets the same value as {@link #setUpdatedAt(Date)}.
     * @param updateAt the KYC check's update time
     * @deprecated The documented key is {@code updated_at}; use {@link #setUpdatedAt(Date)}. This method will be
     * removed in a future major version (DEV-149310 phase 2).
     */
    @Deprecated
    public void setUpdateAt(Date updateAt) {
        this.updatedAt = updateAt;
    }

    public Boolean getKycVerified() {
        return kyc_verified;
    }

    public void setKycVerified(Boolean kyc_verified) {
        this.kyc_verified = kyc_verified;
    }

    public String getKycType() {
        return kycType;
    }

    public void setKycType(String kycType) {
        this.kycType = kycType;
    }


}
