package com.spiderweb.money_matters.bse.controller;

import com.spiderweb.money_matters.bse.model.BseListedCompany;
import com.spiderweb.money_matters.bse.service.BseListedCompaniesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

/**
 * REST controller for Bombay Stock Exchange (BSE) market data.
 */
@RestController
@RequestMapping("/bse")
@RequiredArgsConstructor
@Tag(
        name = "BSE",
        description = """
                Endpoints for Bombay Stock Exchange (BSE) of India market data.

                **Data source:** BSE India `ListofScripData` API:
                `https://api.bseindia.com/BseIndiaAPI/api/ListofScripData/w?Group=&Scripcode=&segment=Equity&status=Active`

                **Cache refresh:** Daily at 07:15 AM IST (configurable via `bse.refresh-cron` in `application.yaml`).

                **Coverage:** All active equity securities listed on the BSE (~4,000+ companies).
                """
)
public class BseController {

    private final BseListedCompaniesService bseListedCompaniesService;

    /**
     * Returns the complete list of equity securities actively listed on the BSE.
     *
     * @return {@code 200 OK} with JSON array of {@link BseListedCompany}, or
     *         {@code 204 No Content} if the cache has not yet been populated.
     */
    @GetMapping(value = "/listed-companies", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            summary = "Get all BSE listed companies",
            description = """
                    Returns the **complete list** of active equity securities listed on the
                    Bombay Stock Exchange (BSE).

                    ### Response fields
                    | Field | Type | Description |
                    |-------|------|-------------|
                    | `scripCode` | string | Unique 6-digit numeric BSE security code (e.g. `500209`) |
                    | `scripId` | string | BSE trading ticker identifier (e.g. `INFY`) |
                    | `companyName` | string | Full registered company name |
                    | `group` | string | BSE trading group classification (`A`, `B`, `T`, `Z`, …) |
                    | `faceValue` | decimal | Nominal face value per share (INR) |
                    | `isinNumber` | string | 12-character ISIN code |
                    | `industry` | string | Industry classification |
                    | `segment` | string | Market segment (`Equity`) |
                    | `status` | string | Listing status (`Active`) |

                    ### Response headers
                    | Header | Description |
                    |--------|-------------|
                    | `X-Cache-Refreshed-At` | ISO-8601 UTC timestamp of the last successful cache refresh |

                    ### Notes
                    - Contains **~4,000+** actively traded securities.
                    - Data is cached in-memory and refreshed daily at **07:15 AM IST**.
                    """,
            operationId = "getBseListedCompanies"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Successfully retrieved the full list of BSE-listed companies.",
                    headers = {
                            @Header(
                                    name = "X-Cache-Refreshed-At",
                                    description = "ISO-8601 UTC timestamp of when the in-memory cache was last successfully refreshed from BSE.",
                                    schema = @Schema(type = "string", format = "date-time", example = "2026-11-29T01:45:00Z")
                            )
                    },
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            array = @ArraySchema(
                                    schema = @Schema(implementation = BseListedCompany.class),
                                    minItems = 1
                            ),
                            examples = @ExampleObject(
                                    name = "sample",
                                    summary = "Sample BSE records",
                                    value = """
                                            [
                                              {
                                                "scripCode": "500002",
                                                "scripId": "ABB",
                                                "companyName": "ABB India Limited",
                                                "group": "A",
                                                "faceValue": 2.00,
                                                "isinNumber": "INE117A01022",
                                                "industry": "Heavy Electrical Equipment",
                                                "segment": "Equity",
                                                "status": "Active"
                                              },
                                              {
                                                "scripCode": "500209",
                                                "scripId": "INFY",
                                                "companyName": "INFOSYS LTD.",
                                                "group": "A",
                                                "faceValue": 5.00,
                                                "isinNumber": "INE009A01021",
                                                "industry": "Computers - Software",
                                                "segment": "Equity",
                                                "status": "Active"
                                              }
                                            ]
                                            """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "204",
                    description = "Cache not yet populated. Retry after a few seconds.",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Unexpected server error.",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(
                                    example = """
                                            {
                                              "timestamp": "2026-11-29T14:00:00Z",
                                              "status": 500,
                                              "error": "Internal Server Error",
                                              "path": "/bse/listed-companies"
                                            }
                                            """
                            )
                    )
            )
    })
    public ResponseEntity<List<BseListedCompany>> getListedCompanies() {
        List<BseListedCompany> companies = bseListedCompaniesService.getListedCompanies();

        if (companies.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        Instant refreshedAt = bseListedCompaniesService.getLastRefreshedAt();
        return ResponseEntity.ok()
                .header("X-Cache-Refreshed-At", refreshedAt != null ? refreshedAt.toString() : "unknown")
                .body(companies);
    }

}
