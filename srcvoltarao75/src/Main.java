import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        Simulation simulation = SimulationLoader.load(in);
        if (simulation != null) {
            simulation.start(in);
        }
    }
}