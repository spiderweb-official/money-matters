package com.spiderweb.money_matters.bse.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Represents a single equity security listed on the Bombay Stock Exchange (BSE).
 *
 * <p>
 * Mapped from the official BSE India API endpoint:<br>
 * {@code https://api.bseindia.com/BseIndiaAPI/api/ListofScripData/w?Group=&Scripcode=&segment=Equity&status=Active}
 * </p>
 */
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(
        name = "BseListedCompany",
        description = "Details of an equity security actively listed on the Bombay Stock Exchange (BSE), "
                + "sourced from BSE India's ListofScripData API."
)
public class BseListedCompany {

    /**
     * Unique 6-digit numeric BSE security / scrip code (e.g. {@code 500209}, {@code 500325}).
     */
    @JsonProperty("scripCode")
    @JsonAlias({"SCRIP_CD", "scrip_cd"})
    @Schema(
            description = "Unique 6-digit numeric BSE security / scrip code.",
            example = "500209",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String scripCode;

    /**
     * Short trading ticker / scrip ID (e.g. {@code INFY}, {@code RELIANCE}).
     */
    @JsonProperty("scripId")
    @JsonAlias({"Scrip_Name", "scrip_name", "Scrip_id", "scrip_id", "SCRIP_ID"})
    @Schema(
            description = "BSE trading ticker symbol / scrip identifier.",
            example = "INFY"
    )
    private String scripId;

    /**
     * Full registered legal / company name (e.g. {@code INFOSYS LTD.}).
     */
    @JsonProperty("companyName")
    @JsonAlias({"SCRIP_NAME", "scrip_name_full", "Issuer_Name", "issuer_name"})
    @Schema(
            description = "Full registered company name.",
            example = "INFOSYS LTD.",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String companyName;

    /**
     * BSE trading category group (e.g. {@code A}, {@code B}, {@code T}, {@code Z}, {@code X}).
     */
    @JsonProperty("group")
    @JsonAlias({"Group", "group", "GROUP"})
    @Schema(
            description = "BSE trading group classification.",
            example = "A",
            allowableValues = {"A", "B", "T", "Z", "X", "XT", "M", "MS", "P"}
    )
    private String group;

    /**
     * Nominal face value per share in Indian Rupees (INR).
     */
    @JsonProperty("faceValue")
    @JsonAlias({"Face_Value", "face_value", "FACE_VALUE"})
    @Schema(
            description = "Nominal face (par) value per share in INR.",
            example = "5.00"
    )
    private BigDecimal faceValue;

    /**
     * 12-character International Securities Identification Number.
     */
    @JsonProperty("isinNumber")
    @JsonAlias({"ISIN_NUMBER", "isin_number", "isinNumber"})
    @Schema(
            description = "ISIN (International Securities Identification Number) uniquely identifying the security.",
            example = "INE009A01021",
            pattern = "^[A-Z]{2}[A-Z0-9]{9}[0-9]$"
    )
    private String isinNumber;

    /**
     * Industry classification of the business.
     */
    @JsonProperty("industry")
    @JsonAlias({"Industry", "industry", "INDUSTRY"})
    @Schema(
            description = "Industry classification of the company.",
            example = "Computers - Software"
    )
    private String industry;

    /**
     * Market segment instrument belongs to (e.g. {@code Equity}).
     */
    @JsonProperty("segment")
    @JsonAlias({"Segment", "segment", "SEGMENT"})
    @Schema(
            description = "Market segment of the security.",
            example = "Equity"
    )
    private String segment;

    /**
     * Listing status of the security (e.g. {@code Active}).
     */
    @JsonProperty("status")
    @JsonAlias({"Status", "status", "STATUS"})
    @Schema(
            description = "Listing status on the exchange.",
            example = "Active"
    )
    private String status;

}
