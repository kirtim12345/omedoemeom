import java.util.ArrayList;
import java.util.List;

public class Robot {
    int id;
    int x;
    int y;
    int csX;
    int csY;
    double charge;
    String state;
    Task task;
    List<Integer> pathX;
    List<Integer> pathY;
    int pathStep;
    int pathTotal;
    boolean justAssigned;

    public Robot(int id, int x, int y, int csX, int csY) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.csX = csX;
        this.csY = csY;
        this.charge = 100.0;
        this.state = "IDLE";
        this.task = null;
        this.pathX = new ArrayList<>();
        this.pathY = new ArrayList<>();
        this.pathStep = 0;
        this.pathTotal = 0;
        this.justAssigned = false;
    }

    public boolean calculatePath(int startX, int startY, int targetX, int targetY, Installation inst) {
        pathX.clear();
        pathY.clear();
        List<Integer> visitedX = new ArrayList<>();
        List<Integer> visitedY = new ArrayList<>();
        pathX.add(startX);
        pathY.add(startY);
        visitedX.add(startX);
        visitedY.add(startY);
        while (!pathX.isEmpty()) {
            int currX = pathX.get(pathX.size() - 1);
            int currY = pathY.get(pathY.size() - 1);
            
            if (currX == targetX && currY == targetY) return true;
            
            boolean moved = false;
            int[][] dirs = {{-1, 0}, {0, -1}, {1, 0}, {0, 1}};
            for (int[] d : dirs) {
                int nx = currX + d[0], ny = currY + d[1];
                if (nx >= 1 && nx <= inst.width && ny >= 1 && ny <= inst.height) {
                    String cell = inst.grid[ny - 1][nx - 1];
                    boolean canPass = (nx == targetX && ny == targetY) || (!cell.contains("##") && !cell.contains("S") && !cell.contains("C") && !cell.contains("O"));
                    if (canPass) {
                        boolean vis = false;
                        for (int i = 0; i < visitedX.size(); i++) {
                            if (visitedX.get(i) == nx && visitedY.get(i) == ny) { vis = true; break; }
                        }
                        if (!vis) {
                            pathX.add(nx); pathY.add(ny);
                            visitedX.add(nx); visitedY.add(ny);
                            moved = true;
                            break;
                        }
                    }
                }
            }
            if (!moved) {
                pathX.remove(pathX.size() - 1);
                pathY.remove(pathY.size() - 1);
            }
        }
        return false;
    }

    public void checkTasks(List<Task> tasks, List<Obj> objects, Installation inst) {
        if (this.state.equals("IDLE")) {
            for (Task t : tasks) {
                if (!t.assigned) {
                    int objX = -1;
                    int objY = -1;
                    for (Obj o : objects) {
                        if (o.id == t.objId) { objX = o.x; objY = o.y; break; }
                    }
                    
                    boolean canReachObj = calculatePath(this.x, this.y, objX, objY, inst);
                    int d1 = this.pathX.size() - 1;
                    boolean canReachDest = calculatePath(objX, objY, t.destX, t.destY, inst);
                    int d2 = this.pathX.size() - 1;
                    boolean canReachCS = calculatePath(t.destX, t.destY, this.csX, this.csY, inst);
                    int d3 = this.pathX.size() - 1;
                    
                    if (canReachObj && canReachDest && canReachCS) {
                        double cost = (d1 + d2 + d3) * 0.5;
                        if (this.charge >= cost) {
                            calculatePath(this.x, this.y, objX, objY, inst);
                            this.pathTotal = this.pathX.size();
                            this.pathStep = 1;
                            t.assigned = true;
                            t.robId = this.id;
                            this.task = t;
                            this.state = "BUSY GOING TO OBJECT (" + this.pathStep + "/" + this.pathTotal + ")";
                            this.justAssigned = true;
                            break;
                        }
                    }
                }
            }
        }
    }

    public void processStep(Installation installation, List<Task> tasks, List<Obj> objects) {

        if (this.x == this.csX && this.y == this.csY) {
            installation.grid[this.y - 1][this.x - 1] = "S" + this.id + " ";
        } else {
            String bg = ".. ";
            for (Obj o : objects) {
                if (o.x == this.x && o.y == this.y) {
                    bg = "O" + o.id + " ";
                    break;
                }
            }
            installation.grid[this.y - 1][this.x - 1] = bg;
        }

        boolean moved = false;

        if (this.justAssigned) {
            this.justAssigned = false;
        } else {
            if (!this.pathX.isEmpty()) {
                int nextX = this.pathX.get(0);
                int nextY = this.pathY.get(0);
                if (nextX == this.x && nextY == this.y) {
                    this.pathX.remove(0);
                    this.pathY.remove(0);
                }
                if (!this.pathX.isEmpty()) {
                    this.x = this.pathX.remove(0);
                    this.y = this.pathY.remove(0);
                    this.pathStep++;
                    this.state = this.state.substring(0, this.state.indexOf('(')) + "(" + this.pathStep + "/" + this.pathTotal + ")";
                    moved = true;
                }
            }
            if (this.pathX.isEmpty()) {
                if (this.state.contains("OBJECT")) {
                for (Obj o : objects) {
                    if (o.id == this.task.objId) {
                        o.x = -1;
                        o.y = -1;
                        break;
                    }
                }
                if (calculatePath(this.x, this.y, this.task.destX, this.task.destY, installation)) {
                    this.pathTotal = this.pathX.size();
                    this.pathStep = 1;
                    this.pathX.remove(0);
                    this.pathY.remove(0);
                    this.state = "BUSY GOING TO DESTINATION (" + this.pathStep + "/" + this.pathTotal + ")";
                }
            } else if (this.state.contains("DESTINATION")) {
                for (Obj o : objects) {
                    if (o.id == this.task.objId) {
                        o.x = this.task.destX;
                        o.y = this.task.destY;
                        o.hasTask = false;
                        break;
                    }
                }
                installation.grid[this.task.destY - 1][this.task.destX - 1] = "O" + this.task.objId + " ";
                tasks.remove(this.task);
                this.task = null;
                
                this.state = "IDLE";
                checkTasks(tasks, objects, installation);
                
                if (this.state.equals("IDLE")) {
                    if (calculatePath(this.x, this.y, this.csX, this.csY, installation)) {
                        this.pathTotal = this.pathX.size();
                        this.pathStep = 1;
                        this.pathX.remove(0);
                        this.pathY.remove(0);
                        this.state = "BUSY GOING TO CHARGING STATION (" + this.pathStep + "/" + this.pathTotal + ")";
                    }
                }
            } else if (this.state.contains("CHARGING STATION")) {
                if (this.x == this.csX && this.y == this.csY) {
                    if (this.charge < 100.0) {
                        this.state = "CHARGING";
                    } else {
                        this.state = "IDLE";
                    }
                }
            }
            }
        }

        if (moved) {
            this.charge -= 0.5;
        } else {
            if (this.x == this.csX && this.y == this.csY) {
                this.charge += 10.0;
                if (this.charge >= 100.0) {
                    this.charge = 100.0;
                    if (this.state.equals("CHARGING")) {
                        this.state = "IDLE";
                    }
                }
            } else {
                this.charge -= 0.2;
            }
        }

        if (installation.grid[this.y - 1][this.x - 1].startsWith("R") || installation.grid[this.y - 1][this.x - 1].startsWith("C")) {
            installation.grid[this.y - 1][this.x - 1] = "RR ";
        } else if (this.state.equals("CHARGING")) {
            installation.grid[this.y - 1][this.x - 1] = "C" + this.id + " ";
        } else {
            installation.grid[this.y - 1][this.x - 1] = "R" + this.id + " ";
        }
    }
}