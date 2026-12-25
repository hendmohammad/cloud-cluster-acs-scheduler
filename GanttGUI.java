import java.util.ArrayList;
import javafx.scene.layout.VBox;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.control.*;
import javafx.geometry.Pos;
import javafx.geometry.Insets;
//import javafx.scene.layout.FlowPane;

public class GanttGUI extends VBox{

    private int selectedTime = 0; // stores the current time selected by user
    private int finalTime = 0; // stores the last time of Gantt chart
    private boolean showQueues = true; // defines displaying queue boxes in which scheduler algorithm

    // navigation buttons
    private Button previousButton;
    private Button nextButton;

    // slider to select simulation time
    private Slider timeSlider;             
    private Label currentInfoLabel;  // displays the selected time and running process beside the slider

    // display queue information 
    private FlowPane tier1Info;
    private FlowPane tier2Info; // (FlowPlane instead of label for styling each process individually not as one single string)

    // original scheduling logs received from Tracer.java
    private ArrayList<SimulationResult.logs> logs;

    // converted Gantt chart blocks
    private ArrayList<SimulationResult.TimeSlice> timeSlices;

    // for colours
    private static final String[] processColors = {
        "#CECBF6", // P1 purple
        "#9FE1CB", // P2 teal
        "#F4C0D1", // P3 pink
        "#F5C4B3", // P4 coral
        "#B5D4F4"  // P5 blue
    };

    private static final String[] processTextColors = {
        "#3C3489",
        "#085041",
        "#72243E",
        "#712B13",
        "#0C447C"
    };

    // get background color of each process number
    public static String getProcessColor(String processName) {
        int number = Integer.parseInt(processName.substring(1));
        int index = (number - 1) % processColors.length;
        return processColors[index];
    }

    // get text color of each process number
    public static String getProcessTextColor(String processName) {
        int number = Integer.parseInt(processName.substring(1));
        int index = (number - 1) % processTextColors.length;
        return processTextColors[index];
    }

    // apply the same chip style everywhere
    public static String getProcessChipStyle(String processName) {
        return "-fx-background-color: " + getProcessColor(processName) + ";" +
           "-fx-text-fill: " + getProcessTextColor(processName) + ";" +
           "-fx-background-radius: 8;" +
           "-fx-padding: 5 9;";
    }

    // NEW: one shape for every button in the project (same rounded corners as the number boxes in the table)
    // EDITED: one shape and one color for every button (dusty mauve, darker on hover)
    public static void styleButton(Button button) {
        styleButton(button, false);
    }

    // NEW: same method with an option for bold text (used by the two arrow buttons)
    public static void styleButton(Button button, boolean bold) {

        String weight = bold ? "-fx-font-weight: bold;" : "";

        // normal look
        String normal = "-fx-background-color: #8E5572;" + "-fx-border-color: #8E5572;" + "-fx-text-fill: white;";

        // look while the mouse is over the button
        String hover = "-fx-background-color: #744560;" + "-fx-border-color: #744560;" + "-fx-text-fill: white;";

        // shape shared by all buttons (same 8 px radius as the number boxes)
        String shape = "-fx-border-width: 1;" + "-fx-background-radius: 8;" + "-fx-border-radius: 8;" + "-fx-padding: 6 14;" + "-fx-cursor: hand;" + weight;

        button.setStyle(normal + shape);
        button.setOnMouseEntered(event -> button.setStyle(hover + shape));
        button.setOnMouseExited(event -> button.setStyle(normal + shape));
    }

    public GanttGUI(ArrayList<SimulationResult.logs> logs) {

        this.logs = logs;               // save the logs
        timeSlices = new ArrayList<>(); // create an empty list to store the converted blocks to draw
        getTimeSlices();
        calculateFinalTime();
        displayGantt();
    }

    // method to convert scheduling logs into Gantt blocks
    public void getTimeSlices(){
        for(SimulationResult.logs log : logs){

            String processName = log.runningProcess;
            int startTime = log.time;
            int endTime = startTime + 1; // bec. each log represents one time unit

            if (log.note.startsWith("Context switch")) processName = "CS";
            
            else if (processName.equals("IDLE")) {
                processName = "IDLE";
                String[] parts = log.note.split("="); // extract ending time from the note
                endTime = Integer.parseInt(parts[1]);
            }
            else if (processName.isEmpty()) continue; // ignore logs that don't represent a running process
            
            addTimeSlice(startTime, endTime, processName);
           
        }
    }

