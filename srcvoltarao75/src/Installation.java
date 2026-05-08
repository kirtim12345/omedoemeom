public class Installation {
    int width;
    int height;
    String[][] grid;
    int[] allX;
    int[] allY;
    int storedCount;

    public Installation(int width, int height) {
        this.width = width;
        this.height = height;
        this.grid = new String[height][width];
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                grid[i][j] = ".. ";
            }
        }
        this.allX = new int[1000];
        this.allY = new int[1000];
        this.storedCount = 0;
    }

    public boolean isPositionValid(int x, int y) {
        if (x < 1 || x > width || y < 1 || y > height) return false;
        for (int i = 0; i < storedCount; i++) {
            if (allX[i] == x && allY[i] == y) return false;
        }
        return true;
    }

    public void occupyPosition(int x, int y) {
        allX[storedCount] = x;
        allY[storedCount] = y;
        storedCount++;
    }

    public void addObstacle(int x, int y) {
        occupyPosition(x, y);
        grid[y - 1][x - 1] = "## ";
    }

    public void addRobot(int id, int x, int y, int csX, int csY) {
        occupyPosition(x, y);
        occupyPosition(csX, csY);
        grid[y - 1][x - 1] = "R" + id + " ";
        grid[csY - 1][csX - 1] = "S" + id + " ";
    }

    public void addObject(int id, int x, int y) {
        occupyPosition(x, y);
        grid[y - 1][x - 1] = "O" + id + " ";
    }

    public void printMap() {
        System.out.print("  ");
        for (int x = 1; x <= width; x++) {
            System.out.printf(" %02d", x);
        }
        System.out.println();
        for (int y = 1; y <= height; y++) {
            System.out.printf("%02d ", y);
            for (int x = 1; x <= width; x++) {
                if (x == width) {
                    System.out.print(grid[y - 1][x - 1].trim());
                } else {
                    System.out.print(grid[y - 1][x - 1]);
                }
            }
            System.out.println();
        }
    }
}