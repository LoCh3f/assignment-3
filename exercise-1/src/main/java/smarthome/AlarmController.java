package smarthome;

import java.time.Duration;
import org.apache.pekko.actor.typed.ActorRef;
import org.apache.pekko.actor.typed.Behavior;
import org.apache.pekko.actor.typed.javadsl.Behaviors;
import org.apache.pekko.actor.typed.javadsl.TimerScheduler;

final class AlarmController {
    sealed interface Command permits PinEntered, SensorEvent, Timeout, Stop {}

    record PinEntered(String value) implements Command {}

    enum SensorEvent implements Command { MOTION, DOOR_WINDOW }

    enum Stop implements Command { INSTANCE }

    private enum Timeout implements Command { EXIT, ENTRY }

    private enum SirenCommand { ON, OFF }

    private enum State {
        DISARMED("Disarmed"),
        EXIT_DELAY("Exit Delay"),
        ARMED("Armed"),
        ENTRY_DELAY("Entry Delay"),
        ALARM("Alarm");

        private final String label;

        State(String label) {
            this.label = label;
        }
    }

    private final String pin;
    private final Duration exitDelay;
    private final Duration entryDelay;
    private final TimerScheduler<Command> timers;
    private final ActorRef<SirenCommand> siren;
    private State state = State.DISARMED;

    static Behavior<Command> create(String pin, Duration exitDelay, Duration entryDelay) {
        return Behaviors.setup(context -> Behaviors.withTimers(timers -> {
            ActorRef<SirenCommand> siren = context.spawn(Behaviors.receiveMessage(command -> {
                System.out.println("Siren " + command);
                return Behaviors.same();
            }), "siren");

            AlarmController controller = new AlarmController(pin, exitDelay, entryDelay, timers, siren);
            System.out.println("State: " + State.DISARMED.label);
            return Behaviors.receiveMessage(controller::onCommand);
        }));
    }

    private AlarmController(String pin, Duration exitDelay, Duration entryDelay,
                            TimerScheduler<Command> timers, ActorRef<SirenCommand> siren) {
        this.pin = pin;
        this.exitDelay = exitDelay;
        this.entryDelay = entryDelay;
        this.timers = timers;
        this.siren = siren;
    }

    private Behavior<Command> onCommand(Command command) {
        switch (command) {
            case PinEntered entry -> onPin(entry.value());
            case SensorEvent.MOTION, SensorEvent.DOOR_WINDOW -> onSensor();
            case Timeout.EXIT -> changeState(State.ARMED);
            case Timeout.ENTRY -> {
                changeState(State.ALARM);
                siren.tell(SirenCommand.ON);
            }
            case Stop.INSTANCE -> { return Behaviors.stopped(); }
        }
        return Behaviors.same();
    }

    private void onPin(String enteredPin) {
        if (!pin.equals(enteredPin)) {
            System.out.println("Invalid PIN.");
            return;
        }

        switch (state) {
            case DISARMED -> {
                timers.startSingleTimer(Timeout.EXIT, exitDelay);
                changeState(State.EXIT_DELAY);
            }
            case EXIT_DELAY -> System.out.println("Exit delay is still running.");
            case ARMED -> changeState(State.DISARMED);
            case ENTRY_DELAY -> {
                timers.cancel(Timeout.ENTRY);
                changeState(State.DISARMED);
            }
            case ALARM -> {
                changeState(State.DISARMED);
                siren.tell(SirenCommand.OFF);
            }
        }
    }

    private void onSensor() {
        if (state == State.ARMED) {
            timers.startSingleTimer(Timeout.ENTRY, entryDelay);
            changeState(State.ENTRY_DELAY);
        }
    }

    private void changeState(State next) {
        state = next;
        System.out.println("State: " + state.label);
    }
}
