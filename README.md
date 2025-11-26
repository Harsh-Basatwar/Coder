# Coding Practice Android App

An enterprise-level Android application for students to practice coding challenges with AI-powered hints and real-time code execution.

## Features

### 🔐 Authentication
- Firebase Authentication with email/password
- Secure user registration and login
- User profile management

### 📱 Material Design 3 UI
- Modern Material Design 3 components
- Dark mode support
- Responsive layouts for different screen sizes
- Smooth animations and transitions

### 💻 Code Editor
- Built-in code editor with syntax highlighting
- Support for Java and C++ programming languages
- Real-time code execution using Piston API
- Output and error display

### 🧠 AI-Powered Hints
- Context-aware hint system
- Generic hints based on problem patterns
- Extensible for OpenAI API or Amazon Bedrock integration

### 📊 Problem Management
- Problems categorized by difficulty (Easy, Medium, Hard)
- Filter problems by difficulty level
- Sample input/output for each problem
- Tags for better organization

### 📈 Progress Tracking
- User submission history
- Firebase Firestore integration for data persistence
- Track completed problems and statistics

### 👨‍💼 Admin Features
- Admin panel for adding new problems
- Problem management interface
- Bulk problem initialization

## Architecture

### MVVM Pattern
- **Model**: Data classes (User, Problem, Submission)
- **View**: Fragments with ViewBinding
- **ViewModel**: Business logic and state management
- **Repository**: Data access layer

### Technology Stack
- **Language**: Java
- **Architecture**: MVVM with LiveData
- **Database**: Firebase Firestore
- **Authentication**: Firebase Auth
- **Network**: Retrofit + OkHttp
- **Code Execution**: Piston API
- **UI**: Material Design 3 Components
- **Navigation**: Navigation Component

## Setup Instructions

### Prerequisites
1. Android Studio Arctic Fox or later
2. Android SDK API 24 or higher
3. Firebase project setup

### Firebase Setup
1. Create a new Firebase project at [Firebase Console](https://console.firebase.google.com/)
2. Add an Android app to your Firebase project
3. Download `google-services.json` and place it in `app/` directory
4. Enable Authentication with Email/Password provider
5. Create Firestore database in production mode

### Installation
1. Clone the repository
2. Open the project in Android Studio
3. Add your `google-services.json` file
4. Sync the project with Gradle files
5. Run the app on an emulator or physical device

### API Configuration
The app uses the free Piston API for code execution:
- **Base URL**: `https://emkc.org/api/v2/piston/`
- **No API key required**
- **Supported languages**: Java, C++, Python, and more

### AI Hint Integration (Optional)
To integrate with OpenAI API or Amazon Bedrock:
1. Update `AIHintService.java`
2. Add your API credentials
3. Implement the API call logic
4. Update the hint generation method

## Project Structure

```
app/src/main/java/com/mit/codingPractice/
├── model/                  # Data models
│   ├── User.java
│   ├── Problem.java
│   └── Submission.java
├── network/               # API services
│   ├── PistonApiService.java
│   ├── NetworkClient.java
│   └── AIHintService.java
├── repository/            # Data repositories
│   ├── AuthRepository.java
│   ├── ProblemRepository.java
│   ├── CodeExecutionRepository.java
│   ├── SubmissionRepository.java
│   └── AIHintRepository.java
├── viewmodel/             # ViewModels
│   ├── AuthViewModel.java
│   ├── ProblemViewModel.java
│   ├── CodeExecutionViewModel.java
│   └── AIHintViewModel.java
├── ui/                    # UI components
│   ├── auth/              # Authentication screens
│   ├── dashboard/         # Dashboard screen
│   ├── problem/           # Problem solving screen
│   ├── admin/             # Admin panel
│   └── adapter/           # RecyclerView adapters
├── utils/                 # Utility classes
│   └── SampleDataInitializer.java
└── MainActivity.java      # Main activity
```

## Sample Problems

The app comes with pre-loaded sample problems:
- **Easy**: Two Sum, Reverse String, Valid Parentheses
- **Medium**: Add Two Numbers, Longest Substring Without Repeating Characters
- **Hard**: Median of Two Sorted Arrays

## Code Execution

The app uses the Piston API for executing code:
- **Java**: Version 15.0.2
- **C++**: Version 10.2.0
- Real-time execution with stdout/stderr capture
- Error handling and timeout management

## Security Features

- Firebase Authentication for secure user management
- Input validation and sanitization
- Secure API communication with HTTPS
- User data protection with Firestore security rules

## Performance Optimizations

- Efficient RecyclerView with ViewBinding
- Image loading optimization with Glide
- Network request caching
- Lazy loading of problem lists
- Memory leak prevention

## Testing

The project includes:
- Unit tests for ViewModels and Repositories
- Instrumented tests for UI components
- Firebase Test Lab integration ready

## Deployment

### Debug Build
```bash
./gradlew assembleDebug
```

### Release Build
```bash
./gradlew assembleRelease
```

### Firebase App Distribution
Configure Firebase App Distribution for beta testing and deployment.

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Support

For support and questions:
- Create an issue in the GitHub repository
- Contact the development team

## Future Enhancements

- [ ] More programming language support
- [ ] Advanced AI hint integration with OpenAI/Bedrock
- [ ] Code review and feedback system
- [ ] Leaderboard and competitions
- [ ] Offline mode support
- [ ] Code sharing and collaboration features
- [ ] Advanced analytics and insights
- [ ] Push notifications for new problems
- [ ] Social features and user profiles
- [ ] Integration with coding platforms (LeetCode, HackerRank)

---

**Built with ❤️ for the coding community**