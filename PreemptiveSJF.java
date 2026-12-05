import java.util.ArrayList;

public class PreemptiveSJF {

    Process[] processes;
    int context_switching;

    // store logs for updating the Gantt Chart
    public ArrayList<SimulationResult.logs> logs = new ArrayList<>(); 

    public PreemptiveSJF(Process[] processes, int cs) {
        this.processes = processes;
        this.context_switching = cs;
    }

    public void Schedule() {

        int curr_time = 0;          
        int finished_p = 0;        
        Process last_process = null;

        logs.clear();

        while (finished_p < processes.length){

            // find the arrived process with the shortest remaining_time
            Process shortest_process = null;
            for (Process p : processes){
                if (p.arrival_time <= curr_time && p.remaining_time > 0) {
                    if (shortest_process == null || p.remaining_time < shortest_process.remaining_time) {
                        shortest_process = p;
                    }
                }
            }

            // nothing arrived, CPU waits and still checks arrivals each time unit
            if (shortest_process == null){
                curr_time++;
                last_process = null;
                continue;
            }

            // adding cs time between diff processes (before executing that new process)
            if (last_process != null && last_process != shortest_process){  // no cs added before the first process, or the same process running in consecutive time units

                // increment curr_time sec by sec during cs + record each cs row per time unit
                for (int i=0; i < context_switching; i++){
                    
                    logs.add(new SimulationResult.logs(
                        curr_time, "", "", "", "Context switch"
                    ));

                    curr_time++;
                }

                // evaluate again what's the shortest process after CS "a process may arrive during cs time with smaller remaining time"
                shortest_process = null;

                for (Process p : processes) {
                    if(p.arrival_time <= curr_time && p.remaining_time > 0){
                        if(shortest_process == null || p.remaining_time < shortest_process.remaining_time){
                            shortest_process = p;
                        }
                    }
                }
            }

            // save first response time 
            if (shortest_process.first_response_time == -1){
                shortest_process.first_response_time = curr_time;
            }

            // record the running process
            logs.add(new SimulationResult.logs(
                curr_time, shortest_process.name, "", "", "SRTF run"
            ));

            // updating time each 1 time unit
            curr_time++;
            shortest_process.remaining_time--;

            // finished?
            if (shortest_process.remaining_time == 0) {
                shortest_process.finish_time = curr_time;
                finished_p++;
            }

            last_process = shortest_process; // the last executed process is stored here, to compare with the new process that will be newly stored as the shortest one
        }
    }
}
