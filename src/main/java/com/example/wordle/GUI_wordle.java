package com.example.wordle;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class GUI_wordle extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        VBox root = new VBox();
        root.setAlignment(Pos.CENTER);
        GridPane grid = createGrid ();

        root.getChildren().add(grid);
        Scene scene = new Scene(root, Color.GRAY);
        primaryStage.setTitle("Worlde");
        Image icon = new Image(getClass().getResourceAsStream("/wordle_icon.png"));
        primaryStage.getIcons().add(icon);
        primaryStage.setHeight(800);
        primaryStage.setWidth(800);
        // primaryStage.setMaximized(true);

        primaryStage.setScene(scene);
        primaryStage.show();

    }


    GridPane createGrid () {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        for (int row = 0 ; row <6 ; row++) {
            for (int col = 0; col < 5; col++) {
                Label cell = new Label("");
                cell.setMinSize(50,50);
                cell.setStyle("-fx-border-color: black;" + "-fx-alignment: center;" + "-fx-font-size: 20;");
                grid.add(cell,col,row);

            }
        }
        return grid;
    }
}
