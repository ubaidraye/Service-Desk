---
name: android-room
description: Room database patterns for the ServiceDesk project — entities, DAOs, migrations, and repository layer.
---

# Android Room Database Skill

This skill teaches the agent Room database development patterns used in the ServiceDesk project (`com.raye.servicedesk.data.local`).

## Project Data Layer Structure

- **Database**: `data/local/ServiceDeskDatabase.kt` — RoomDatabase abstract class
- **Entities**: `data/local/entity/` — Room entities (e.g., `CarEntity.kt`)
- **DAOs**: `data/local/dao/` — Data Access Objects (e.g., `CarDao.kt`)
- **Mappers**: `data/mapper/` — Entity ↔ Domain model mapping (e.g., `CarMapper.kt`)
- **Repositories**: `data/repository/` — Repository implementations (e.g., `RoomCarRepository.kt`)
- **Domain models**: `domain/model/` — Business models (e.g., `ServiceCar.kt`)
- **Domain repositories**: `domain/repository/` — Repository interfaces (e.g., `CarRepository.kt`)

## Guidelines

### 1. Entity annotations
Use `@Entity(tableName = "...")`, `@PrimaryKey`, `@ColumnInfo` on data classes in `data/local/entity/`.

### 2. DAO interface patterns
DAOs are Kotlin interfaces annotated with `@Dao`. Use `@Query`, `@Insert`, `@Update`, `@Delete`. Return `Flow<List<T>>` for observable queries.

### 3. Mapper separation
Never expose Room entities directly to the UI layer. Map entities to domain models in `data/mapper/` before passing to repositories/ViewModels.

### 4. Repository interface + implementation
Define repository interfaces in `domain/repository/` and implementations in `data/repository/` (e.g., `RoomCarRepository.kt`).

### 5. Database versioning
Increment the database version in `ServiceDeskDatabase.kt` when schema changes, and provide migration paths if needed.

## Example: Adding a new entity

```kotlin
@Entity(tableName = "service_records")
data class ServiceRecordEntity(
    @PrimaryKey val id: Int,
    @ColumnInfo(name = "car_id") val carId: Int,
    @ColumnInfo(name = "service_date") val serviceDate: Long,
    @ColumnInfo(name = "description") val description: String
)
```

## When to activate

Activate this skill when working with Room database schema, DAOs, migrations, or the data access layer.