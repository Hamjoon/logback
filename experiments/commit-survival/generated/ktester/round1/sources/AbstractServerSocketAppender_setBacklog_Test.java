package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import javax.net.ServerSocketFactory;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import java.io.Serializable;

class AbstractServerSocketAppender_setBacklog_Test {

    private TestableServerSocketAppender appender;

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * used only for exercising the {@code setBacklog} method.
     */
    private static class TestableServerSocketAppender extends AbstractServerSocketAppender<Serializable> {

        TestableServerSocketAppender() {
            // No special initialisation required.
        }

        @Override
        protected PreSerializationTransformer<Serializable> getPST() {
            // Identity transformer – not used in these tests.
            return event -> event;
        }

        @Override
        protected void postProcessEvent(Serializable event) {
            // No‑op – not relevant for the setBacklog tests.
        }

        @Override
        protected ServerSocketFactory getServerSocketFactory() {
            // Return the default factory; the tests never open a socket.
            return ServerSocketFactory.getDefault();
        }

        /**
         * Overriding {@code start()} to avoid network operations.
         * The real implementation would try to bind a {@link java.net.ServerSocket},
         * which is unnecessary for the backlog‑only tests.
         */
        @Override
        public void start() {
            // Mark the appender as started without performing any I/O.
            super.start();
        }
    }

    /**
     * Container for a single test scenario.
     */
    private static class SetBacklogScenario {

        // values passed to setBacklog (in order)
        final int[] inputs;

        // value expected from getBacklog()
        final int expected;

        // whether start()/stop() should be called
        final boolean invokeLifecycle;

        // human‑readable description for the test name
        final String description;

        SetBacklogScenario(int[] inputs, int expected, boolean invokeLifecycle, String description) {
            this.inputs = inputs;
            this.expected = expected;
            this.invokeLifecycle = invokeLifecycle;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestableServerSocketAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side effects.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Supplies all scenarios extracted from the provided JSON document.
     */
    private static Stream<SetBacklogScenario> provideSetBacklogScenarios() {
        return Stream.of(// ----- group: setBacklog tests -----
        new SetBacklogScenario(new int[] { 50 }, 50, false, "Set backlog to the default constant value (50)"), new SetBacklogScenario(new int[] { 0 }, 0, false, "Set backlog to zero"), new SetBacklogScenario(new int[] { -1 }, -1, false, "Set backlog to a negative number (-1)"), new SetBacklogScenario(new int[] { Integer.MAX_VALUE }, Integer.MAX_VALUE, false, "Set backlog to Integer.MAX_VALUE"), new SetBacklogScenario(new int[] { 10, 20 }, 20, false, "Call setBacklog twice; the last value (20) should win"), // ----- group: setBacklog edge cases -----
        new SetBacklogScenario(new int[] { 1 }, 1, false, "Set backlog to the smallest positive integer (1)"), new SetBacklogScenario(new int[] { Integer.MIN_VALUE }, Integer.MIN_VALUE, false, "Set backlog to Integer.MIN_VALUE"), new SetBacklogScenario(new int[] { 100 }, 100, false, "Set backlog to a typical non‑default positive value (100)"), new SetBacklogScenario(new int[] { 49 }, 49, false, "Set backlog to one less than DEFAULT_BACKLOG (49)"), new SetBacklogScenario(new int[] { 51 }, 51, false, "Set backlog to one more than DEFAULT_BACKLOG (51)"), new SetBacklogScenario(new int[] { 30 }, 30, true, "Set backlog before start()/stop(); value should stay 30"));
    }

    @Test
    void defaultBacklogIsUsedWhenNotSet() {
        // The default backlog is defined as a constant in the abstract class.
        assertEquals(AbstractServerSocketAppender.DEFAULT_BACKLOG, appender.getBacklog(), "Appender should report the default backlog when none has been set");
    }

    @Test
    void setBacklogUpdatesInternalState() {
        int newBacklog = 200;
        appender.setBacklog(newBacklog);
        assertEquals(newBacklog, appender.getBacklog(), "Appender should return the backlog value that was set via setBacklog");
    }

    @Test
    void setBacklogAcceptsZeroAndNegativeValues() {
        // Although the real implementation does not validate the value,
        // we verify that the method simply stores whatever is given.
        int[] values = { 0, -1, -100 };
        for (int v : values) {
            appender.setBacklog(v);
            assertEquals(v, appender.getBacklog(), "Appender should store the exact backlog value even if it is zero or negative");
        }
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideSetBacklogScenarios")
    void setBacklog_parameterised(SetBacklogScenario scenario) {
        // Apply each setBacklog call in the order defined by the scenario.
        for (int value : scenario.inputs) {
            appender.setBacklog(value);
        }
        // If the scenario demands a lifecycle transition, perform it.
        if (scenario.invokeLifecycle) {
            // Minimal configuration to allow start() without throwing.
            // Port 0 lets the OS pick an arbitrary free port; address is optional.
            appender.setPort(0);
            appender.start();
            appender.stop();
        }
        // Verify that the final stored backlog matches the expectation.
        assertEquals(scenario.expected, appender.getBacklog(), "Backlog after operations should be " + scenario.expected);
    }
}
