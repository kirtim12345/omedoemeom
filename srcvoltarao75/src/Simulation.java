import java.util.List;
import java.util.Scanner;

public class Simulation {
    Installation installation;
    List<Robot> robots;
    List<Obj> objects;
    List<Task> tasks;
    int stepCount;

    public Simulation(Installation installation, List<Robot> robots, List<Obj> objects, List<Task> tasks) {
        this.installation = installation;
        this.robots = robots;
        this.objects = objects;
        this.tasks = tasks;
        this.stepCount = 0;
    }

    public void start(Scanner in) {
        System.out.println("Step count: " + stepCount);
        
        installation.printMap();

        System.out.println("\nROBOTS");
        for (int i = 0; i < robots.size(); i++) {
            Robot r = robots.get(i);
            String tStr = r.task != null ? "(O" + r.task.objId + " --> " + r.task.destX + ";" + r.task.destY + ")" : "NONE";
            System.out.printf("[R%d] pos=%d;%d charge=%.2f%% state=%s task=%s\n", r.id, r.x, r.y, r.charge, r.state, tStr);
        }
        System.out.println("\nTASKS");
        for (Task t : tasks) {
            if (t.assigned) {
                System.out.printf("(O%d --> %d;%d) - ASSIGNED TO R%d\n", t.objId, t.destX, t.destY, t.robId);
            } else {
                System.out.printf("(O%d --> %d;%d) - AVAILABLE\n", t.objId, t.destX, t.destY);
            }
        }
        System.out.println();
        
        while (true) {
            System.out.print("Enter command: ");
            if (!in.hasNextLine()) break;
            String cmd = in.nextLine().trim();
            if (cmd.isEmpty()) continue;
            
            String[] cmdParts = cmd.split("\\s+");
            String baseCmd = cmdParts[0];

            if (baseCmd.equals("exit")) {
                if (cmdParts.length != 1) {
                    System.out.println("Invalid number of arguments.");
                    continue;
                }
                break;
            } else if (baseCmd.equals("help")) {
                if (cmdParts.length != 1) {
                    System.out.println("Invalid number of arguments.");
                    continue;
                }
                System.out.println("[Help - List of commands]");
                System.out.println("help - Show list of commands");
                System.out.println("step - Run next simulation step");
                System.out.println("add-task <obj-id> <dest-x> <dest-y> - Add new task");
                System.out.println("get-robot <id> - Get robot information");
                System.out.println("exit - Exit the simulation");
            } else if (baseCmd.equals("step")) {
                if (cmdParts.length != 1) {
                    System.out.println("Invalid number of arguments.");
                    continue;
                }
                
                stepCount++;
                System.out.println("Step count: " + stepCount);
                
                for (Robot r : robots) {
                    r.checkTasks(tasks, objects, installation);
                }

                for (Robot r : robots) {
                    r.processStep(installation, tasks, objects);
                }

                installation.printMap();

                System.out.println("\nROBOTS");
                for (Robot r : robots) {
                    String tStr = r.task != null ? "(O" + r.task.objId + " --> " + r.task.destX + ";" + r.task.destY + ")" : "NONE";
                    System.out.printf("[R%d] pos=%d;%d charge=%.2f%% state=%s task=%s\n", r.id, r.x, r.y, r.charge, r.state, tStr);
                }
                System.out.println("\nTASKS");
                for (Task t : tasks) {
                    if (t.assigned) {
                        System.out.printf("(O%d --> %d;%d) - ASSIGNED TO R%d\n", t.objId, t.destX, t.destY, t.robId);
                    } else {
                        System.out.printf("(O%d --> %d;%d) - AVAILABLE\n", t.objId, t.destX, t.destY);
                    }
                }
                System.out.println();
            } else if (baseCmd.equals("add-task")) {
                if (cmdParts.length != 4) {
                    System.out.println("Invalid number of arguments.");
                    continue;
                }
                int objId = Integer.parseInt(cmdParts[1]);
                int destX = Integer.parseInt(cmdParts[2]);
                int destY = Integer.parseInt(cmdParts[3]);
                if (objId < 1 || objId > objects.size()) {
                    System.out.println("Object with ID " + objId + " not found.");
                    continue;
                }
                if (destX < 1 || destX > installation.width || destY < 1 || destY > installation.height || !installation.grid[destY - 1][destX - 1].equals(".. ")) {
                    System.out.println("Invalid destination.");
                    continue;
                }
                if (objects.get(objId - 1).hasTask) {
                    System.out.println("Object already associated to a task.");
                    continue;
                }
                objects.get(objId - 1).hasTask = true;
                tasks.add(new Task(objId, destX, destY));
            } else if (baseCmd.equals("get-robot")) {
                if (cmdParts.length != 2) {
                    System.out.println("Invalid number of arguments.");
                    continue;
                }
                int rId = Integer.parseInt(cmdParts[1]);
                if (rId < 1 || rId > robots.size()) {
                    System.out.println("Robot with ID " + rId + " not found.");
                    continue;
                }
                Robot r = robots.get(rId - 1);
                String tStr = r.task != null ? "(O" + r.task.objId + " --> " + r.task.destX + ";" + r.task.destY + ")" : "NONE";
                System.out.printf("[R%d] pos=%d;%d charge=%.2f%% state=%s task=%s\n", r.id, r.x, r.y, r.charge, r.state, tStr);
            } else {
                System.out.println("Unknown command.");
            }
        }
    }
}