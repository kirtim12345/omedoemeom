public class Task {
    int objId;
    int destX;
    int destY;
    boolean assigned;
    int robId; 

    public Task(int objId, int destX, int destY) {
        this.objId = objId;
        this.destX = destX;
        this.destY = destY;
        this.assigned = false;
        this.robId = 0;
    }
}