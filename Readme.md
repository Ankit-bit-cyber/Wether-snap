# Product Requirements Document (PRD)

# WeatherSnap Android App

## Overview

**WeatherSnap** is an Android application that allows users to:
- Search live weather information for cities
- Create weather reports using a custom in-app camera
- Compress captured images
- Add notes to reports
- Save reports locally
- View previously saved reports

The project evaluates practical Android development skills using modern Android architecture and libraries.

---

# Objective

Build a polished Android application demonstrating:
- Modern Android architecture
- API integration
- Local persistence
- Camera functionality
- Image compression
- Lifecycle-safe state handling
- Smooth and responsive UI/UX

---

# Tech Stack Requirements

The application must use the following technologies:

| Category | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose |
| Architecture | MVVM |
| State Management | ViewModel + StateFlow |
| Async Operations | Coroutines |
| Dependency Injection | Hilt |
| Navigation | Navigation Compose |
| Networking | Retrofit |
| JSON Parsing | Gson Converter |
| Network Logging | OkHttp Logging Interceptor |
| Local Storage | Room Database |
| Camera | CameraX |
| Design System | Material 3 |

---

# API Requirements

## Weather APIs

### City Geocoding API
Used for city autocomplete suggestions.

```text
https://geocoding-api.open-meteo.com/v1/search
```

### Weather Forecast API
Used to fetch current weather details.

```text
https://api.open-meteo.com/v1/forecast
```

No API key is required.

---

# Minimum Weather Data

The app must display:
- City Name
- Temperature
- Weather Condition
- Humidity
- Wind Speed
- Pressure

---

# Functional Requirements

# 1. Weather Screen

## Purpose
Allow users to search and view weather information for a city.

## Features

### City Search
- Input field for city search
- Helper text:
  > "Enter more than 2 letters to start city suggestions"

### City Suggestions
- Fetch city suggestions after user enters more than 2 characters
- Suggestions should be animated
- Cache city suggestions locally/in-memory to avoid redundant API calls

### Weather Fetching
- Selecting a city suggestion fetches weather data
- Display:
  - Loading state
  - Success state
  - Empty state
  - Error state

### Actions
- "Create Report" button visible after successful weather load
- "Reports" button navigates to saved reports screen

## Acceptance Criteria
- Suggestions appear dynamically after typing
- Weather loads correctly for selected city
- UI updates smoothly across all states
- API calls are minimized through caching

---

# 2. Create Report Screen

## Purpose
Allow users to create and save weather reports.

## Features

### Weather Snapshot
Display:
- City
- Temperature
- Condition
- Humidity
- Wind Speed
- Pressure

### Image Capture
- Image preview area
- "Capture Photo" button opens custom camera screen

### Notes
- Multi-line text input for notes

### Save Report
- Save report into Room Database
- Navigate to Saved Reports screen after successful save

## Acceptance Criteria
- Weather snapshot remains unchanged during report creation
- Image preview updates after capture
- Notes persist during lifecycle events
- Report saves successfully to local DB

---

# 3. Custom Camera Screen

## Purpose
Provide a fully custom in-app camera experience using CameraX.

## Features

### Camera Interface
- Title: "Custom Camera"
- Live camera preview
- Capture button
- Close button

### Image Handling
- Capture image into local file
- Return captured image to report screen
- Compress image before saving/displaying

### Compression Details
Display:
- Original image size
- Compressed image size

## Acceptance Criteria
- Device camera app intent must NOT be used
- Captured image is compressed successfully
- Compression statistics are visible
- Temporary image files are managed properly

---

# 4. Saved Reports Screen

## Purpose
Display all saved reports from Room Database.

## Features

Each report card should display:
- Captured image
- Weather details
- User notes
- Original image size
- Compressed image size
- Saved timestamp

### Empty State
- Show empty state UI when no reports exist

## Acceptance Criteria
- Reports load from local DB
- Data persists across app restarts
- Layout remains responsive on different screen sizes

