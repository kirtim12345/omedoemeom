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
        
        boolean[][] visited = new boolean[inst.height + 1][inst.width + 1];
        
        pathX.add(startX);
        pathY.add(startY);
        visited[startY][startX] = true;
        
        while (!pathX.isEmpty()) {
            int currX = pathX.get(pathX.size() - 1);
            int currY = pathY.get(pathY.size() - 1);
            
            if (currX == targetX && currY == targetY) {
                return true;
            }
            
            boolean moved = false;
            int[][] dirs = {{-1, 0}, {0, -1}, {1, 0}, {0, 1}};
            
            for (int i = 0; i < dirs.length; i++) {
                int nx = currX + dirs[i][0];
                int ny = currY + dirs[i][1];
                
                if (nx >= 1 && nx <= inst.width && ny >= 1 && ny <= inst.height) {
                    String cell = inst.grid[ny - 1][nx - 1];
                    boolean isTarget = (nx == targetX && ny == targetY);
                    boolean isFree = !cell.contains("##") && !cell.contains("S") && !cell.contains("C") && !cell.contains("O");
                    
                    if (isTarget || isFree) {
                        if (!visited[ny][nx]) {
                            pathX.add(nx);
                            pathY.add(ny);
                            visited[ny][nx] = true;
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
            for (int i = 0; i < tasks.size(); i++) {
                Task t = tasks.get(i);
                if (!t.assigned) {
                    int objX = -1;
                    int objY = -1;
                    for (int j = 0; j < objects.size(); j++) {
                        Obj o = objects.get(j);
                        if (o.id == t.objId) {
                            objX = o.x;
                            objY = o.y;
                            break;
                        }
                    }
                    
                    if (calculatePath(this.x, this.y, objX, objY, inst)) {
                        int d1 = this.pathX.size() - 1;
                        if (calculatePath(objX, objY, t.destX, t.destY, inst)) {
                            int d2 = this.pathX.size() - 1;
                            if (calculatePath(t.destX, t.destY, this.csX, this.csY, inst)) {
                                int d3 = this.pathX.size() - 1;
                                double cost = (d1 + d2 + d3) * 0.5 + 0.6;
                                
                                if (this.charge >= cost) {
                                    calculatePath(this.x, this.y, objX, objY, inst);
                                    this.pathTotal = this.pathX.size() - 1;
                                    this.pathX.remove(0);
                                    this.pathY.remove(0);
                                    this.pathStep = 1;
                                    t.assigned = true;
                                    t.robId = this.id;
                                    this.task = t;
                                    this.state = "BUSY GOING TO OBJECT (" + this.pathStep + "/" + this.pathTotal + ")";
                                    this.justAssigned = true;
                                    return;
                                }
                            }
                        }
                    }
                    // Limpar a lista para evitar o Runtime Error se a tarefa não for aceite
                    this.pathX.clear();
                    this.pathY.clear();
                }
            }
        }
    }

    public void processStep(Installation installation, List<Task> tasks, List<Obj> objects) {

        if (this.x == this.csX && this.y == this.csY) {
            installation.grid[this.y - 1][this.x - 1] = "S" + this.id + " ";
        } else {
            String bg = ".. ";
            for (int i = 0; i < objects.size(); i++) {
                Obj o = objects.get(i);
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
                String nextCell = installation.grid[nextY - 1][nextX - 1];
                
                // Esperar se a célula da frente tiver um robot ou a carregar (evita colisão)
                if (!nextCell.startsWith("R") && !nextCell.startsWith("C")) {
                    this.x = this.pathX.remove(0);
                    this.y = this.pathY.remove(0);
                    this.pathStep++;
                    if (this.pathStep > this.pathTotal) {
                        this.pathStep = this.pathTotal;
                    }
                    int parentesis = this.state.indexOf('(');
                    if (parentesis != -1) {
                        this.state = this.state.substring(0, parentesis) + "(" + this.pathStep + "/" + this.pathTotal + ")";
                    }
                    moved = true;
                }
            }
            if (this.pathX.isEmpty()) {
                if (this.state.contains("OBJECT")) {
                    for (int i = 0; i < objects.size(); i++) {
                        Obj o = objects.get(i);
                        if (o.id == this.task.objId) {
                            o.x = -1;
                            o.y = -1;
                            break;
                        }
                    }
                    if (calculatePath(this.x, this.y, this.task.destX, this.task.destY, installation)) {
                        this.pathTotal = this.pathX.size() - 1;
                        this.pathX.remove(0);
                        this.pathY.remove(0);
                        this.pathStep = 1;
                        this.state = "BUSY GOING TO DESTINATION (" + this.pathStep + "/" + this.pathTotal + ")";
                    }
            } else if (this.state.contains("DESTINATION")) {
                    for (int i = 0; i < objects.size(); i++) {
                        Obj o = objects.get(i);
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
                        this.pathTotal = this.pathX.size() - 1;
                        if (this.pathTotal == 0) {
                            if (this.charge < 100.0) {
                                this.state = "CHARGING";
                            } else {
                                this.state = "IDLE";
                            }
                        } else {
                            this.pathX.remove(0);
                            this.pathY.remove(0);
                            this.pathStep = 1;
                            this.state = "BUSY GOING TO CHARGING STATION (" + this.pathStep + "/" + this.pathTotal + ")";
                        }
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