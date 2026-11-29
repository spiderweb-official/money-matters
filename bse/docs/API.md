# BSE Module API Documentation

> **Base Path:** `/bse`  
> **OpenAPI Group:** `bse` (`BSE — Bombay Stock Exchange`)  
> **Swagger UI URL:** [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)  
> **OpenAPI JSON Spec:** [http://localhost:8080/v3/api-docs/bse](http://localhost:8080/v3/api-docs/bse)  

---

## Overview

The **BSE (Bombay Stock Exchange)** module provides RESTful APIs for accessing financial and security listings from the official BSE India API.

All data is cached in memory and refreshed automatically each morning at **07:15 AM IST** (configurable via `bse.refresh-cron`). An eager cache warming is performed on application startup to ensure immediate responsiveness.

---

## Endpoints

### 1. Get All Listed Companies

Retrieves the complete list of equity securities actively listed on the Bombay Stock Exchange (BSE).

```http
GET /bse/listed-companies
```

- **Operation ID:** `getBseListedCompanies`
- **Tag:** `BSE`
- **Data Source:** `https://api.bseindia.com/BseIndiaAPI/api/ListofScripData/w?Group=&Scripcode=&segment=Equity&status=Active`

#### Request Parameters
*None.*

#### Request Headers
| Header | Type | Required | Description |
|---|---|---|---|
| `Accept` | `string` | Optional | Defaults to `application/json` |

---

#### Response

##### `200 OK`
Returned when the cache has successfully populated and contains listed companies.

**Response Headers:**
| Header | Type | Description |
|---|---|---|
| `X-Cache-Refreshed-At` | `string` (ISO-8601 UTC) | Timestamp of when the cache was last refreshed from BSE India API (e.g. `2026-11-29T13:30:00.000Z`). |

**Response Body:** `application/json` (Array of objects)

| Field | Type | Required | Description | Example |
|---|---|---|---|---|
| `scripCode` | `string` | Yes | Unique 6-digit numeric BSE security / scrip code | `"500209"` |
| `scripId` | `string` | No | Short trading ticker / scrip identifier | `"INFY"` |
| `companyName` | `string` | Yes | Full registered legal / company name | `"INFOSYS LTD."` |
| `group` | `string` | No | BSE trading group classification (`A`, `B`, `T`, `Z`, `X`, etc.) | `"A"` |
| `faceValue` | `number` (`decimal`) | No | Face / par value per share in Indian Rupees (INR) | `5.00` |
| `isinNumber` | `string` | No | 12-character global ISIN code | `"INE009A01021"` |
| `industry` | `string` | No | Industry classification of the company | `"Computers - Software"` |
| `segment` | `string` | No | Market segment of the security (`Equity`) | `"Equity"` |
| `status` | `string` | No | Listing status on the exchange (`Active`) | `"Active"` |

**Sample Response Body:**
```json
[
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
  },
  {
    "scripCode": "500325",
    "scripId": "RELIANCE",
    "companyName": "RELIANCE INDUSTRIES LTD.",
    "group": "A",
    "faceValue": 10.00,
    "isinNumber": "INE002A01018",
    "industry": "Refineries",
    "segment": "Equity",
    "status": "Active"
  },
  {
    "scripCode": "532540",
    "scripId": "TCS",
    "companyName": "TATA CONSULTANCY SERVICES LTD.",
    "group": "A",
    "faceValue": 1.00,
    "isinNumber": "INE467B01029",
    "industry": "Computers - Software",
    "segment": "Equity",
    "status": "Active"
  }
]
```

##### `204 No Content`
Returned if the cache is currently empty (e.g. cold start when the network fetch fails and no previous data is available).

##### `500 Internal Server Error`
Returned on unexpected server processing errors.

```json
{
  "timestamp": "2026-11-29T13:30:00Z",
  "status": 500,
  "error": "Internal Server Error",
  "path": "/bse/listed-companies"
}
```

---

## Example Invocations

### cURL
```bash
curl -i -X GET "http://localhost:8080/bse/listed-companies" \
     -H "Accept: application/json"
```

### PowerShell
```powershell
$response = Invoke-RestMethod -Uri "http://localhost:8080/bse/listed-companies" -Method GET
$response | Select-Object -First 5
```

### JavaScript (fetch)
```javascript
const response = await fetch('http://localhost:8080/bse/listed-companies', {
  headers: { 'Accept': 'application/json' }
});

const refreshedAt = response.headers.get('X-Cache-Refreshed-At');
const companies = await response.json();
console.log(`Loaded ${companies.length} companies (Last refreshed: ${refreshedAt})`);
```
