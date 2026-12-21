# Campus Equipment Lending (Spring Boot Lab 02)

- **Student:** Shivraj Singh
- **Roll Number:** 25BCS10684
- **Application Name:** Campus Equipment Lending
- **Base Package:** `edu.sst.campusequipmentlending`
- **Entry Point:** `edu.sst.campusequipmentlending.CampusEquipmentLendingApplication`

---

## 1. Setup & Database Instructions

> No database passwords or credentials are committed in `src/main/resources/application.properties`.

### PostgreSQL Setup

1. Create a PostgreSQL database:
   ```sql
   CREATE DATABASE campus_equipment_lending;
   ```
2. Provide connection credentials via **environment variables** or an untracked `application-local.properties` file in the project root (gitignored):
   - **Environment variables (PowerShell):**
     ```powershell
     $env:DB_URL="jdbc:postgresql://localhost:5432/campus_equipment_lending"
     $env:DB_USERNAME="postgres"
     $env:DB_PASSWORD="your_local_password"
     ```
   - **Or `application-local.properties`:**
     ```properties
     spring.datasource.url=jdbc:postgresql://localhost:5432/campus_equipment_lending
     spring.datasource.username=postgres
     spring.datasource.password=your_local_password
     ```
3. Run the application (Java 17+):
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

### Run Automated Tests

```powershell
.\mvnw.cmd test
```

---

## 2. Endpoints & Sample Walkthrough

### LendingDeskProfileController (`/api/profiles`)

| HTTP | Path | Java Method | Status Codes |
|---|---|---|---|
| `POST` | `/api/profiles` | `create` | `201`, `400`, `409` |
| `GET` | `/api/profiles` | `findAll` | `200` |
| `GET` | `/api/profiles/{id}` | `findById` | `200`, `404` |
| `PUT` | `/api/profiles/{id}` | `replace` | `200`, `400`, `404`, `409` |
| `PATCH` | `/api/profiles/{id}` | `patch` | `200`, `400`, `404`, `409` |
| `GET` | `/api/profiles/search?tag=...` | `searchByTag` | `200`, `400` |

### EquipmentItemController (`/api/listings`)

| HTTP | Path | Java Method | Status Codes |
|---|---|---|---|
| `POST` | `/api/listings` | `create` | `201`, `400`, `404` |
| `GET` | `/api/listings` | `findAll` | `200` |
| `GET` | `/api/listings/{id}` | `findById` | `200`, `404` |
| `PUT` | `/api/listings/{id}` | `replace` | `200`, `400`, `404` |
| `PATCH` | `/api/listings/{id}` | `patch` | `200`, `400`, `404` |
| `GET` | `/api/listings/search?tag=...` | `searchByTag` | `200`, `400` |
| `GET` | `/api/listings/by-owner/{ownerId}` | `findByOwnerId` | `200`, `404` |

### Endpoint Examples

**Create Lending Desk Profile (`POST /api/profiles`)**
```json
{
  "deskName": "Media Lab Lending Desk",
  "contactEmail": "media-desk@example.test",
  "equipmentSummary": "Camera and audio equipment",
  "supportedCategories": ["media"]
}
```

**Create Equipment Item (`POST /api/listings`)**
```json
{
  "assetName": "Camera CAM-014",
  "description": "Mirrorless camera kit with battery and bag",
  "equipmentCategories": ["camera"],
  "ownerId": 1
}
```

**Search & Owner Lookups**
- `GET /api/profiles/search?tag=MeDiA` → `200 OK` (case-insensitive complete-tag match, distinct records)
- `GET /api/listings/search?tag=CaMeRa` → `200 OK`
- `GET /api/listings/by-owner/1` → `200 OK` (verifies owner exists first; returns `404` for unknown owner)

---

## 3. Entity, Repository & DTO Decisions

- **Entities (`edu.sst.campusequipmentlending.entity`):**
  - `LendingDeskProfile`: Generated `id`, `deskName`, unique `email`, `equipmentSummary`, and `@ElementCollection` `supportedCategories`.
  - `EquipmentItem`: Generated `id`, `assetName`, `description`, `@ElementCollection` `equipmentCategories`, and `@ManyToOne(fetch = FetchType.LAZY, optional = false)` `owner` (`owner_id` foreign key).
- **Repositories (`edu.sst.campusequipmentlending.repository`):**
  - `LendingDeskProfileRepository`: `findByEmailIgnoreCase`, `findDistinctByTag` (custom JPQL with `SELECT DISTINCT` and `LOWER(c) = LOWER(:tag)`).
  - `EquipmentItemRepository`: `findDistinctByTag` (custom JPQL with `SELECT DISTINCT` and `LOWER(c) = LOWER(:tag)`), `findByOwner_Id`.
- **DTOs (`edu.sst.campusequipmentlending.dto`):**
  - Separate `CreateRequest`, `ReplaceRequest`, `PatchRequest`, and `Response` DTOs for both `LendingDeskProfile` and `EquipmentItem`.
  - Request DTOs exclude generated `id`s.
  - `EquipmentItemResponse` represents the owning profile using `ownerId` and a bounded `LendingDeskSummary` (`id`, `deskName`, `contactEmail`) with no nested entity graphs.
- **PUT vs PATCH & Explicit `null` Handling:**
  - `PUT` replaces the full editable state; omitted `supportedCategories` / `equipmentCategories` are cleared to `[]`.
  - `PATCH` updates only non-null fields. Because standard POJO DTOs map both omitted properties and explicit JSON `null` values to Java `null`, explicit `null` values in `PATCH` are ignored (existing field values remain unchanged). Non-null blank strings for required fields (`deskName`, `contactEmail`, `equipmentSummary`, `assetName`, `description`) return `400 Bad Request`.

---

## 4. Postman Collection & Verification Results

- **Postman Collection:** `CampusEquipmentLending.postman_collection.json` (in repository root, with automated `pm.test(...)` assertions).
- **Automated JUnit Suite (`.\mvnw.cmd test`):** **2/2 tests passed**:
  - `CampusEquipmentLendingApiTests`: Verified `POST`, `GET` (all, by ID, unknown `404`), `PUT`, `PATCH` (single field + explicit `null` preserving other fields), mixed-case tag searches, empty search arrays, invalid input (`400`), duplicate email conflict (`409`), and owner listing lookups (existing + unknown `404`).
  - `CampusEquipmentLendingRestartTests`: Verified profiles and listings created over HTTP survive stopping and restarting a fresh Spring Boot application context against a file-backed database.
- **Newman / Postman Live Run (`npx newman run CampusEquipmentLending.postman_collection.json`):**
  - Executed against a live `spring-boot:test-run` server on port `18080` backed by file-based H2 in `MODE=PostgreSQL`: **21 requests, 21 test-scripts, 36 assertions, 0 failed**.
- **Environment Note:** Automated and Newman checks ran against H2 in PostgreSQL compatibility mode (`MODE=PostgreSQL`) because PostgreSQL server is not installed in the verification environment; run `.\mvnw.cmd spring-boot:run` with local PostgreSQL credentials to verify against your local PostgreSQL instance.
