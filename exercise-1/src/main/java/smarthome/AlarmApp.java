package smarthome;

import com.typesafe.config.Config;
import com.typesafe.config.ConfigFactory;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.Duration;
import org.apache.pekko.actor.typed.ActorSystem;
import org.slf4j.LoggerFactory;

public final class AlarmApp {
    private static final String COMMANDS = "Enter a numeric PIN, motion, door (door/window), or quit.";

    private AlarmApp() {}

    public static void main(String[] args) throws IOException {
        Config config = ConfigFactory.load().getConfig("alarm");
        String pin = config.getString("pin");
        Duration exitDelay = config.getDuration("exit-delay");
        Duration entryDelay = config.getDuration("entry-delay");
        if (!pin.matches("[0-9]+") || !exitDelay.isPositive() || !entryDelay.isPositive()) {
            throw new IllegalArgumentException("Configure a numeric PIN and positive alarm delays.");
        }

        // Initialize logging before Pekko starts its dispatcher threads.
        LoggerFactory.getILoggerFactory();
        System.out.println(COMMANDS);
        ActorSystem<AlarmController.Command> alarm =
                ActorSystem.create(AlarmController.create(pin, exitDelay, entryDelay), "smart-home-alarm");

        try (BufferedReader input = new BufferedReader(new InputStreamReader(System.in))) {
            String line;
            while ((line = input.readLine()) != null) {
                String command = line.strip();
                switch (command) {
                    case "quit" -> { return; }
                    case "motion" -> alarm.tell(AlarmController.SensorEvent.MOTION);
                    case "door" -> alarm.tell(AlarmController.SensorEvent.DOOR_WINDOW);
                    case "" -> { }
                    default -> {
                        if (command.matches("[0-9]+")) {
                            alarm.tell(new AlarmController.PinEntered(command));
                        } else {
                            System.out.println(COMMANDS);
                        }
                    }
                }
            }
        } finally {
            alarm.tell(AlarmController.Stop.INSTANCE);
            alarm.getWhenTerminated().toCompletableFuture().join();
        }
    }
}
