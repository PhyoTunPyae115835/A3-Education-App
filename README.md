# Geography Quiz

Geography Quiz is an Android education app developed for CP3406 Assessment 3 at James Cook University. It helps secondary school learners practise matching countries to their capital cities through short multiple-choice quizzes.

## App screens

| Screen | What learners can do |
| --- | --- |
| Home | Start a quiz, open Settings, or view User Statistics. |
| Capital Cities Quiz | Answer questions, see the correct capital and country region after each answer, and view a final score. |
| Settings | Turn on **Larger quiz text** for questions, answer choices, and feedback. The preference is saved across app restarts. |
| User Statistics | See the number of completed quizzes and review saved scores, newest first. |

## Quiz data and accessibility

The app uses Retrofit to retrieve country names, capitals, and regions from the [World Bank](https://data.worldbank.org/). When the request fails, the app uses built-in practice questions so learners can still play.

The larger-text setting supports the Accessibility & Inclusion topic from Assessment 2. The quiz scrolls when content takes up more space, and written feedback identifies correct and incorrect answers without relying on colour alone.

## Implementation

- Kotlin and Jetpack Compose with Material 3 for the interface.
- Navigation Compose for the four screens.
- ViewModels and a repository to manage quiz state, country data, and score history. ViewModel factories supply the repository.
- Room for completed quiz results and SharedPreferences for the text-size preference.

## Run the app

1. Open the project folder in Android Studio and let Gradle sync.
2. Select the `app` run configuration and choose an emulator or connected Android device.
3. Click **Run**, then tap **Start Quiz** on the Home screen.

## Automated tests

| Test class | Coverage | Verified result |
| --- | --- | --- |
| `QuizRepositoryTest` | The offline quiz contains questions, and each question has four distinct options and one correct answer. | 2 local tests passed |
| `QuizScreenTest` | Correct answers show feedback and disable the choices. Incorrect answers reveal the correct capital. | 2 Compose UI tests passed on the Pixel 8 emulator |

Run each class using the green Run icon beside its declaration in Android Studio. The Compose UI tests require an emulator or connected device.
