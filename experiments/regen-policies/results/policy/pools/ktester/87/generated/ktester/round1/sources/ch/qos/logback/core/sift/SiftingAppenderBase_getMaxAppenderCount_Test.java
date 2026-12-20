package ch.qos.logback.core.sift;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.SiftModel;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.spi.ContextAwareBase;

@ExtendWith(MockitoExtension.class)
class SiftingAppenderBase_getMaxAppenderCount_Test {

    private TestSiftingAppenderBase appender;

    /**
     * Simple {@link Discriminator} implementation used only for the tests.
     * It always returns the constant value {@code "dummy"} and can be started
     * and stopped without any side‑effects.
     */
    private static class DummyDiscriminator extends ContextAwareBase implements Discriminator<String> {

        private boolean started = false;

        @Override
        public String getDiscriminatingValue(String event) {
            return "dummy";
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        /**
         * The key used in the configuration. For the test it can be any constant.
         */
        @Override
        public String getKey() {
            return "dummyKey";
        }
    }

    /**
     * Concrete implementation of the abstract {@link SiftingAppenderBase}
     * used only for testing.  It installs a {@link DummyDiscriminator} so that
     * {@code start()} can be called safely.
     */
    private static class TestSiftingAppenderBase extends SiftingAppenderBase<String> {

        TestSiftingAppenderBase() {
            // Ensure the discriminator is non‑null; otherwise start() would NPE.
            setDiscriminator(new DummyDiscriminator());
        }

        @Override
        protected void append(String event) {
            // No‑op: we are not testing the append logic here.
        }

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            // simple deterministic behaviour
            return false;
        }

        @Override
        protected long getTimestamp(String event) {
            // any non‑null timestamp works
            return System.currentTimeMillis();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid cross‑test interference.
        appender = new TestSiftingAppenderBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference – helps the GC and makes the test intent explicit.
        appender = null;
    }

    private static Stream<Arguments> lifecycleProvider() {
        return Stream.of(Arguments.of(3, "startThenStop"));
    }

    private static Stream<Arguments> boundaryValuesProvider() {
        return Stream.of(Arguments.of(0), Arguments.of(Integer.MAX_VALUE), Arguments.of(Integer.MIN_VALUE));
    }

    @Test
    void defaultMaxAppenderCount_isAppenderTrackerDefault() {
        // The default value should match the constant defined in AppenderTracker.
        int expected = AppenderTracker.DEFAULT_MAX_COMPONENTS;
        assertEquals(expected, appender.getMaxAppenderCount(), "Default maxAppenderCount should be AppenderTracker.DEFAULT_MAX_COMPONENTS");
    }

    @Test
    void setMaxAppenderCount_updatesValueReturnedByGetter() {
        int newMax = 7;
        appender.setMaxAppenderCount(newMax);
        assertEquals(newMax, appender.getMaxAppenderCount(), "After calling setMaxAppenderCount the getter should return the new value");
    }

    // ---------- Lifecycle independence ----------
    @ParameterizedTest(name = "[{index}] action={1}, set={0}")
    @MethodSource("lifecycleProvider")
    void lifecycleIndependence_doesNotChangeMaxAppenderCount(int setValue, String action) {
        appender.setMaxAppenderCount(setValue);
        // invoke the requested lifecycle action(s)
        switch(action) {
            case "startThenStop":
                appender.start();
                appender.stop();
                break;
            case "start":
                appender.start();
                break;
            case "stop":
                appender.stop();
                break;
            default:
                fail("Unsupported action: " + action);
        }
        assertEquals(setValue, appender.getMaxAppenderCount(), "Lifecycle action '" + action + "' must not modify maxAppenderCount");
    }

    // ---------- Boundary values ----------
    @ParameterizedTest(name = "[{index}] set={0}")
    @MethodSource("boundaryValuesProvider")
    void boundaryValues_areReturnedExactly(int setValue) {
        appender.setMaxAppenderCount(setValue);
        assertEquals(setValue, appender.getMaxAppenderCount(), "Getter should return the exact value that was set, even for boundary ints");
    }

    // ---------- Multiple updates ----------
    @Test
    void multipleUpdates_lastValueWins() {
        appender.setMaxAppenderCount(10);
        appender.setMaxAppenderCount(20);
        appender.setMaxAppenderCount(5);
        assertEquals(5, appender.getMaxAppenderCount(), "Getter must reflect the most recent set value (5)");
    }

    @Test
    void updateAfterStart_lastValueWins() {
        appender.setMaxAppenderCount(7);
        // start must not lock the field
        appender.start();
        appender.setMaxAppenderCount(12);
        assertEquals(12, appender.getMaxAppenderCount(), "Value set after start() must be observable");
    }

    @Test
    void updateAfterStop_lastValueWins() {
        appender.setMaxAppenderCount(3);
        // stop must not lock the field
        appender.stop();
        appender.setMaxAppenderCount(9);
        assertEquals(9, appender.getMaxAppenderCount(), "Value set after stop() must be observable");
    }

    // ---------- Configuration independence ----------
    @Test
    void setDiscriminator_doesNotAffectMaxAppenderCount(@Mock Discriminator<String> dummyDiscriminator) {
        appender.setMaxAppenderCount(4);
        appender.setDiscriminator(dummyDiscriminator);
        assertEquals(4, appender.getMaxAppenderCount(), "Setting a discriminator must not change maxAppenderCount");
    }

    @Test
    void setAppenderFactory_doesNotAffectMaxAppenderCount(@Mock AppenderFactory<String> dummyFactory) {
        appender.setMaxAppenderCount(6);
        appender.setAppenderFactory(dummyFactory);
        assertEquals(6, appender.getMaxAppenderCount(), "Setting an appender factory must not change maxAppenderCount");
    }

    @Test
    void setTimeout_doesNotAffectMaxAppenderCount(@Mock Duration dummyDuration) {
        appender.setMaxAppenderCount(8);
        appender.setTimeout(dummyDuration);
        assertEquals(8, appender.getMaxAppenderCount(), "Changing timeout must not affect maxAppenderCount");
    }

    @Test
    void setSiftModel_doesNotAffectMaxAppenderCount(@Mock SiftModel dummyModel) {
        appender.setMaxAppenderCount(2);
        appender.setSiftModel(dummyModel);
        assertEquals(2, appender.getMaxAppenderCount(), "Assigning a sift model must not interfere with maxAppenderCount");
    }
}
