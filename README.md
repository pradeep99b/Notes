# Notes App

An Android application for managing notes with a clean, modern interface. This app integrates with the **Notion API** to synchronize and store your notes, and uses **Firebase Authentication** for secure user login.

## 🚀 Features

- **User Authentication**: Secure sign-up and sign-in using Firebase.
- **Notion Integration**: All notes are stored and synchronized with a Notion database.
- **Note Management**: Create, view, update, and delete notes effortlessly.
- **Organized View**: Notes are displayed in a staggered grid, sorted by the latest creation time.
- **Modern UI**: Built with Material 3 components and a clean user interface.
- **Responsive Navigation**: Seamless transitions between authentication, note listing, and note editing.

## 🛠️ Tech Stack

- **Kotlin**: Primary programming language.
- **Jetpack Compose / ViewBinding**: For building the user interface.
- **MVVM Architecture**: Ensures a clean separation of concerns and maintainability.
- **Hilt**: Dependency injection for robust and testable code.
- **Retrofit & OkHttp**: For network requests to the Notion API.
- **Firebase Auth**: To handle user identity and secure access.
- **DataStore (Protocol Buffers)**: For efficient local data storage.
- **Coroutines & Flow**: For asynchronous programming and reactive data streams.

## 📦 Setup & Installation

To run this project locally, follow these steps:

1. **Clone the repository**:
   ```bash
   git clone https://github.com/pradeep99b/Notes.git
   ```

2. **Firebase Setup**:
   - Create a project in the [Firebase Console](https://console.firebase.google.com/).
   - Add an Android app with the package name `com.learner.apps.notes`.
   - Download the `google-services.json` file and place it in the `app/` directory.

3. **Notion API Setup**:
   - Create a new internal integration on the [Notion Developers](https://www.notion.so/my-integrations) page.
   - Create a database in Notion with properties: `Title` (title), `Description` (rich_text), and `UserId` (rich_text).
   - Share the database with your integration.
   - Get your **Integration Token** and **Database ID**.

4. **Add Local Properties**:
   Create a `local.properties` file in the root directory (if it doesn't exist) and add your Notion API Key:
   ```properties
   NOTION_API_KEY=your_notion_integration_token
   ```

5. **Build and Run**:
   Open the project in Android Studio and run it on your device or emulator.

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