---

# UI/UX Requirements

The app must feel polished and production-ready.

## Mandatory UI Requirements

- Material 3 styling
- Exact UI match to provided reference screens
- Smooth navigation transitions
- Animated loading/success/error states
- Animated city suggestions
- Animated image preview after capture
- Visually distinct cards and sections
- Responsive layouts

---

# Non-Functional Requirements

## Performance
- Use coroutines for async operations
- Database operations must run on IO thread
- Efficient image compression

## Reliability
- Recoverable report draft flow
- No duplicate report creation
- No memory leaks from temporary files

## Maintainability
- Clean MVVM architecture
- Proper separation of concerns
- Readable and scalable codebase

---

# Lifecycle & Draft Recovery Requirement

## Problem Statement
If the user:
1. Selects weather
2. Opens create report screen
3. Captures photo
4. Adds notes
5. Rotates device or backgrounds app

Then the report draft must remain recoverable.

## Requirements

### Draft Preservation
The app must preserve:
- Selected weather snapshot
- Captured image reference
- Notes content

### Data Integrity
- Final report must use the original selected weather snapshot
- Weather must NOT silently refresh/change

### Duplicate Prevention
- Restoring drafts should not create duplicate reports

### File Cleanup
- Temporary image files must be cleaned after save/discard

## Suggested Implementation

### Recommended Approach
Use:
- Room Draft Entity OR SavedStateHandle + local file persistence

### Proposed Flow
1. Create temporary draft on report start
2. Save:
   - weather snapshot
   - image path
   - notes
3. Restore draft on app reopen
4. Delete draft/temp files after final save/discard

### Tradeoffs

| Approach | Pros | Cons |
|---|---|---|
| SavedStateHandle | Simple | Not process-death safe |
| Room Draft Table | Reliable | More implementation effort |

Recommended: Room Draft Table for production reliability.

---

# Navigation Flow

```text
Weather Screen
    ↓
Create Report Screen
    ↓
Custom Camera Screen
    ↓
Create Report Screen
    ↓
Saved Reports Screen
```

---

# Database Design

## Report Entity

| Field | Type |
|---|---|
| id | Int |
| cityName | String |
| temperature | Double |
| condition | String |
| humidity | Int |
| windSpeed | Double |
| pressure | Double |
| notes | String |
| imagePath | String |
| originalImageSize | Long |
| compressedImageSize | Long |
| timestamp | Long |

---

# Suggested Architecture

```text
presentation/
    screens/
    viewmodel/
    state/

domain/
    repository/
    model/

data/
    remote/
    local/
    mapper/
    repository/

di/
utils/
```

---

# Deliverables

The submission must include:
- GitHub Repository OR ZIP file
- README with setup instructions
- Full flow screen recording

---

# Screen Recording Checklist

The recording must demonstrate:
1. City autocomplete
2. Weather search
3. Create report flow
4. Custom camera screen
5. Image compression sizes
6. Notes entry
7. Save report
8. Saved reports list

---

# Evaluation Criteria

| Area | Weight |
|---|---|
| MVVM architecture & organization | 18% |
| Compose UI quality | 17% |
| API integration & caching | 14% |
| CameraX implementation | 14% |
| Image compression | 10% |
| Room DB usage | 9% |
| Lifecycle/data-loss handling | 10% |
| Navigation & UX polish | 4% |
| Code quality | 4% |

---

# Bonus Features

Bonus points for:
- Unit tests
- Compose UI tests
- Offline fallback
- Debug-only network logging

---

# Constraints

The following are NOT allowed:
- Hardcoded weather data
- OpenWeatherMap API
- Device camera app intent
- In-memory-only report storage
- Unnecessary extra features

---

# Success Criteria

The application is considered successful if:
- All required flows work reliably
- The app survives lifecycle interruptions gracefully
- Reports persist correctly
- The UI feels polished and production-ready
- Architecture is clean and scalable
- Performance remains smooth across screens