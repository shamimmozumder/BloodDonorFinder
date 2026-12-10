# 🩸 Blood Donor Finder

An Android application designed to make blood donor discovery easier, faster, and more efficient. Users can browse available donors and find suitable donors through multiple filtering options, including blood group, company, department, and gender.

## 📱 Project Overview

Blood Donor Finder is an Android application developed to simplify the process of finding blood donors. It retrieves donor information through REST API integration and provides multiple filtering options to help users identify suitable donors.

The application offers a user-friendly interface, automatic pagination, detailed donor profiles, and a quick call option.

## ✨ Key Features

- **Donor Listing:** Display available blood donor information.
- **Automatic Pagination:** Load additional donors automatically while scrolling.
- **Multiple Blood Group Filtering:** Select multiple blood groups.
- **Company Filtering:** Filter donors by multiple companies.
- **Department Filtering:** Select multiple departments across different companies.
- **Gender Filtering:** Filter donors by gender.
- **Combined Filtering:** Apply multiple filtering criteria simultaneously.
- **Donor Details:** View detailed donor information.
- **Quick Call Option:** Open the phone dialer with the donor's phone number.
- **REST API Integration:** Retrieve donor information from a remote server.
- **Parallel API Requests:** Fetch multiple pages concurrently.
- **Splash Screen:** Display an introductory screen when launching the application.
- **Network Error Handling:** Handle connectivity and API loading errors.

## 🛠️ Built With

| Technology | Purpose |
|---|---|
| Kotlin | Primary programming language |
| Jetpack Compose | Modern declarative UI development |
| MVVM Architecture | Application architecture |
| Retrofit | REST API integration |
| Kotlin Coroutines | Asynchronous and parallel operations |
| Room Database | Local database management |
| Preferences DataStore | Persistent key-value storage |
| StateFlow | Reactive state management |
| Koin | Dependency injection |
| Android Navigation | Screen navigation |
| Material 3 | UI components and styling |

## 🏗️ Project Architecture

The application follows the **Model-View-ViewModel (MVVM)** architectural pattern, separating UI, business logic, and data management.

### Package Structure

```text
com.sslwireless.blooddonorfinder
│
├── data
│   ├── remote
│   │   ├── DonorApi.kt
│   │   └── RetrofitClient.kt
│   │
│   ├── local
│   │   ├── database
│   │   │   └── DonorDatabase.kt
│   │   ├── dao
│   │   │   └── DonorDao.kt
│   │   ├── entity
│   │   │   └── DonorEntity.kt
│   │   └── datastore
│   │       └── PreferencesDataStore.kt
│   │
│   └── repository
│       └── DonorRepository.kt
│
├── models
│   ├── DonorListResponse.kt
│   ├── BloodFinderResourcesResponse.kt
│   └── FilterCriteria.kt
│
├── ui
│   ├── screens
│   │   ├── SplashScreen.kt
│   │   ├── DonorListScreen.kt
│   │   ├── FilterScreen.kt
│   │   ├── FilterResultScreen.kt
│   │   └── DonorDetailsScreen.kt
│   │
│   ├── components
│   │   └── DonorItem.kt
│   │
│   └── theme
│
├── navigation
│   └── AppNavigation.kt
│
├── viewmodel
│   └── DonorViewModel.kt
│
├── di
│   └── AppModule.kt
│
└── MainActivity.kt
```

*Note: This is a reference architecture. Actual package and file names may vary according to the implemented project structure.*

### 1. Presentation Layer

Responsible for displaying application screens and handling user interactions.

**Technologies:**
- Jetpack Compose
- Material 3
- Android Navigation

**Main Screens:**

| Screen | Responsibility |
|---|---|
| SplashScreen | Initial application screen |
| DonorListScreen | Display available donors |
| FilterScreen | Select filtering criteria |
| FilterResultScreen | Display filtered donors |
| DonorDetailsScreen | Display individual donor details |

**Reusable Components:**
- DonorItem – Reusable donor information card.
- BloodGroupSelector – Blood group selection component.

### 2. ViewModel Layer

**File:** `DonorViewModel.kt`

Manages application data and business logic.

