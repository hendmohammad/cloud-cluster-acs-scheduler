import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import java.util.ArrayList;
import javafx.scene.layout.Priority;
import java.util.Base64;                       // NEW: needed to turn the stylesheet text into a data link


public class SchedulerGUI extends Application {

    @Override
    public void start(Stage stage) {

        // create main components
        InputTableGUI input = new InputTableGUI(); 
        MetricsGUI metrics = new MetricsGUI();
        GanttGUI gantt = new GanttGUI(new ArrayList<>());
        
        // connect the components
        input.setMetricsGUI(metrics);
        input.setGanttGUI(gantt);
        
        VBox rightSection = new VBox(metrics);
        HBox topSection = new HBox(20, input, rightSection);

        VBox.setVgrow(metrics, Priority.ALWAYS); // allow MetricsGUI to grow & fill the available height in rightSection

        // give both sections equal widths
        input.prefWidthProperty().bind(topSection.widthProperty().multiply(0.48));
        rightSection.prefWidthProperty().bind(topSection.widthProperty().multiply(0.48));

        // give both sections same fixed height
        input.setPrefHeight(460);
        input.setMinHeight(460);
        input.setMaxHeight(460);

        rightSection.setPrefHeight(460);
        rightSection.setMinHeight(460);
        rightSection.setMaxHeight(460);

        // make the metrics component fill the right section
        metrics.prefHeightProperty().bind(rightSection.heightProperty());

        // it's the main layout
        VBox root = new VBox(20, topSection, gantt); // 20 for spacing

        root.setPadding(new Insets(20)); // for spacing

        Scene scene = new Scene(root, 1000, 760);

        // removes the default JavaFX look of the column headers in BOTH tables
            String headerCss =
            ".table-view .column-header-background { -fx-background-color: transparent; -fx-padding: 0; }" +
            ".table-view .column-header, .table-view .filler { -fx-background-color: transparent; -fx-border-width: 0; -fx-background-insets: 0; -fx-padding: 6 0; -fx-size: 30px; }" +
            ".table-view .column-header .label { -fx-text-fill: #777777; -fx-font-size: 12px; -fx-font-weight: bold; -fx-alignment: CENTER; }" +
            ".table-view .column-resize-line { -fx-background-color: transparent; }" +

            // Q and CS fields
            ".text-field { -fx-background-color: white; -fx-background-insets: 0; -fx-border-color: #D5D9E2; -fx-border-width: 1; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 6 10; -fx-text-fill: #333333; -fx-focus-color: transparent; -fx-faint-focus-color: transparent; }" +
            ".text-field:focused { -fx-border-color: #8E5572; }" +   // hover border 

            // dropdown box 
            ".combo-box-base { -fx-background-color: white; -fx-background-insets: 0; -fx-border-color: #D5D9E2; -fx-border-width: 1; -fx-border-radius: 8; -fx-background-radius: 8; -fx-focus-color: transparent; -fx-faint-focus-color: transparent; }" +
            ".combo-box-base:focused, .combo-box-base:showing { -fx-border-color: #8E5572; }" +
            ".combo-box-base .arrow-button { -fx-background-color: transparent; -fx-background-insets: 0; -fx-padding: 0 10 0 6; }" +  
            ".combo-box-base .arrow { -fx-background-color: #8E5572; }" +                                                         
            ".combo-box .list-cell { -fx-background-color: transparent; -fx-text-fill: #333333; -fx-padding: 6 10; }" +            

            // the list that under dropdown
            ".combo-box-popup .list-view { -fx-background-color: white; -fx-background-insets: 0; -fx-border-color: #D5D9E2; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 4; }" +
            ".combo-box-popup .list-cell { -fx-background-color: white; -fx-text-fill: #333333; -fx-padding: 6 10; -fx-background-radius: 6; }" +
            ".combo-box-popup .list-cell:filled:hover { -fx-background-color: #F4F5F8; }" +                                         
            ".combo-box-popup .list-cell:filled:selected { -fx-background-color: #8E5572; -fx-text-fill: white; }";                 
        
            
        // adds the stylesheet to the scene (written as a data link)
        scene.getStylesheets().add("data:text/css;base64," + Base64.getEncoder().encodeToString(headerCss.getBytes()));

        stage.setTitle("ACS CPU Scheduler");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
