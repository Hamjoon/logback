package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.ContextBase;

class AbstractSocketAppender_getQueueSize_Test {

    private TestSocketAppender appender;

    /**
     * Simple concrete implementation of the abstract class for testing purposes.
     * It provides a no‑op {@link PreSerializationTransformer} and a dummy
     * {@code postProcessEvent} implementation.  The constructor also installs a
     * default {@link ContextBase} so that {@link AbstractSocketAppender#start()}
     * can safely obtain an {@link java.util.concurrent.ExecutorService}.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        TestSocketAppender() {
            super();
            // Provide a minimal context required by AbstractSocketAppender.start()
            setContext(new ContextBase());
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // No transformation needed for these tests
            return null;
        }

        @Override
        protected void postProcessEvent(Object event) {
            // No post‑processing needed for these tests
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        appender = new TestSocketAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the instance.
        if (appender != null) {
            appender.stop();
        }
        appender = null;
    }

    @Test
    void defaultQueueSizeShouldBe128() {
        // The default defined in AbstractSocketAppender is 128.
        assertEquals(128, appender.getQueueSize(), "Default queue size should match AbstractSocketAppender.DEFAULT_QUEUE_SIZE");
    }

    @Test
    void setQueueSizeShouldBeReflectedByGetter() {
        int newSize = 256;
        appender.setQueueSize(newSize);
        assertEquals(newSize, appender.getQueueSize(), "Queue size getter should return the value set via setQueueSize()");
    }

    @ParameterizedTest(name = "[{index}] setQueueSize({0}) → getQueueSize() = {0}")
    @CsvSource({ // typical positive value
    // edge case: zero (synchronous delivery)
    "256", // negative value – no validation in the abstract class
    "0", // Integer.MAX_VALUE
    "-10", // Integer.MIN_VALUE
    "2147483647", "-2147483648" })
    void setQueueSizeVariousValuesShouldBeReturnedByGetter(int value) {
        appender.setQueueSize(value);
        assertEquals(value, appender.getQueueSize(), "Getter must return the exact value supplied to setQueueSize()");
    }

    @Test
    void sequentialUpdatesShouldReturnLastSetValue() {
        appender.setQueueSize(10);
        assertEquals(10, appender.getQueueSize(), "After first update");
        appender.setQueueSize(20);
        assertEquals(20, appender.getQueueSize(), "After second update");
        appender.setQueueSize(30);
        assertEquals(30, appender.getQueueSize(), "After third (final) update");
    }

    @Test
    void setQueueSizeBeforeStartShouldPersistAfterStart() {
        appender.setQueueSize(55);
        // Provide minimal configuration so that start() does not fail.
        appender.setRemoteHost("localhost");
        appender.setPort(AbstractSocketAppender.DEFAULT_PORT);
        appender.start();
        assertEquals(55, appender.getQueueSize(), "Queue size set before start() must be retained after start()");
        // clean up
        appender.stop();
    }

    @Test
    void setQueueSizeAfterStartShouldBeReflectedImmediately() {
        // Minimal configuration before start.
        appender.setRemoteHost("localhost");
        appender.setPort(AbstractSocketAppender.DEFAULT_PORT);
        appender.start();
        appender.setQueueSize(65);
        assertEquals(65, appender.getQueueSize(), "Queue size set after start() must be reflected by the getter");
        // clean up
        appender.stop();
    }

    @Test
    void noOpSetShouldLeaveValueUnchanged() {
        // The default is 128; setting the same value should not alter it.
        appender.setQueueSize(128);
        assertEquals(128, appender.getQueueSize(), "Setting the queue size to its current value should leave it unchanged");
    }

    @Test
    void queueSizeShouldSurviveRepeatedStartStopCycles() {
        appender.setQueueSize(75);
        appender.setRemoteHost("localhost");
        appender.setPort(AbstractSocketAppender.DEFAULT_PORT);
        // First lifecycle
        appender.start();
        assertEquals(75, appender.getQueueSize(), "Value after first start");
        appender.stop();
        // Second lifecycle
        appender.start();
        assertEquals(75, appender.getQueueSize(), "Value after second start (post‑stop) must remain unchanged");
        appender.stop();
    }
}
