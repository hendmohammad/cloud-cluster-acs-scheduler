import javafx.util.converter.IntegerStringConverter;
import javafx.geometry.Insets;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.collections.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.*;
import javafx.scene.layout.Priority;
import javafx.geometry.Pos;


public class InputTableGUI extends VBox {

    // create a process "input" table & a list to store processes
    private TableView<Process> inputTable;
    private ObservableList<Process> processes;

    private TextField QField;
    private TextField CSField;

    private ComboBox<String> algorithmBox;

    private Button addButton;
    private Button runButton;

    // for connecting the processes with its metrics & gantt chart
    private MetricsGUI metricsGUI;
    private GanttGUI ganttGUI;

    // NEW: style of the small white rounded box that shows each number in the table (same radius as the buttons)
    private static final String NUMBER_BOX_STYLE =
        "-fx-background-color: white;" +
        "-fx-border-color: #D5D9E2;" +
        "-fx-border-width: 1;" +
        "-fx-border-radius: 8;" +
        "-fx-background-radius: 8;" +
        "-fx-padding: 4 8;" +
        "-fx-text-fill: #333333;";

        // NEW: style of the text field shown while a number is being edited (same shape as the box, mauve border)
    private static final String NUMBER_EDIT_STYLE =
        "-fx-background-color: white;" +
        "-fx-background-insets: 0;" +              // removes the default layered background
        "-fx-border-color: #8E5572;" +             // mauve border = "this box is being edited"
        "-fx-border-width: 1;" +
        "-fx-border-radius: 8;" +
        "-fx-background-radius: 8;" +
        "-fx-padding: 4 8;" +
        "-fx-text-fill: #333333;" +
        "-fx-focus-color: transparent;" +          // removes the default blue focus ring
        "-fx-faint-focus-color: transparent;";