    // method to add a timeSlice or merges it with previous one
    public void addTimeSlice(int startTime, int endTime, String processName){

        // check if there is a previous block
        if (!timeSlices.isEmpty()) {

            SimulationResult.TimeSlice last = timeSlices.get(timeSlices.size() - 1);

            // merge consecutive blocks of the same process
            if (last.processName.equals(processName) && last.endTime == startTime) {
                last.endTime = endTime;
                return; // no need to create another block
            }
        }

        // create a new block
        timeSlices.add(new SimulationResult.TimeSlice(startTime, endTime, processName));
    }
    
    // method to creates and style one Gantt chart block
    private Label createBlock(SimulationResult.TimeSlice slice){

        Label block = new Label(slice.processName);     // name the block
        int duration = slice.endTime - slice.startTime; // calc duration of this block

        // -- Styling of blocks --

        // set the block width according to its duration
        block.setPrefWidth(duration * 60);
        block.setMinWidth(duration * 60);
        block.setMaxWidth(duration * 60);
        
        block.setAlignment(Pos.CENTER); // center the name

        // Add some styling
        if (slice.processName.equals("CS")) {
            block.setStyle(
                "-fx-background-color: #D3D1C7;" +
                "-fx-text-fill: #444441;" +
                "-fx-border-color: white;" +
                "-fx-padding: 10;"
            );
        }
        else if (slice.processName.equals("IDLE")) {
            block.setStyle(
                "-fx-background-color: #F1EFE8;" +
                "-fx-text-fill: #444441;" +
                "-fx-border-color: white;" +
                "-fx-padding: 10;"
            );
        } 
        else
            block.setStyle(getProcessChipStyle(slice.processName) +"-fx-border-color: white;");

            block.setMinHeight(40);
            block.setPrefHeight(40);
            block.setMaxHeight(40);

        return block;
    }

