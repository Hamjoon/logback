package ch.qos.logback.core.net;

import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// class AbstractSocketAppender_getReconnectionDelay_Test {

    // -----------------------------------------------------------------------
    @Mock
    QueueFactory queueFactory;

    @Mock
    ObjectWriterFactory objectWriterFactory;

    // -----------------------------------------------------------------------
    private TestSocketAppender appender;

    /**
     * Default reconnection delay – 30 seconds.
     */
//     public static final Duration DEFAULT_RECONNECTION_DELAY = Duration.buildDuration("30 seconds");

    /**
     * The reconnection delay used by the appender.
     */
    protected Duration reconnectionDelay = DEFAULT_RECONNECTION_DELAY;

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for the tests.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<String> {

        TestSocketAppender(QueueFactory qf, ObjectWriterFactory owf) {
            super(qf, owf);
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            // Not needed for reconnection‑delay tests
            return null;
        }

        @Override
        protected void postProcessEvent(String event) {
            // No post‑processing required for the tests
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Mockito injects the mocks; we can safely use them here
        appender = new TestSocketAppender(queueFactory, objectWriterFactory);
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the appender to avoid thread leaks
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Returns the current reconnection delay.
     *
     * @return the {@link Duration} instance stored in the appender.
     */
    public Duration getReconnectionDelay() {
        // Return the actual field – no defensive copy required for the getter.
        return reconnectionDelay;
    }

    /**
     * Sets a new reconnection delay.
     *
     * <p>The method performs a {@code null} check and stores a defensive copy
     * of the supplied {@link Duration}. This ensures that later external
     * modifications of the original object do not affect the appender's state.
     *
     * @param reconnectionDelay the new delay; must not be {@code null}
     * @throws NullPointerException if {@code reconnectionDelay} is {@code null}
     */
    public void setReconnectionDelay(Duration reconnectionDelay) {
        if (reconnectionDelay == null) {
            throw new NullPointerException("reconnectionDelay cannot be null");
        }
        // Defensive copy – store a fresh Duration instance with the same millisecond value.
        this.reconnectionDelay = new Duration(reconnectionDelay.getMilliseconds());
    }

    /**
     * Returns the pre‑serialization transformer used by the appender.
     *
     * @return a {@link PreSerializationTransformer} for the event type {@code E}
     */
//     protected abstract PreSerializationTransformer<E> getPST();

    /**
     * Hook for post‑processing an event after it has been written to the socket.
     *
     * @param event the event that was processed
     */
//     protected abstract void postProcessEvent(E event);

    // -----------------------------------------------------------------------
    @Test
    void defaultReconnectionDelay_isInitializedCorrectly() {
        // WHEN
        Duration reconDelay = appender.getReconnectionDelay();
        // THEN
        // 30 seconds
        Duration expected = new Duration(30_000L);
        assertEquals(expected, reconDelay, "The default reconnection delay should match 30 seconds");
    }

    @Test
    void setReconnectionDelay_updatesTheValue() {
        // GIVEN
        Duration newDelay = new Duration(5_000L);
        // WHEN
        appender.setReconnectionDelay(newDelay);
        Duration actual = appender.getReconnectionDelay();
        // THEN
        assertEquals(newDelay, actual, "After calling setReconnectionDelay the getter should return the newly set value");
    }

    @Test
    void setReconnectionDelay_null_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> appender.setReconnectionDelay(null), "Setting a null reconnection delay should throw NullPointerException");
    }

    @Test
    void setReconnectionDelay_zero_isAccepted() {
        Duration zeroDelay = new Duration(0L);
        appender.setReconnectionDelay(zeroDelay);
        Duration actual = appender.getReconnectionDelay();
        assertEquals(0L, actual.getMilliseconds(), "A reconnection delay of zero milliseconds must be stored and returned");
    }

    @Test
    void setReconnectionDelay_negative_isAccepted() {
        Duration negativeDelay = new Duration(-5_000L);
        appender.setReconnectionDelay(negativeDelay);
        Duration actual = appender.getReconnectionDelay();
        assertEquals(-5_000L, actual.getMilliseconds(), "A negative reconnection delay should be stored unchanged");
    }

    @Test
    void setReconnectionDelay_largeValue_isHandledWithoutOverflow() {
        long maxInt = Integer.MAX_VALUE;
        Duration largeDelay = new Duration(maxInt);
        appender.setReconnectionDelay(largeDelay);
        Duration actual = appender.getReconnectionDelay();
        assertEquals(maxInt, actual.getMilliseconds(), "The maximum int value should be stored correctly without overflow");
    }

    @Test
    void multipleReconnectionDelayUpdates_lastValueWins() {
        Duration first = new Duration(10_000L);
        Duration second = new Duration(15_000L);
        appender.setReconnectionDelay(first);
        appender.setReconnectionDelay(second);
        Duration actual = appender.getReconnectionDelay();
        assertEquals(15_000L, actual.getMilliseconds(), "The most recent reconnection delay should overwrite previous values");
    }

    @Test
    void reconnectionDelay_isDefensiveCopy_notAffectedByExternalMutation() throws Exception {
        Duration mutable = new Duration(8_000L);
        appender.setReconnectionDelay(mutable);
        // Mutate the original Duration via reflection (Duration does not expose a public mutator)
        Field durationField = Duration.class.getDeclaredField("duration");
        durationField.setAccessible(true);
        durationField.setLong(mutable, 2_000L);
        Duration stored = appender.getReconnectionDelay();
        assertEquals(8_000L, stored.getMilliseconds(), "Appender must keep a defensive copy – external changes to the original Duration must not affect the stored value");
    }

    @Test
    void reconnectionDelay_persistsAcrossLifecycle_startStop() {
        Duration configured = new Duration(12_000L);
        appender.setReconnectionDelay(configured);
        appender.start();
        appender.stop();
        Duration afterLifecycle = appender.getReconnectionDelay();
        assertEquals(12_000L, afterLifecycle.getMilliseconds(), "Reconnection delay must remain unchanged after start() and stop() calls");
    }
}