    public InputTableGUI() {

        // create the title label
        Label inputTitle = new Label("Input");
        inputTitle.setStyle("-fx-text-fill: #777777; -fx-font-size: 12px;");

        inputTable = new TableView<>();

        // create columns
        TableColumn<Process, String> processColumn = new TableColumn<>("Process");
        TableColumn<Process, Integer> arrivalColumn = new TableColumn<>("Arrival");   // EDITED: shorter header names, as in the photo
        TableColumn<Process, Integer> burstColumn = new TableColumn<>("Burst");       // EDITED: shorter header name
        TableColumn<Process, Integer> prioColumn = new TableColumn<>("Priority");     // EDITED: shorter header name

        // NEW: headers are not clickable for sorting (removes the sort arrow and the hover effect)
        processColumn.setSortable(false);
        arrivalColumn.setSortable(false);
        burstColumn.setSortable(false);
        prioColumn.setSortable(false);

        // connect columns to process.java class getters
        processColumn.setCellValueFactory(
            new PropertyValueFactory<>("name"));

        arrivalColumn.setCellValueFactory(
            new PropertyValueFactory<>("arrival"));

        burstColumn.setCellValueFactory(
            new PropertyValueFactory<>("burst"));

        prioColumn.setCellValueFactory(
            new PropertyValueFactory<>("prio"));

        // enable editing the table
        inputTable.setEditable(true);

        // make each column editable + display a coloured label instead of normal text in the process column
        // processColumn.setCellFactory( // Name column
        //     TextFieldTableCell.forTableColumn());
        processColumn.setCellFactory(column -> new TableCell<Process, String>() { // create a cell of our own type not normal text cell

            @Override
            protected void updateItem(String item, boolean empty){

                super.updateItem(item, empty); // item -> processName , empty -> to check the cell used or not

                if(empty || item == null){ // clear the content, if the cell has no process "imp for refreshing"
                    setGraphic(null);
                    setText(null);
                }
                else{
                    Label processChip = new Label(item); // create coloured label
                    processChip.setStyle(GanttGUI.getProcessChipStyle(item));

                    setGraphic(processChip); // put the coloured label in the cell
                    setText(null);  // remove the ordinary text from the cell
                    setAlignment(Pos.CENTER);
                }
                styleTableCell(this);
            }
        });

        processColumn.setOnEditCommit(event ->
            event.getRowValue().setName(event.getNewValue()));
        
        // EDITED: the three number columns now share one cell type (rounded white boxes)
        arrivalColumn.setCellFactory(column -> createNumberCell());

        arrivalColumn.setOnEditCommit(event ->
            event.getRowValue().setArrival(event.getNewValue()));

        burstColumn.setCellFactory(column -> createNumberCell()); // EDITED: Burst column, same box cell

        burstColumn.setOnEditCommit(event -> {
            event.getRowValue().setBurst(event.getNewValue());
            event.getRowValue().remaining_time = event.getNewValue();
        });

        prioColumn.setCellFactory(column -> createNumberCell()); // EDITED: Priority column, same box cell

        prioColumn.setOnEditCommit(event ->
            event.getRowValue().setPrio(event.getNewValue()));

        // add columns
        inputTable.getColumns().addAll(processColumn, arrivalColumn, burstColumn, prioColumn);

        // store processes in the list
        processes = FXCollections.observableArrayList();
        processes.add(new Process("P1", 0, 1, 1));
        processes.add(new Process("P2", 1, 1, 1));
        processes.add(new Process("P3", 4, 1, 1));
        inputTable.setItems(processes); //connect the list to the table

        // numerical input fields
        Label QLabel = new Label("RR Quantum Time");
        QField = new TextField();

        Label CSLabel = new Label("Context Switching");
        CSField = new TextField();

        VBox QInput = new VBox(5);
        QInput.getChildren().addAll(QLabel, QField);

        VBox CSInput = new VBox(5);
        CSInput.getChildren().addAll(CSLabel, CSField);

        QField.setMaxWidth(Double.MAX_VALUE);
        CSField.setMaxWidth(Double.MAX_VALUE);
       
        // Scheduling algorithm dropdown
        algorithmBox = new ComboBox<>();
        algorithmBox.getItems().add("ACS");
        algorithmBox.getItems().add("PRE-SJF");
        algorithmBox.setValue("ACS");

        VBox algorithmInput = new VBox(5);
        algorithmInput.getChildren().addAll(algorithmBox);

        // buttons
        addButton = new Button("+ Add Process");
        runButton = new Button("Run Scheduler");

        GanttGUI.styleButton(addButton); // NEW: same shape for every button
        GanttGUI.styleButton(runButton); // NEW: same shape for every button

        addButton.setOnAction(event -> {
            int num = processes.size() + 1;
            Process p = new Process("P" + num, 0, 1, 1);
            processes.add(p);
        });

        runButton.setOnAction(event -> {
            System.out.println("Run button clicked");

                // convert the table's ObservableList into a Process array
                Process[] processArray = new Process[processes.size()];

                for(int i=0; i < processes.size(); i++) {
                    Process p = processes.get(i);
                    processArray[i] = new Process(p.getName(), p.getArrival(), p.getBurst(), p.getPrio());
                }

                // get the input values
                int cs = getContextSwitching();

                if (algorithmBox.getValue().equals("ACS")){

                    // get the input values
                    int quantum = getQuantumTime();

                    // run ACS
                    Scheduler scheduler = new Scheduler(processArray, quantum, cs);
                    scheduler.Schedule();

                    ganttGUI.updateGantt(scheduler.tracer.logs); // update Gantt chart
                }

                else if (algorithmBox.getValue().equals("PRE-SJF")){

                    PreemptiveSJF sjf = new PreemptiveSJF(processArray, cs);
                    sjf.Schedule();
                    ganttGUI.updateGantt(sjf.logs, false);

                }

                metricsGUI.calc(processArray); // update metrics
        });

        // arrange buttons horizontally
        HBox buttons = new HBox(10);
        buttons.getChildren().addAll(addButton, runButton);

        // arrange others vertically
        setSpacing(15);
        setPadding(new Insets(15));

        getChildren().addAll(inputTitle, inputTable, QInput, CSInput, algorithmInput, buttons);

        // styling table
        inputTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        inputTable.setStyle("-fx-table-cell-border-color: transparent;" + "-fx-table-header-border-color: transparent;" + "-fx-background-color: transparent;" + "-fx-selection-bar: transparent;" + "-fx-selection-bar-non-focused: transparent;" + "-fx-focus-color: transparent;" + "-fx-faint-focus-color: transparent;");

        inputTable.setRowFactory(table -> new TableRow<Process>(){
            @Override
            protected void updateItem(Process item, boolean empty){
                super.updateItem(item, empty);

                setStyle("-fx-background-color: transparent;" + "-fx-background-insets: 0;");
            }
        });

        inputTable.setFixedCellSize(36);   // EDITED: taller rows (was 30) so the rounded boxes fit, as in the photo
        inputTable.setMinHeight(160);      // EDITED: was 0. The table can never become shorter than its header + 3 rows
        inputTable.setPrefHeight(160);     // EDITED: was 150. Starting height that fits the header + 3 rows
        // set the columns width
        processColumn.setPrefWidth(120);
        arrivalColumn.setPrefWidth(150);
        burstColumn.setPrefWidth(150);
        prioColumn.setPrefWidth(150);
        // align them to the center
        processColumn.setStyle("-fx-alignment: CENTER;");
        arrivalColumn.setStyle("-fx-alignment: CENTER;");
        burstColumn.setStyle("-fx-alignment: CENTER;");
        prioColumn.setStyle("-fx-alignment: CENTER;");

        // allow the table to use the available vertical space
        VBox.setVgrow(inputTable, Priority.ALWAYS);

        setStyle(  // add rounded border around input panel
            "-fx-border-color: #D5D9E2;" + 
            "-fx-border-radius: 12;" +
            "-fx-background-radius: 12;" +
            "-fx-background-color: white;" 
        );
        setPadding(new Insets(15)); // space between border and component
        setSpacing(15);  // space between components
    }