    // method to build and display the complete gantt interface 
    private void displayGantt() {

        HBox ganttRow = new HBox(); // gantt chart blocks be arranged horizontally 
        HBox timelineRow = new HBox(); // timeline underneath the blocks

        // haeder of the Gantt chart
        HBox chartHeader = new HBox(8);
        chartHeader.setAlignment(Pos.CENTER_LEFT);

        Label chartTitle = new Label("Gantt chart: ");
        chartTitle.setStyle( "-fx-font-size: 12px;" + "-fx-text-fill: #777777;");
        chartHeader.getChildren().add(chartTitle);

        // chart header logic
        ArrayList<String> processNames = new ArrayList<>();

        for (SimulationResult.TimeSlice slice : timeSlices) { // add the processes
            String name = slice.processName;
            if (name.startsWith("P") && !processNames.contains(name)) {processNames.add(name);}
        }

        processNames.sort((a, b) -> Integer.compare(Integer.parseInt(a.substring(1)), Integer.parseInt(b.substring(1)))); // sort them
    

        for (String name : processNames) {        // add the colored label
            Label processLabel = new Label(name);
            processLabel.setStyle(getProcessChipStyle(name));
            chartHeader.getChildren().add(processLabel);
        }

        Label csLabel = new Label("CS"); // add cs label
        csLabel.setStyle("-fx-background-color: #D3D1C7;" + "-fx-text-fill: #444441;" + "-fx-background-radius: 8;" + "-fx-padding: 5 9;");
        chartHeader.getChildren().add(csLabel);

        Label idleLabel = new Label("Idle"); // add idle label
        idleLabel.setStyle("-fx-background-color: #F1EFE8;" + "-fx-text-fill: #444441;" + "-fx-background-radius: 8;" + "-fx-padding: 5 9;");
        chartHeader.getChildren().add(idleLabel);

        // timeSlice logic
        for (SimulationResult.TimeSlice slice : timeSlices) {

            // calculations of current time slice
            int duration = slice.endTime - slice.startTime;
            int width = duration * 60;

            // create its Gantt block
            Label block = createBlock(slice);
            ganttRow.getChildren().add(block);

            // add its starting time underneath (show 0 when there's chart, else hide it)
            String timeText = String.valueOf(slice.startTime);
            Label time = new Label(timeText);

            time.setMinWidth(width);
            time.setPrefWidth(width);
            time.setAlignment(Pos.CENTER_LEFT);

            timelineRow.getChildren().add(time);
        }

        // add the final ending time
        Label endTime = new Label(String.valueOf(finalTime));
        timelineRow.getChildren().add(endTime);

        // create label with information displayed beside the slider
        currentInfoLabel = new Label();

        // create the navigation components
        previousButton = new Button("←"); 
        nextButton = new Button("→");
        timeSlider = new Slider(0, finalTime, selectedTime);

        // their interaction logic
        previousButton.setOnAction(event -> {
            if (selectedTime > 0) {
                selectedTime--;
                updateSnapshot();
            }
        });

        nextButton.setOnAction(event -> {
            if (selectedTime < finalTime) {
                selectedTime++;
                updateSnapshot();
            }
        });

        // slider -> update selected time when moved
        timeSlider.valueProperty().addListener((observable, oldValue, newValue) -> {
            selectedTime = (int) Math.round(newValue.doubleValue());
            updateSnapshot();
        });


        // their styling

        // buttons -> make the arrows bold
        // EDITED: the arrows get the shared button shape first, then the bold text is added on top
        styleButton(previousButton, true);
        styleButton(nextButton, true);
        previousButton.setStyle(previousButton.getStyle() + "-fx-font-weight: bold;");
        nextButton.setStyle(nextButton.getStyle() + "-fx-font-weight: bold;");

        // slider -> no need for numbers or tick marks on the slider
        timeSlider.setShowTickLabels(false);
        timeSlider.setShowTickMarks(false);

        timeSlider.setMinWidth(Math.max(finalTime * 60, 1000));
        timeSlider.setPrefWidth(Math.max(finalTime * 60, 1000));
        timeSlider.setMaxWidth(Math.max(finalTime * 60, 1000));
        timeSlider.setBlockIncrement(1);
        timeSlider.setMajorTickUnit(1);
        timeSlider.setSnapToTicks(true);

        // arranging the components

        HBox navigation = new HBox(12);
        navigation.getChildren().addAll(previousButton, timeSlider, nextButton, currentInfoLabel);
        navigation.setAlignment(Pos.CENTER_LEFT);
        
        VBox ganttBox = new VBox(10); // one box for Gantt chart, timeline
        ganttBox.getChildren().addAll(chartHeader, ganttRow, timelineRow, navigation);

        ganttBox.setPadding(new Insets(15)); // add space between border and content

        // draw rounded border 
        ganttBox.setStyle(
            "-fx-border-color: #D5D9E2;" +
            "-fx-border-radius: 12;" +
            "-fx-background-radius: 12;" +
            "-fx-background-color: white;"
        );

        ganttBox.setMaxWidth(Double.MAX_VALUE); // allow Gantt box to use the available width

        // Tier 1 information box
        VBox tier1Box = new VBox(10);
        Label tier1Title = new Label("Tier 1: round robin");

        tier1Info = new FlowPane(6, 6);
        tier1Info.setMaxWidth(Double.MAX_VALUE);

        tier1Title.setMaxWidth(Double.MAX_VALUE);
        tier1Title.setPadding(new Insets(6, 10, 6, 10));
        tier1Title.setStyle( "-fx-background-color: #8E5572;" + "-fx-text-fill: white;" + "-fx-background-radius: 8 8 0 0;" );

        tier1Box.getChildren().addAll(tier1Title, tier1Info);
        tier1Box.setPadding(new Insets(10));
        tier1Box.setStyle("-fx-background-color: #F4F5F8;" + "-fx-background-radius: 12;");

        // Tier 2 information box
        VBox tier2Box = new VBox(10);
        Label tier2Title = new Label("Tier 2: priority with aging");

        tier2Info = new FlowPane(6, 6);
        tier2Info.setMaxWidth(Double.MAX_VALUE); // allow info label to use the available width

        tier2Title.setMaxWidth(Double.MAX_VALUE);
        tier2Title.setPadding(new Insets(6, 10, 6, 10));
        tier2Title.setStyle( "-fx-background-color: #8E5572;" + "-fx-text-fill: white;" + "-fx-background-radius: 8 8 0 0;" );

        tier2Box.getChildren().addAll(tier2Title, tier2Info);
        tier2Box.setPadding(new Insets(10));  // add space between content and box border
        tier2Box.setStyle("-fx-background-color: #F4F5F8;" + "-fx-background-radius: 12;");

        // put both queue boxes beside each other
        HBox queues = new HBox(15);
        queues.getChildren().addAll(tier1Box, tier2Box);

        // give both boxes the same width, based on the GanttGUI width
        tier1Box.prefWidthProperty().bind(this.widthProperty().multiply(0.47));
        tier1Box.minWidthProperty().bind(this.widthProperty().multiply(0.47));
        tier1Box.maxWidthProperty().bind(this.widthProperty().multiply(0.47));

        tier2Box.prefWidthProperty().bind(this.widthProperty().multiply(0.47));
        tier2Box.minWidthProperty().bind(this.widthProperty().multiply(0.47));
        tier2Box.maxWidthProperty().bind(this.widthProperty().multiply(0.47));

        // add everything to GanttGUI
        this.getChildren().clear(); // remove old displayed blocks
        this.setSpacing(15);

        this.getChildren().add(ganttBox);
        if (showQueues) this.getChildren().add(queues);

        updateSnapshot();
    }

