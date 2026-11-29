# BSE Module (`bse`)

The `bse` module handles data ingestion, caching, and REST endpoints for the **Bombay Stock Exchange (BSE)**.

---

## Features

- **Automated Data Sync**: Ingests active equity scrip directory directly from the BSE India API.
- **In-Memory Cache**: Zero-latency reads using `AtomicReference<List<BseListedCompany>>`.
- **Scheduled Refresh**: Cron-driven daily refresh at `07:15 AM IST` plus eager asynchronous warming on application startup.
- **Fail-Safe Caching**: If a network fetch or parse fails, the previous valid cache is retained.
- **Interactive OpenAPI / Swagger**: Tagged, grouped, and documented under Swagger UI group `bse`.
- **Akamai CDN Handshake**: Session cookie warm-up and browser headers to ensure reliable data fetching.

---

## API Documentation

For the full endpoint specification, schema models, response codes, and examples, see:

📖 **[BSE API Documentation](docs/API.md)**

### Available Endpoints Summary

| Method | Endpoint | Description | Cache Source |
|---|---|---|---|
| `GET` | `/bse/listed-companies` | Get all active equity listed companies on BSE (~4,000+ companies) | `ListofScripData` in-memory |

---

## Architecture & Components

```
bse/
├── docs/
│   └── API.md                              # API documentation in Markdown
├── src/
│   ├── main/
│   │   ├── java/com/spiderweb/money_matters/bse/
│   │   │   ├── client/
│   │   │   │   └── BseHttpClient.java            # Fetches JSON directly from BSE India API with handshake
│   │   │   ├── config/
│   │   │   │   ├── BseClientConfig.java          # RestClient bean provider (bseRestClient)
│   │   │   │   ├── BseProperties.java            # @ConfigurationProperties for bse.*
│   │   │   │   └── BseOpenApiConfig.java         # OpenAPI / Swagger UI group configuration
│   │   │   ├── controller/
│   │   │   │   └── BseController.java            # REST controller for /bse endpoints
│   │   │   ├── model/
│   │   │   │   └── BseListedCompany.java         # Model representing a BSE equity security
│   │   │   └── service/
│   │   │       └── BseListedCompaniesService.java# Caching & scheduled refresh logic
│   │   └── resources/
│   │       └── application.yaml                  # Module default properties
│   └── test/
│       └── java/com/spiderweb/money_matters/bse/
│           ├── TestApplication.java              # @SpringBootApplication anchor for slice tests
│           ├── controller/
│           │   └── BseControllerTest.java        # WebMvc slice tests for /bse/listed-companies
│           └── service/
│               └── BseListedCompaniesServiceTest.java # Unit tests for caching & parsing logic
└── pom.xml
```

---

## Configuration Properties

Properties can be overridden in `application/src/main/resources/application.yaml` or via environment variables:

| Property | Default Value | Description |
|---|---|---|
| `bse.base-url` | `https://www.bseindia.com` | BSE homepage base URL used for fallback session cookies |
| `bse.api-url` | `https://api.bseindia.com/BseIndiaAPI/api/ListofScripData/w?Group=&Scripcode=&segment=Equity&status=Active` | Direct API endpoint for active listed equity scrip data |
| `bse.user-agent` | `Mozilla/5.0 ...` | Browser User-Agent header to avoid Akamai CDN blocks |
| `bse.refresh-cron` | `0 15 7 * * *` | Spring Cron expression for daily cache refresh |

---

## Running Module Tests

To run the unit tests within the `bse` module:

```powershell
.\mvnw.cmd test -pl bse
```
