# Issue Tracker (Kotlin + Room + Retrofit)

An Android app to manage the issues of this GitHub repository.
You can create, list, open/close and delete issues from your phone, and they stay in sync with GitHub Issues.

## Features

- Create issues with a title, an optional description and a priority (High, Medium, Low).
- See all the issues in a list, newest first.
- Tap an issue to open or close it.
- Long press an issue to delete it (with a confirmation dialog).
- Sync with GitHub when the app opens or when you tap **Sync**.
- Issues are saved on the device with Room, so you can still read them without internet.

## Tech stack

| Tool | Used for |
|---|---|
| Kotlin | Language |
| XML layouts + RecyclerView | User interface |
| ViewModel + StateFlow | Screen state that survives rotation |
| Room | Local database (SQLite) |
| Retrofit + Gson | Calls to the GitHub REST API |
| Coroutines | Background work (database and network) |

## Project structure

```
app/src/main/java/com/example/issue_tracker/
├── MainActivity.kt            # The screen: form, list and Sync button
├── IssueTrackerApp.kt         # Creates the database and the repository once
├── db/
│   └── AppDatabase.kt         # Room database (singleton)
├── github/
│   └── GitHubClient.kt        # Retrofit setup + token
└── issues/
    ├── IssueEntity.kt         # Room table "issues"
    ├── IssueEnums.kt          # Priority and Status
    ├── IssueDao.kt            # CRUD queries
    ├── IssueDto.kt            # GitHub JSON + conversion to IssueEntity
    ├── GitHubIssuesService.kt # GitHub API endpoints
    ├── IssuesRepository.kt    # Connects Room and GitHub
    ├── IssueListViewModel.kt  # Logic and state of the screen
    └── IssueAdapter.kt        # RecyclerView adapter

app/src/main/res/layout/
├── activity_main.xml          # Main screen
└── item_issue.xml             # One issue card
```

## How it works

```
MainActivity  →  IssueListViewModel  →  IssuesRepository  ─┬─→  IssueDao  →  Room
                                                           └─→  GitHubIssuesService  →  GitHub API
```

- The screen always reads the issues from **Room**.
- Every change (create, open/close, delete) goes to **GitHub first**. If GitHub answers OK, the change is saved in Room.
- **Sync** downloads all the issues from GitHub and saves them in Room.
- If a request fails (for example, no internet), the app shows a message and nothing is saved. Tap **Sync** to try again.

## Getting started

### Requirements

- Android Studio
- Android device or emulator with Android 7.0 (API 24) or higher
- A GitHub account with write access to this repository

### 1. Clone the project

```bash
git clone https://github.com/jose-garzon/issue-tracker-kotlin.git
```

Open the folder in Android Studio and wait for the Gradle sync.

### 2. Create a GitHub token

The app needs a token to create and edit issues.

1. Go to GitHub → **Settings** → **Developer settings** → **Personal access tokens**.
2. Create a token:
   - **Fine-grained token:** give access only to this repository, with **Issues: Read and write**.
   - **Classic token:** check the **`public_repo`** scope (or **`repo`** if the repository is private).
3. Copy the token.

### 3. Add the token to `local.properties`

Open `local.properties` in the root of the project and add this line at the end:

```properties
GITHUB_TOKEN=your_token_here
```

> `local.properties` is in `.gitignore`, so your token is **never** pushed to GitHub.

Then run **Build → Rebuild Project**. Gradle copies the token into `BuildConfig.GITHUB_TOKEN`.
Rebuild again every time you change the token.
