package com.riskified.models;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.riskified.JSONFormater;
import com.riskified.JSONFormaterTestAccess;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.Date;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;

public class KycDetailsTest {

    private static final Date UPDATED = new Date(1675209600000L); // 2023-02-01T00:00:00Z
    private static final String UPDATED_JSON = "2023-02-01T00:00:00Z";

    private static TimeZone originalTimeZone;

    // DateTimeSerializer formats with the JVM default time zone.
    @BeforeClass
    public static void pinTimeZone() {
        originalTimeZone = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @AfterClass
    public static void restoreTimeZone() {
        TimeZone.setDefault(originalTimeZone);
    }

    private static JsonObject sent(KycDetails kyc) {
        return JsonParser.parseString(JSONFormater.toJson(kyc)).getAsJsonObject();
    }

    private static JsonObject sentLegacy(KycDetails kyc) {
        return JsonParser.parseString(JSONFormaterTestAccess.toJson(kyc, true)).getAsJsonObject();
    }

    @Test
    public void updatedAtIsSentUnderBothKeys() {
        KycDetails kyc = new KycDetails();
        kyc.setUpdatedAt(UPDATED);

        JsonObject json = sent(kyc);

        assertEquals(UPDATED_JSON, json.get("updated_at").getAsString());
        assertEquals(UPDATED_JSON, json.get("update_at").getAsString());
    }

    @SuppressWarnings("deprecation")
    @Test
    public void deprecatedSetterSendsTheSameAsUpdatedAt() {
        KycDetails kyc = new KycDetails();
        kyc.setUpdateAt(UPDATED);

        JsonObject json = sent(kyc);

        assertEquals(UPDATED_JSON, json.get("updated_at").getAsString());
        assertEquals(UPDATED_JSON, json.get("update_at").getAsString());
    }

    @SuppressWarnings("deprecation")
    @Test
    public void gettersReturnTheSameValue() {
        KycDetails canonical = new KycDetails();
        canonical.setUpdatedAt(UPDATED);
        KycDetails legacy = new KycDetails();
        legacy.setUpdateAt(UPDATED);

        assertEquals(UPDATED, canonical.getUpdateAt());
        assertEquals(UPDATED, legacy.getUpdatedAt());

        Date later = new Date(UPDATED.getTime() + 1000);
        canonical.setUpdateAt(later);
        assertEquals(later, canonical.getUpdatedAt());
        assertEquals(later, canonical.getUpdateAt());
    }

    @Test
    public void unsetSendsNeitherKey() {
        JsonObject json = sent(new KycDetails());

        assertFalse(json.has("updated_at"));
        assertFalse(json.has("update_at"));
    }

    @Test
    public void legacyWireFormatSendsOnlyUpdateAt() {
        KycDetails kyc = new KycDetails();
        kyc.setUpdatedAt(UPDATED);

        JsonObject json = sentLegacy(kyc);

        assertFalse(json.has("updated_at"));
        assertEquals(UPDATED_JSON, json.get("update_at").getAsString());
        assertFalse(sentLegacy(new KycDetails()).has("update_at"));
    }

    @SuppressWarnings("deprecation")
    @Test
    public void eitherKeyReadsIntoTheSameValue() {
        Gson gson = new GsonBuilder().setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES).create();

        KycDetails canonical = gson.fromJson("{\"updated_at\":\"" + UPDATED_JSON + "\"}", KycDetails.class);
        KycDetails legacy = gson.fromJson("{\"update_at\":\"" + UPDATED_JSON + "\"}", KycDetails.class);
        KycDetails both = gson.fromJson(JSONFormater.toJson(kycWith(UPDATED)), KycDetails.class);

        assertEquals(canonical.getUpdatedAt(), canonical.getUpdateAt());
        assertEquals(canonical.getUpdatedAt(), legacy.getUpdatedAt());
        assertEquals(legacy.getUpdatedAt(), legacy.getUpdateAt());
        assertEquals(canonical.getUpdatedAt(), both.getUpdatedAt());
        assertNull(gson.fromJson("{}", KycDetails.class).getUpdatedAt());
    }

    @Test
    public void leavesTheMerchantsObjectUnchanged() {
        KycDetails kyc = kycWith(UPDATED);

        JSONFormater.toJson(kyc);
        JSONFormaterTestAccess.toJson(kyc, true);

        assertEquals(UPDATED, kyc.getUpdatedAt());
    }

    private static KycDetails kycWith(Date updatedAt) {
        KycDetails kyc = new KycDetails();
        kyc.setUpdatedAt(updatedAt);
        return kyc;
    }
}
