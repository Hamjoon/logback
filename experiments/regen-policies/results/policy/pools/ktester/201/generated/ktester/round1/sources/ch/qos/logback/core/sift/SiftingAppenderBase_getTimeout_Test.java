import ch.qos.logback.core.sift.AppenderTracker;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.sift.SiftingAppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SiftingAppenderBase_getTimeout_Test {

    private TestSiftingAppender appender;

    /**
     * Minimal concrete subclass required to instantiate the abstract base class.
     * It also supplies a dummy {@link Discriminator} so that {@code start()} does
     * not throw a {@link NullPointerException}.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        /**
         * Simple discriminator that always returns the same key.
         */
//         private static class DummyDiscriminator extends Discriminator<String> {

//             @Override
//             public String getDiscriminatingValue(String event) {
//                 // The value is irrelevant for the timeout tests.
//                 return "default";
//             }

//             @Override
//             public String getKey() {
//                 return "dummy";
//             }
        }

        TestSiftingAppender() {
            // Provide a non‑null, started discriminator.
//             setDiscriminator(new DummyDiscriminator());
        }

        @Override
        protected void append(String event) {
            // No‑op – not needed for timeout tests
        }

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            return false;
        }

        @Override
        protected long getTimestamp(String event) {
            return System.currentTimeMillis();
        }
    }

    /**
     * Simple discriminator that always returns the same key.
     */
//     private static class DummyDiscriminator extends Discriminator<String> {

//         @Override
//         public String getDiscriminatingValue(String event) {
//             // The value is irrelevant for the timeout tests.
//             return "default";
//         }

//         @Override
//         public String getKey() {
//             return "dummy";
//         }
    }

    /**
     * Simple discriminator that always returns the same key.
     */
//     private static class DummyDiscriminator extends Discriminator<String> {

        @Override
        public String getDiscriminatingValue(String event) {
            // The value is irrelevant for the timeout tests.
            return "default";
        }

        @Override
        public String getKey() {
            return "dummy";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSiftingAppender();
        // The base class expects start() to be called before any other operation.
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        if (appender != null) {
            appender.stop();
        }
    }

    @Test
    void defaultTimeoutIsAppendersDefault() {
        // The default timeout is defined by AppenderTracker.DEFAULT_TIMEOUT (10 000 ms)
        Duration expected = new Duration(AppenderTracker.DEFAULT_TIMEOUT);
        assertEquals(expected, appender.getTimeout(), "The default timeout should match AppenderTracker.DEFAULT_TIMEOUT");
    }

    @Test
    void setTimeoutChangesReturnedValue() {
        // 12.345 seconds
        Duration custom = new Duration(12345L);
        appender.setTimeout(custom);
        assertEquals(custom, appender.getTimeout(), "After setting a custom timeout, getTimeout() should return the new value");
    }

    @ParameterizedTest(name = "setTimeout({0} ms) → getTimeout() returns same value")
    @ValueSource(longs = { 5000L, 0L, Long.MAX_VALUE })
    void setTimeoutVariousValues(long millis) {
        Duration custom = new Duration(millis);
        appender.setTimeout(custom);
        assertEquals(custom, appender.getTimeout(), "After setting a custom timeout of " + millis + " ms, getTimeout() must return the same value");
    }

    @Test
    void setTimeoutNullThrowsException() {
        // Capture the current (default) timeout before the illegal call
        Duration before = appender.getTimeout();
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> appender.setTimeout(null), "Calling setTimeout(null) must throw NullPointerException");
        // Verify that the internal timeout has not changed
        assertEquals(before, appender.getTimeout(), "Internal timeout must remain unchanged after a failed setTimeout(null) call");
        assertNotNull(thrown);
    }

    @Test
    void timeoutImmutabilityAfterRetrieval() {
        // Set a known timeout
        Duration original = new Duration(3000L);
        appender.setTimeout(original);
        // Retrieve the Duration
        Duration retrieved = appender.getTimeout();
        // Retrieving must not alter the internal state.
        assertEquals(original, appender.getTimeout(), "The internal timeout must remain unchanged after retrieving it");
        // The retrieved instance should be equal to the value that was set.
        assertEquals(original, retrieved, "The retrieved Duration should be equal to the value that was set");
    }
}