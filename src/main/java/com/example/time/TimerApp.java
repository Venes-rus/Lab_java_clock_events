package com.example.time;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.Stage;
import javafx.scene.input.MouseButton;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

interface EventNotifier {
    void onEventOccurred(int time);
}

public class TimerApp extends Application {

    private Timeline timeline;
    private boolean isRunning = false;
    private Line minuteHand;
    private final Polygon[] eventMarkers = new Polygon[4];
    private double secondsElapsed = 0.0;
    private final int[] markerTimes = {10, 20, 30, 40};
    private final String[] markerDescriptions = {
            "Marker 1",
            "Marker 2",
            "Marker 3",
            "Marker 4",
    };
    private final boolean[] markerTriggered = new boolean[4];
    private final List<EventNotifier> eventNotifiers = new ArrayList<>();
    private Stage primaryStage;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        VBox mainLayout = createMainLayout();
        Scene scene = new Scene(mainLayout, 400, 600);
        stage.setScene(scene);
        stage.show();
        startTimer();
    }

    private VBox createMainLayout() {
        VBox layout = new VBox(20);
        layout.setStyle("-fx-background-color: #40E0D0;");
        layout.setPrefSize(400, 600);

        Pane clockPane = createClockFace();
        Button controlButton = createControlButton();

        HBox clockContainer = new HBox(20, clockPane, controlButton);
        clockContainer.setAlignment(Pos.CENTER);

        TextFlow footer = createFooter();
        layout.getChildren().addAll(clockContainer, footer);
        VBox.setVgrow(footer, Priority.ALWAYS);
        VBox.setMargin(footer, new Insets(10, 0, 10, 0));

        return layout;
    }

    private Pane createClockFace() {
        Pane clockPane = new Pane();
        Circle outerCircle = new Circle(150, 150, 140, Color.TRANSPARENT);
        outerCircle.setStroke(Color.BLACK);
        outerCircle.setStrokeWidth(3);
        clockPane.getChildren().add(outerCircle);

        drawTicks(clockPane);
        minuteHand = new Line(150, 150, 150, 0);
        minuteHand.setStrokeWidth(3);
        clockPane.getChildren().add(minuteHand);

        setupEventMarkers(clockPane);
        return clockPane;
    }

    private void drawTicks(Pane clockPane) {
        for (int i = 0; i < 60; i++) {
            double angle = Math.toRadians(i * 6);
            double x1 = 150 + 130 * Math.sin(angle);
            double y1 = 150 - 130 * Math.cos(angle);
            double x2 = 150 + 140 * Math.sin(angle);
            double y2 = 150 - 140 * Math.cos(angle);

            Line tick = new Line(x1, y1, x2, y2);
            tick.setStroke(Color.BLACK);
            clockPane.getChildren().add(tick);

            if (i % 5 == 0) {
                drawLongTick(clockPane, angle, x1, y1);
            }
        }
    }

    private void drawLongTick(Pane clockPane, double angle, double x1, double y1) {
        double longX2 = 150 + 120 * Math.sin(angle);
        double longY2 = 150 - 120 * Math.cos(angle);
        Line longTick = new Line(x1, y1, longX2, longY2);
        longTick.setStroke(Color.BLACK);
        longTick.setStrokeWidth(2);
        clockPane.getChildren().add(longTick);

        Text label = new Text(String.valueOf((int) (angle / (Math.PI / 30))));
        label.setX(longX2 - 10);
        label.setY(longY2 + 15);
        label.setFill(Color.BLACK);
        clockPane.getChildren().add(label);
    }

    private Button createControlButton() {
        Button button = new Button("Pause");
        button.setPrefSize(100, 50);
        button.setOnAction(event -> toggleTimer(button));
        return button;
    }

    private void setupEventMarkers(Pane clockPane) {
        for (int i = 0; i < eventMarkers.length; i++) {
            eventMarkers[i] = createEventMarker();
            clockPane.getChildren().add(eventMarkers[i]);
            positionMarker(i);
            int index = i;
            eventMarkers[i].setOnMouseClicked(event -> handleMarkerClick(event, index));
        }
    }

    private Polygon createEventMarker() {
        Polygon marker = new Polygon();
        marker.getPoints().addAll(new Double[]{
                0.0, -10.0, // Top point
                -5.0, 5.0,  // Bottom left
                5.0, 5.0    // Bottom right
        });
        marker.setFill(Color.RED);
        return marker;
    }

    private void positionMarker(int index) {
        double angle = Math.toRadians(markerTimes[index] * 6);
        double x = 150 + 120 * Math.sin(angle);
        double y = 150 - 120 * Math.cos(angle);
        eventMarkers[index].setLayoutX(x);
        eventMarkers[index].setLayoutY(y);
        eventMarkers[index].setRotate(markerTimes[index] * 6 + 90); // Rotate to point upwards
    }

    private void toggleTimer(Button button) {
        if (isRunning) {
            timeline.pause();
            isRunning = false;
            button.setText("Resume");
        } else {
            timeline.play();
            isRunning = true;
            button.setText("Pause");
        }
    }

    private void startTimer() {
        KeyFrame keyFrame = new KeyFrame(Duration.seconds(0.1), event -> updateClock());
        timeline = new Timeline(keyFrame);
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
        isRunning = true;
    }

    private void updateClock() {
        secondsElapsed += 0.1;
        double angle = Math.toRadians(secondsElapsed * 6);
        minuteHand.setEndX(150 + 120 * Math.sin(angle));
        minuteHand.setEndY(150 - 120 * Math.cos(angle));

        for (int i = 0; i < eventMarkers.length; i++) {
            if (!markerTriggered[i] && secondsElapsed >= markerTimes[i]) {
                eventMarkers[i].setFill(Color.GREEN);
                logEvent(i);
                markerTriggered[i] = true;
            }
        }
    }

    private void handleMarkerClick(javafx.scene.input.MouseEvent event, int index) {
        if (event.getButton() == MouseButton.SECONDARY) {
            showEventDetails(index);
        }
    }

    private void logEvent(int index) {
        String logMessage = "Event at " + markerTimes[index] + " seconds: " + markerDescriptions[index];
        System.out.println(logMessage);
        Platform.runLater(() -> showAlert(logMessage));
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Event Notification");
        alert.setHeaderText("Event Triggered!");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showEventDetails(int index) {
        String status = secondsElapsed >= markerTimes[index] ? "Past Event" : "Upcoming Event";
        String message = status + ": " + markerDescriptions[index] + "\nTime: " + markerTimes[index] + " seconds.";

        Stage detailStage = new Stage();
        Pane detailPane = new Pane();
        Text detailText = new Text(message);
        detailText.setLayoutX(10);
        detailText.setLayoutY(30);

        Button closeButton = new Button("Close");
        closeButton.setLayoutX(10);
        closeButton.setLayoutY(60);
        closeButton.setOnAction(e -> detailStage.close());

        detailPane.getChildren().addAll(detailText, closeButton);
        Scene detailScene = new Scene(detailPane, 300, 100);
        detailStage.setScene(detailScene);
        detailStage.setTitle("Event Details");
        detailStage.initOwner(primaryStage);
        detailStage.show();
    }

    private TextFlow createFooter() {
        TextFlow footer = new TextFlow();
        Text line1 = new Text("Laboratory work 3. GUI development with dynamic behavior. Variant: 10.\n");
        Text line2 = new Text("Performed by students AVT-141: Venetsky Stepan and Konnov Anton.");
        footer.getChildren().addAll(line1, line2);
        footer.setStyle("-fx-font-size: 14px;");
        return footer;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