    // NEW: creates one number cell. It shows the value inside a small white rounded box,
    // turns into a text field when clicked, and goes back to the box after editing
    private TextFieldTableCell<Process, Integer> createNumberCell() {

        return new TextFieldTableCell<Process, Integer>(new IntegerStringConverter()) {

            // puts the current value inside the rounded box (used when the cell is not being edited)
            private void showBox() {

                if (isEmpty() || getItem() == null) { // empty row: show nothing
                    setGraphic(null);
                    setText(null);
                    return;
                }

                Label box = new Label(String.valueOf(getItem())); // the number
                box.setMinWidth(50);                              // same width for every box
                box.setAlignment(Pos.CENTER);
                box.setStyle(NUMBER_BOX_STYLE);

                setText(null);       // remove the plain text
                setGraphic(box);     // show the box instead
                setAlignment(Pos.CENTER);
            }

            @Override
            public void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);

                if (!isEditing()) showBox(); // while editing, keep the text field

                styleTableCell(this);
            }

            @Override
            public void cancelEdit() {
                super.cancelEdit();
                showBox(); // go back to the box when editing is cancelled
            }

            // NEW: runs when the cell turns into a text field. It gives the field the same look as the box
            @Override
            public void startEdit() {
                super.startEdit();

                if (getGraphic() instanceof TextField) {
                    TextField field = (TextField) getGraphic();
                    field.setAlignment(Pos.CENTER);     // number in the middle, like the box
                    field.setMaxWidth(70);              // same small width as the box instead of the full cell
                    field.setStyle(NUMBER_EDIT_STYLE);  // the style above
                }
            }
        };
    }

    // Accessors for scheduler connection later
    // Allow the main GUI to access the table's processes
    public ObservableList<Process> getProcesses() {
        return processes;
    }

    public int getQuantumTime() {
        return Integer.parseInt(QField.getText());
    }

    public int getContextSwitching() {
        return Integer.parseInt(CSField.getText());
    }

    public void setMetricsGUI(MetricsGUI metricsGUI) {
        this.metricsGUI = metricsGUI;
    }

    public void setGanttGUI(GanttGUI ganttGUI) {
        this.ganttGUI = ganttGUI;
    }

    private void styleTableCell(TableCell<Process, ?> cell){
        // EDITED: the grey bottom line under each cell is back (same line as in the metrics table)
        cell.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: #333333;" +
            "-fx-border-color: transparent transparent #E1E1E1 transparent;" + // line only under the cell
            "-fx-border-width: 0 0 1 0;" +                                     // 1 px thick, bottom side only
            "-fx-background-insets: 0;"
        );
    }
}