    // method to update the Gantt chart when a new scheduling simulation is executed
    public void updateGantt(ArrayList<SimulationResult.logs> logs) {
        updateGantt(logs, true);
    }

    public void updateGantt(ArrayList<SimulationResult.logs> logs, boolean showQueues) {

        this.logs = logs;   // replace the old logs with the new simulation logs
        this.showQueues = showQueues; // to distinguish between 2 scheduler algorithms

        timeSlices.clear(); // clear old data
        getTimeSlices();
        calculateFinalTime();

        selectedTime = 0;  // start navigation again from time zero
        displayGantt();    // display the new chart
    }

    private void calculateFinalTime() {
        finalTime = 0;
        for(SimulationResult.TimeSlice slice : timeSlices){ // check the ending time of every Gantt block
            if (slice.endTime > finalTime) finalTime = slice.endTime; // keep the largest ending time
        }
    }

    // method to refresh the information displayed for queues when the selected time changes
    private void updateSnapshot() {

        timeSlider.setValue(selectedTime);  // update slider to match the selected time

        // show the selected time
        String info = "t=" + selectedTime;

        if(!timeSlices.isEmpty() && selectedTime < finalTime) {

            String running = getRunningProcessAtTime(selectedTime);

            if (running.equals("CS")) {
                info += ", CS time";
            }
            else if (!running.equals("IDLE")) {
                info += ", runs " + running;
            }
            else {
                info += ", CPU idle";
            }
        }
        currentInfoLabel.setText(info); // display the info label beside the slider
        
        updateQueueDisplay(tier1Info, getQueueStateAtTime(selectedTime, true)); // get and display diff processes of tier1 queue state at that time
        updateQueueDisplay(tier2Info, getQueueStateAtTime(selectedTime, false)); // get and display diff processes of tier2 queue state at that time
        previousButton.setDisable(selectedTime == 0);  // disable previous button when time zero is reached
        nextButton.setDisable(selectedTime == finalTime);  // disable next button when final time is reached
    }

    // method to find the recent recorded queue state at/before the selected time
    private String getQueueStateAtTime(int time, boolean tier1) {

        String state = "[No snapshot recorded]";

        // search through the scheduling logs in chronological order
        for (SimulationResult.logs log : logs) {

            if (log.time > time) break; // Stop searching when the log belongs to a future time
    
            String currentState;

            if (tier1) currentState = log.tier1;  // if tier1 is true, get the Tier 1 queue snapshot
            else currentState = log.tier2;        // if not, get Tier2 queue
        
            // if this log contains info, save it
            if (currentState != null && !currentState.isEmpty()) {
                state = currentState;
            }
        }

        return state;
    }

    // method to create the colored process labels in the 2 tier boxes
    private void updateQueueDisplay(FlowPane pane, String queueState) {

        pane.getChildren().clear(); // remove previous queue labels

        // handle an empty queue & give it coloured label style
        if (queueState == null || queueState.equals("[]") ||  
            queueState.equals("[Empty]") || queueState.equals("[No snapshot recorded]")){

            String message;
            if(queueState == null || queueState.trim().isEmpty() || queueState.trim().equals("[]")){
                message = "[Empty]";
            }
            else{
                message = queueState.trim();
            }

            Label emptyChip = new Label(message);
            emptyChip.setStyle("-fx-background-color: white;" + "-fx-border-color: #D5D9E2;" + "-fx-border-radius: 8;" + "-fx-text-fill: #8A90A0;" + "-fx-background-radius: 8;" + "-fx-padding: 5 9;");
            pane.getChildren().add(emptyChip);
            return;
        }

        // remove [ ] from the string
        String content = queueState.trim();

        if (content.startsWith("[") && content.endsWith("]")) {
            content = content.substring(1, content.length() - 1);
        }

        // separate processes (by splitting queue before each new name P1, P2,..)
        String[] processes = content.split(",\\s*(?=P\\d+\\b)");

        // create a colored label for every process
        for (String process : processes) {

            process = process.trim();
            String processName = process.split("\\s+")[0]; // get the process name, such as P1 or P2
            Label chip = new Label(process); // create the label
            chip.setStyle(getProcessChipStyle(processName)); // apply its process color
            pane.getChildren().add(chip); // add it to the FlowPane

        }
    }

    // method to get the displayed running process
    private String getRunningProcessAtTime(int time) {

        for (SimulationResult.TimeSlice slice : timeSlices) {
            if (time >= slice.startTime && time < slice.endTime) { // check if this time belongs to this block
                return slice.processName;
            }
        }

    return "Finished";
    }
}
