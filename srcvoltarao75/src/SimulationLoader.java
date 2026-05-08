import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class SimulationLoader {

    public static Simulation load(Scanner in) {
        if (!in.hasNextLine()) return null;
        String dimLine = in.nextLine().trim();
        
        String[] dims = dimLine.split("\\s+");
        if (dims.length != 2) {
            System.out.println("Invalid dimensions format.");
            return null;
        }
        
        int width;
        int height;
        try {
            width = Integer.parseInt(dims[0]);
            height = Integer.parseInt(dims[1]);
        } catch (NumberFormatException e) {
            System.out.println("Invalid dimensions format.");
            return null;
        }

        if (width < 5 || height < 5) {
            System.out.println("Minimum dimensions allowed is 5 by 5.");
            return null;
        }
        if (width > 99 || height > 99) {
            System.out.println("Maximum dimensions allowed is 99 by 99.");
            return null;
        }
        
        int entityCount = 0;
        int numRobots = 0;
        int numObjects = 0;
        
        Installation installation = new Installation(width, height);

        List<Robot> robots = new ArrayList<>();
        List<Task> tasks = new ArrayList<>();
        List<Obj> objects = new ArrayList<>();

        while (in.hasNextLine()) {
            String line = in.nextLine().trim();
            if (line.isEmpty()) continue;
            
            if (line.equals("start")) {
                if (entityCount == 0) {
                    System.out.println("Expected entity name.");
                    return null;
                }
                if (numRobots < 1 || numObjects < 1) {
                    System.out.println("At least 1 robot and 1 object are required.");
                    return null;
                }
                break;
            }
            
            entityCount++;
            String[] parts = line.split("\\s+");
            String type = parts[0];
            
            if (!type.equals("OBS") && !type.equals("ROB") && !type.equals("OBJ")) {
                System.out.println("Unknown entity type \"" + type + "\" at entity " + entityCount + ".");
                return null;
            }
            
            int expectedArgs = type.equals("ROB") ? 5 : 3;
            if (parts.length != expectedArgs) {
                System.out.println("Invalid entity format at entity " + entityCount + ".");
                return null;
            }

            try {
                int x = Integer.parseInt(parts[1]);
                int y = Integer.parseInt(parts[2]);
                
                if (!installation.isPositionValid(x, y)) {
                    System.out.println("Invalid entity coordinates at entity " + entityCount + ".");
                    return null;
                }

                if (type.equals("ROB")) {
                    int csX = Integer.parseInt(parts[3]);
                    int csY = Integer.parseInt(parts[4]);
                    if (!installation.isPositionValid(csX, csY)) {
                        System.out.println("Invalid entity coordinates at entity " + entityCount + ".");
                        return null;
                    }
                    numRobots++;
                    robots.add(new Robot(numRobots, x, y, csX, csY));
                    installation.addRobot(numRobots, x, y, csX, csY);
                } else if (type.equals("OBS")) {
                    installation.addObstacle(x, y);
                } else if (type.equals("OBJ")) {
                    numObjects++;
                    objects.add(new Obj(numObjects, x, y));
                    installation.addObject(numObjects, x, y);
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid entity format at entity " + entityCount + ".");
                return null;
            }
        }
        
        return new Simulation(installation, robots, objects, tasks);
    }
}