
# Podcast Scheduler

A desktop podcast scheduling application built with **Java** and **JavaFX**. The application allows users to create regular or bonus podcast episodes, assign publishing dates and times, prevent scheduling conflicts, publish eligible episodes, delete episodes, and save all data to a local text file.

## Features

- Create **Regular** and **Bonus** podcast episodes.
- Enter an episode title and duration in minutes.
- Schedule episodes using a date and time.
- Prevent episodes from being scheduled in the past.
- Detect scheduling conflicts when two episodes use the same date and time.
- Publish an episode only when its scheduled time has arrived.
- Delete selected episodes.
- Save and load episode data using a local text file.
- Automatically save changes after scheduling, publishing, or deleting an episode.
- Display validation, success, and error messages in the application status bar.
- Clean JavaFX interface styled with CSS.

## Technologies Used

- Java 21
- JavaFX
- Java Collections
- Java File I/O
- Java Time API
- CSS
- IntelliJ IDEA project configuration

## Object-Oriented Programming Concepts

The project demonstrates several important Java and OOP concepts:

- **Abstraction:** `Episode` is an abstract base class.
- **Inheritance:** `RegularEpisode` and `BonusEpisode` extend `Episode`.
- **Polymorphism:** Both episode types are managed through the `Episode` type.
- **Interfaces:** `Publishable` defines scheduling and publishing behavior.
- **Encapsulation:** Episode data is stored in private fields and accessed through methods.
- **Enums:** `EpisodeStatus` represents `DRAFT`, `SCHEDULED`, and `PUBLISHED` states.
- **Custom exceptions:** The project uses `ScheduleConflictException` and `EpisodePersistenceException`.
- **Repository pattern:** `EpisodeRepository` manages creation, scheduling, storage, loading, and deletion.

## Project Structure

```text
FinaljavaProjectt/
├── src/
│   ├── app/
│   │   ├── Main.java
│   │   ├── PodcastSchedulerApp.java
│   │   └── style.css
│   └── model/
│       ├── BonusEpisode.java
│       ├── Episode.java
│       ├── EpisodePersistenceException.java
│       ├── EpisodeRepository.java
│       ├── EpisodeStatus.java
│       ├── Publishable.java
│       ├── RegularEpisode.java
│       ├── ScheduleConflictException.java
│       └── episodes.txt
├── .idea/
└── README.md
```

## Main Classes

| Class | Responsibility |
|---|---|
| `PodcastSchedulerApp` | Creates the JavaFX interface and handles user actions. |
| `Episode` | Abstract parent class containing shared episode data and behavior. |
| `RegularEpisode` | Represents a regular podcast episode. |
| `BonusEpisode` | Represents a bonus podcast episode. |
| `EpisodeRepository` | Stores episodes and handles scheduling, conflicts, file saving, loading, and deletion. |
| `Publishable` | Defines the methods required for scheduling and publishing. |
| `EpisodeStatus` | Defines the possible episode states. |

## Requirements

Before running the project, install:

- **JDK 21** or a compatible newer JDK
- A **JavaFX SDK** compatible with your JDK
- IntelliJ IDEA or another Java IDE

> The JavaFX paths inside the included `.idea` configuration may be specific to the original computer. You may need to configure the JavaFX SDK path again on your machine.

## Running the Project in IntelliJ IDEA

1. Download or clone the project.
2. Open the `FinaljavaProjectt` folder in IntelliJ IDEA.
3. Open **File → Project Structure → Project**.
4. Set the project SDK to **JDK 21**.
5. Open **File → Project Structure → Libraries**.
6. Add the `lib` folder from your downloaded JavaFX SDK.
7. Create a new Application run configuration.
8. Set the main class to:

```text
app.PodcastSchedulerApp
```

9. Add the following VM options, replacing the path with your JavaFX SDK location:

```text
--module-path "PATH_TO_JAVAFX/lib" --add-modules javafx.controls
```

10. Run the application.

> `Main.java` is currently empty. The correct application entry point is `app.PodcastSchedulerApp`.

## Running from the Command Line

Run the commands from the project root so the application can access `src/model/episodes.txt`.

### Compile

```bash
javac --module-path "PATH_TO_JAVAFX/lib" \
  --add-modules javafx.controls \
  -d out \
  src/app/*.java src/model/*.java
```

Copy the CSS file into the compiled package:

```bash
cp src/app/style.css out/app/style.css
```

### Run

```bash
java --module-path "PATH_TO_JAVAFX/lib" \
  --add-modules javafx.controls \
  -cp out \
  app.PodcastSchedulerApp
```

On Windows Command Prompt, replace `cp` with:

```bat
copy src\app\style.css out\app\style.css
```

## How to Use

1. Enter the episode title.
2. Enter its duration in minutes.
3. Choose either **Regular** or **Bonus**.
4. Select a publishing date.
5. Enter the time using the `HH:MM` format, such as `14:30`.
6. Click **Schedule**.
7. Select an episode from the list to publish or delete it.
8. Click **Save to file** to manually save all episodes.

## Validation Rules

The application checks that:

- The title is not empty.
- The title is not made only of numbers.
- The duration is a valid integer.
- A date and time are provided.
- The selected schedule is not in the past.
- No other episode is scheduled for the exact same date and time.
- An episode cannot be published before its scheduled time.

## Data Persistence

Episode information is stored in:

```text
src/model/episodes.txt
```

Each line contains the episode type, ID, title, duration, status, and scheduled date/time, separated by the `|` character.

Example format:

```text
Regular|Regular|Episode Title|45|SCHEDULED|2026-08-01T14:30
```

The application loads saved episodes when it starts and saves changes after scheduling, publishing, or deleting an episode.

## Team Members

- Omar Awadh — `22326910`


## Possible Future Improvements

- Generate a unique ID for every episode.
- Add edit and reschedule functionality.
- Validate that episode duration is greater than zero.
- Use a time picker instead of a text field.
- Store data in a database instead of a text file.
- Add search and filtering by episode type or status.
- Package the application as an executable JAR or native installer.