Responsibilities:
- Fetch donor information.
- Manage pagination.
- Apply multiple filtering criteria.
- Handle combined filtering logic.
- Manage loading and error states.
- Maintain active filter criteria.
- Expose UI states through StateFlow.

### 3. Data Layer

Responsible for remote API communication and local data management.

**Remote Data Source:**
- Retrofit handles HTTP communication.
- API service interfaces define network operations.
- JSON responses are converted into Kotlin data models.
- Kotlin Coroutines handle asynchronous requests.

**Local Data Source:**
- Room Database provides structured local data storage.
- DAO handles database operations.
- Preferences DataStore manages persistent key-value settings.

**Repository:**

The repository provides an abstraction for coordinating remote and local data operations.

### 4. Model Layer

Defines the data structures used throughout the application.

| Model | Responsibility |
|---|---|
| DonorListResponse | Represents donor API responses |
| BloodFinderResourcesResponse | Represents filtering resource responses |
| FilterCriteria | Stores selected filtering criteria |

### 5. Dependency Injection

**Technology:** Koin

Dependency injection helps provide required dependencies, such as API services and database instances, without manually creating them throughout the application.

## 🔄 Application Data Flow

```text
              Android Application
                      |
                      ▼
                 MainActivity
                      |
                      ▼
                  Navigation
                      |
                      ▼
                  UI Screens
                      |
                      ▼
                   ViewModel
                      |
                      ▼
                  Data Layer
                   /      \
                  ▼        ▼
             Remote API  Local Storage
                  |        |
               Retrofit  Room / DataStore
                  |        |
                  ▼        ▼
              API Data  Local Data
                   \      /
                    ▼    ▼
                   StateFlow
                      |
                      ▼
                Jetpack Compose
                      |
                      ▼
                  Updated UI
```

## 🔍 Filtering Logic

The application supports multiple selections within filtering categories and combines different categories using AND logic.

**OR Logic Within a Category:**

```text
Blood Group: A+ OR B+ OR O+

Company: SSL Wireless OR SSL Commercial

Department: IT OR HR
```

**AND Logic Between Categories:**

```text
(Blood Group A+ OR B+)
AND
(Company SSL Wireless OR SSL Commercial)
AND
(Department IT OR HR)
AND
(Gender Male)
```

Department filtering uses a company-department combination to distinguish departments with identical names across different companies.

## 🌐 API Integration

The application integrates with a RESTful API using Retrofit to retrieve and manage donor information.

**Implementation Highlights:**

- REST API communication using Retrofit.
- JSON response handling with Kotlin data models.
- Pagination support for donor listing.
- Concurrent API requests for efficient data retrieval.
- Multiple filtering operations on donor data.
- Asynchronous network operations using Kotlin Coroutines.
- Secure handling of API authorization credentials.

**Security and Confidentiality:**

API endpoints, authorization credentials, internal server details, and real donor information are intentionally excluded from this public documentation to protect organizational confidentiality and sensitive data.

## 🧭 Navigation Flow

```text
Splash Screen
     |
     ▼
Donor List Screen
     |
     ├── Filter Screen
     |       |
     |       ▼
     |   Filter Result Screen
     |
     ▼
Donor Details Screen
     |
     ▼
Phone Dialer
```

## 🚀 Getting Started

### Prerequisites

- Android Studio
- Android SDK
- Kotlin
- Gradle
- Internet connection

### Installation

**1. Clone the repository**

```bash
git clone https://github.com/shamimmozumder/BloodDonorFinder.git
```

**2. Open the project**

Open the cloned project using Android Studio.

**3. Configure API credentials**

Configure the required API authorization credentials locally. Do not commit private credentials to GitHub.

**4. Sync Gradle**

Allow Android Studio to download the required dependencies.

**5. Run the application**

Connect an Android device or start an emulator and run the project.

## 🔐 Security

- Keep API authorization tokens private.
- Never commit API keys or sensitive credentials.
- Exclude private configuration files from version control.
- Avoid publishing real donor information.
- Use secure network communication.

## 📌 Development Status

**Status: In Progress**

Implemented application functionality:

- Donor listing
- REST API integration
- Automatic pagination
- Multiple filtering options
- Combined filtering
- Donor details
- Quick call functionality
- Splash screen

Final testing, validation, and further improvements are ongoing.

