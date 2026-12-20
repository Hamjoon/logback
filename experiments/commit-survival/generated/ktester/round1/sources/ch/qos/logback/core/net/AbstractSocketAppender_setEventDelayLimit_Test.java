package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.Serializable;
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_setEventDelayLimit_Test {

    private TestSocketAppender appender;

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * used only for the unit‑tests.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        TestSocketAppender() {
            // invoke the protected no‑arg constructor which creates default factories
            super();
            // Provide a minimal Context so that AbstractSocketAppender.start()
            // can safely call getContext().getExecutorService().
            setContext(new ContextBase());
            // The original AbstractSocketAppender sets a default delay of 100 ms.
            // For the purpose of the tests we need the field to be {@code null}
            // initially, therefore we explicitly clear it.
            setEventDelayLimit(null);
            // AbstractSocketAppender requires a remote host and a port before it
            // can be started. The values do not need to point to a real server
            // because the tests never attempt to send data – they only verify
            // the behaviour of the setter/getter.
            setRemoteHost("localhost");
            setPort(12345);
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // The PreSerializationTransformer contract expects a Serializable result.
            // For the purpose of this test we simply cast the event to Serializable.
            return event -> (Serializable) event;
        }

        @Override
        protected void postProcessEvent(Object event) {
            // No post‑processing required for the test.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        appender = new TestSocketAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test (good practice for
        // AppenderBase subclasses).
        if (appender != null) {
            appender.stop();
        }
    }

    @Test
    void setEventDelayLimit_assignsValueAndCanBeRetrieved() {
        // GIVEN – the appender has no eventDelayLimit set (default is now null)
        assertNull(appender.getEventDelayLimit(), "Pre‑condition: eventDelayLimit should be null before being set");
        // WHEN – we set a specific Duration (5 seconds)
        Duration limit = new Duration(5_000L);
        appender.setEventDelayLimit(limit);
        // THEN – the getter returns the exact same instance
        assertSame(limit, appender.getEventDelayLimit(), "The eventDelayLimit set should be returned unchanged by the getter");
    }

    /**
     * Verifies that a second call to {@code setEventDelayLimit} overwrites the previous value.
     * This corresponds to the JSON case where 2000 ms is set and then 3000 ms.
     */
    @Test
    void setEventDelayLimit_overwritesPreviousValue() {
        // FIRST set
        Duration first = new Duration(2_000L);
        appender.setEventDelayLimit(first);
        assertSame(first, appender.getEventDelayLimit(), "First value should be stored");
        // SECOND set – should replace the first one
        Duration second = new Duration(3_000L);
        appender.setEventDelayLimit(second);
        assertSame(second, appender.getEventDelayLimit(), "Second value should overwrite the first one");
    }

    /**
     * Ensures that the setter works even after the appender has been started.
     * The JSON test suite includes a case where the delay is set in the started state.
     */
    @Test
    void setEventDelayLimit_canBeChangedAfterStart() {
        // Start the appender – the dummy host/port set in the constructor allow start()
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started");
        // Set a delay while started
        Duration delay = new Duration(1_500L);
        appender.setEventDelayLimit(delay);
        // Verify the getter reflects the new value
        assertSame(delay, appender.getEventDelayLimit(), "Setter should work after the appender has been started");
    }
}
