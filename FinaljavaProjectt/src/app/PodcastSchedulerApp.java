package app;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import model.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class PodcastSchedulerApp extends Application {

    //Repository: handles episodes list + save/load from file
    private EpisodeRepository repository = new EpisodeRepository();

    //UI fields (we keep them as class variables so other methods can use them)
    private TextField titleField;
    private TextField durationField;
    private ComboBox<String> typeCombo;
    private DatePicker datePicker;
    private TextField timeField;
    private ListView<Episode> listView;
    private Label messageLabel;

    @Override
    public void start(Stage stage) {
        //------------- UI input controls -------------
        titleField = new TextField();
        durationField = new TextField();
        timeField = new TextField();

        //Placeholders (hint text inside the inputs)
        titleField.setPromptText("Episode title");
        durationField.setPromptText("Minutes");
        timeField.setPromptText("HH:MM");

        //Dropdown for episode type
        typeCombo = new ComboBox<>();
        typeCombo.getItems().addAll("Regular", "Bonus");
        typeCombo.setValue("Regular");

        //Date picker default to today
        datePicker = new DatePicker(LocalDate.now());

        //------------- Form layout (GridPane) -------------
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);

        //Row 0: title
        form.add(new Label("Title"), 0, 0);
        form.add(titleField, 1, 0);

        //Row 1: duration
        form.add(new Label("Duration (min)"), 0, 1);
        form.add(durationField, 1, 1);

        //Row 2: type
        form.add(new Label("Type"), 0, 2);
        form.add(typeCombo, 1, 2);

        //Row 3: date
        form.add(new Label("Date"), 0, 3);
        form.add(datePicker, 1, 3);

        //Row 4: time
        form.add(new Label("Time"), 0, 4);
        form.add(timeField, 1, 4);

        //Column sizing: left column is labels, right column grows with window
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setMinWidth(120);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setHgrow(Priority.ALWAYS);
        form.getColumnConstraints().addAll(c1, c2);

        //------------- Buttons (actions) -------------
        Button scheduleBtn = new Button("Schedule");
        Button publishBtn = new Button("Publish selected");
        Button saveBtn = new Button("Save to file");
        Button deleteBtn = new Button("Delete selected");

        //CSS style classes (defined in style.css)
        scheduleBtn.getStyleClass().add("primary");
        publishBtn.getStyleClass().add("secondary");
        saveBtn.getStyleClass().add("secondary");

        //Make schedule button stretch full width
        scheduleBtn.setMaxWidth(Double.MAX_VALUE);

        //Button click events (connect UI to logic methods)
        scheduleBtn.setOnAction(e -> createAndSchedule());
        publishBtn.setOnAction(e -> publishSelected());
        saveBtn.setOnAction(e -> saveEpisodes());
        deleteBtn.setOnAction(e -> deleteSelectedEpisode());

        //------------- Episode list (left side) -------------
        listView = new ListView<>();

        //Title above the list
        Label listTitle = new Label("Episodes");
        listTitle.getStyleClass().add("section-title");

        //Buttons row for list actions
        HBox listActions = new HBox(12, publishBtn, deleteBtn, saveBtn);
        listActions.setAlignment(Pos.CENTER_RIGHT);

        //Left panel container
        VBox episodesPanel = new VBox(10, listTitle, listView, listActions);
        episodesPanel.getStyleClass().add("card");
        VBox.setVgrow(listView, Priority.ALWAYS);

        //------------- Scheduler panel (right side) -------------
        Label formTitle = new Label("New schedule");
        formTitle.getStyleClass().add("section-title");

        //Right panel container
        VBox schedulerPanel = new VBox(12, formTitle, form, scheduleBtn);
        schedulerPanel.getStyleClass().add("card");

        //------------- Header and main layout -------------
        Label appTitle = new Label("Podcast Scheduler");
        appTitle.getStyleClass().add("app-title");

        //Header container (left aligned)
        VBox headerText = new VBox(2, appTitle);

        HBox header = new HBox(headerText);
        header.getStyleClass().add("header");
        header.setAlignment(Pos.CENTER_LEFT);

        //SplitPane: left = list, right = form
        SplitPane split = new SplitPane(episodesPanel, schedulerPanel);
        split.setDividerPositions(0.58);

        //Bottom status text (shows messages like errors / success)
        messageLabel = new Label("Ready.");
        messageLabel.getStyleClass().add("status-bar");

        //Root layout (top header, center content, bottom status)
        BorderPane root = new BorderPane();
        root.setTop(header);
        root.setCenter(split);
        root.setBottom(messageLabel);

        //Spacing around the center split pane
        BorderPane.setMargin(split, new Insets(12));

        //Create scene (window content)
        Scene scene = new Scene(root, 820, 520);

        //Attach stylesheet (UI design)
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        deleteBtn.getStyleClass().add("delete");

        //Show window
        stage.setTitle("Podcast Scheduler");
        stage.setScene(scene);
        stage.show();

        //------------- Load saved episodes from file -------------
        try {
            repository.loadFromFile();
            listView.getItems().setAll(repository.getAllEpisodes());
        } catch (EpisodePersistenceException e) {
            //If no file exists yet, start empty (normal for first run)
            messageLabel.setText("No previous data found.");
        }
    }

    //Create a new episode then schedule it using date + time input
    private void createAndSchedule() {
    try {
        //----- read inputs -----
        String title = titleField.getText().trim();
        String durationText = durationField.getText().trim();
        String type = typeCombo.getValue();
        String id = type; // your design

        //----- validate title -----
        if (title.matches("\\d+")) {
            messageLabel.setText("Title cannot be only numbers.");
            return;
        }
        if (title.isEmpty()) {
            messageLabel.setText("Title cannot be empty.");
            return;
        }

        //----- validate duration -----
        int duration = Integer.parseInt(durationText);

        //----- check date & time -----
        LocalDate date = datePicker.getValue();
        String timeText = timeField.getText().trim();

        boolean hasDate = (date != null);
        boolean hasTime = !timeText.isEmpty();


        if (!hasDate && !hasTime) {
            Episode ep = repository.createEpisode(type, id, title, duration);

            try {
                repository.saveToFile();
            } catch (EpisodePersistenceException ex) {
                messageLabel.setText("Draft created, but failed to auto-save.");
            }

            messageLabel.setText("Draft created.");
            listView.getItems().setAll(repository.getAllEpisodes());
            return;
        }

        // CASE 2: one is missing → error
        if (!(hasDate && hasTime)) {
            messageLabel.setText("Please enter BOTH date and time");
            return;
        }

        // CASE 3: both date and time exist → schedule
        LocalTime time = LocalTime.parse(timeText);
        LocalDateTime dateTime = LocalDateTime.of(date, time);

        if (dateTime.isBefore(LocalDateTime.now())) {
            messageLabel.setText("You cannot schedule an episode in the past.");
            return;
        }

        Episode ep = repository.createEpisode(type, id, title, duration);
        repository.scheduleEpisode(ep, dateTime);

        try {
            repository.saveToFile();
        } catch (EpisodePersistenceException ex) {
            messageLabel.setText("Scheduled, but failed to auto-save.");
        }

        messageLabel.setText("Episode scheduled successfully!");
        listView.getItems().setAll(repository.getAllEpisodes());

    } catch (ScheduleConflictException e) {
        messageLabel.setText("Schedule conflict: " + e.getMessage());
    } catch (NumberFormatException e) {
        messageLabel.setText("Duration must be a number.");
    } catch (Exception e) {
        messageLabel.setText("Invalid input.");
    }
}

    //Publish the selected episode if publish time rules allow it
    private void publishSelected() {
        Episode ep = listView.getSelectionModel().getSelectedItem();

        //Validation: must select an episode first
        if (ep == null) {
            messageLabel.setText("Select an episode first.");
            return;
        }

        //Check if episode is allowed to publish now
        if (ep.canPublish(LocalDateTime.now())) {
            ep.publish();
            messageLabel.setText("Episode published!");
        } else {
            messageLabel.setText("Too early to publish.");
        }

        //Save after publish (so status is stored)
        try {
            repository.saveToFile();
        } catch (EpisodePersistenceException ex) {
            messageLabel.setText("Scheduled, but failed to auto-save.");
        }

        //Refresh list view to show updated episode state
        listView.refresh();
    }

    //Save all episodes to file
    private void saveEpisodes() {
        try {
            repository.saveToFile();
            messageLabel.setText("Episodes saved.");
        } catch (EpisodePersistenceException e) {
            messageLabel.setText("Save failed.");
        }
    }

    //Delete the selected episode from repository + UI, then save
    private void deleteSelectedEpisode() {
        Episode selected = listView.getSelectionModel().getSelectedItem();

        //Validation: must select one episode
        if (selected == null) {
            messageLabel.setText("Please select an episode to delete.");
            return;
        }

        //1) delete from memory (repository)
        repository.deleteEpisode(selected);

        //2) delete from UI list
        listView.getItems().remove(selected);

        //3) save immediately so deletion stays after closing app
        try {
            repository.saveToFile();
            messageLabel.setText("Episode deleted and saved.");
        } catch (EpisodePersistenceException ex) {
            messageLabel.setText("Deleted, but failed to save file.");
        }

        //4) clear selection after deletion
        listView.getSelectionModel().clearSelection();
    }

    //App entry point
     public static void main(String[] args) {
        launch(args);
    }
}
