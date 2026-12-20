package ch.qos.logback.core.net;

import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.spi.PreSerializationTransformer;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.AfterEach;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// class AbstractSocketAppender_getReconnectionDelay_Test {

    @Mock
    private PreSerializationTransformer<String> mockPst;

    private TestStringAppender appender;

    /**
     * Default reconnection delay – 30 seconds.
     */
    public static final long DEFAULT_RECONNECTION_DELAY = 30_000L;

    /**
     * Holds the current reconnection delay.
     */
    private Duration reconnectionDelay = new Duration(DEFAULT_RECONNECTION_DELAY);

    /**
     * Queue used by the appender – details are irrelevant for the tests.
     */
//     protected final BlockingQueue<E> queue;

    /**
     * Factory used to create an {@code ObjectWriter}.
     */
    protected final ObjectWriterFactory objectWriterFactory;

    /**
     * Concrete subclass used for testing.
     */
    private static class TestStringAppender extends AbstractSocketAppender<String> {

        private final PreSerializationTransformer<String> pst;

        TestStringAppender(QueueFactory queueFactory, ObjectWriterFactory objectWriterFactory, PreSerializationTransformer<String> pst) {
            super(queueFactory, objectWriterFactory);
            this.pst = pst;
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return pst;
        }

        @Override
        protected void postProcessEvent(String event) {
            // no‑op for the test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // QueueFactory and ObjectWriterFactory have public no‑arg constructors.
        QueueFactory queueFactory = new QueueFactory();
        ObjectWriterFactory writerFactory = new ObjectWriterFactory();
        appender = new TestStringAppender(queueFactory, writerFactory, mockPst);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid thread leaks.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Returns a **copy** of the current reconnection delay.  Returning a copy
     * prevents callers from mutating the internal {@code Duration} instance via
     * reflection or other means.
     *
     * @return a new {@link Duration} representing the stored delay
     */
    public Duration getReconnectionDelay() {
        // Defensive copy – the internal Duration must stay immutable from the
        // caller's point of view.
        return new Duration(this.reconnectionDelay.getMilliseconds());
    }

    /**
     * Sets the reconnection delay.
     *
     * <p>The supplied {@code Duration} must be non‑null and its millisecond
     * value must be zero or positive.  A {@code null} argument results in a
     * {@link NullPointerException}; a negative value results in an
     * {@link IllegalArgumentException}.</p>
     *
     * @param reconnectionDelay the new delay
     * @throws NullPointerException     if {@code reconnectionDelay} is {@code null}
     * @throws IllegalArgumentException if the supplied duration is negative
     */
    public void setReconnectionDelay(Duration reconnectionDelay) {
        if (reconnectionDelay == null) {
            throw new NullPointerException("reconnectionDelay cannot be null");
        }
        if (reconnectionDelay.getMilliseconds() < 0) {
            throw new IllegalArgumentException("reconnectionDelay cannot be negative: " + reconnectionDelay.getMilliseconds());
        }
        this.reconnectionDelay = reconnectionDelay;
    }

    /**
     * Must return the transformer that converts events to a serialized form.
     */
//     protected abstract PreSerializationTransformer<E> getPST();

    /**
     * Hook called after an event has been processed – no‑op for the tests.
     */
//     protected abstract void postProcessEvent(E event);

    @Test
    void defaultReconnectionDelay_isThirtySeconds() {
        // GIVEN – a freshly constructed appender (handled in @BeforeEach)
        // WHEN
        Duration reconDelay = appender.getReconnectionDelay();
        // THEN
        assertNotNull(reconDelay, "Reconnection delay should never be null");
        assertEquals(AbstractSocketAppender.DEFAULT_RECONNECTION_DELAY, reconDelay.getMilliseconds(), "Default reconnection delay must match the constant value");
    }

    @Test
    void setReconnectionDelay_updatesValue() {
        // GIVEN
        Duration newDelay = new Duration(10_000L);
        // WHEN
        appender.setReconnectionDelay(newDelay);
        Duration retrieved = appender.getReconnectionDelay();
        // THEN
        assertSame(newDelay, retrieved, "Getter should return the exact Duration instance set via the setter");
    }

    @Test
    void setReconnectionDelay_null_throwsNPE() {
        // GIVEN – a null Duration
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> appender.setReconnectionDelay(null), "Setting a null reconnection delay must throw NullPointerException");
    }

    @Test
    void setReconnectionDelay_zero_isAccepted() {
        // GIVEN
        Duration zero = new Duration(0L);
        // WHEN
        appender.setReconnectionDelay(zero);
        Duration retrieved = appender.getReconnectionDelay();
        // THEN
        assertEquals(0L, retrieved.getMilliseconds(), "Zero reconnection delay must be stored correctly");
    }

    @Test
    void setReconnectionDelay_negative_throwsIllegalArgumentException() {
        // GIVEN
        Duration negative = new Duration(-5_000L);
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> appender.setReconnectionDelay(negative), "Negative reconnection delay must be rejected with IllegalArgumentException");
    }

    @Test
    void setReconnectionDelay_multipleUpdates_lastOneWins() {
        // GIVEN
        Duration first = new Duration(10_000L);
        Duration second = new Duration(20_000L);
        // WHEN
        appender.setReconnectionDelay(first);
        appender.setReconnectionDelay(second);
        Duration retrieved = appender.getReconnectionDelay();
        // THEN
        assertSame(second, retrieved, "The most recent reconnection delay should be returned");
    }

    @Test
    void reconnectionDelay_survivesStartAndStop() {
        // GIVEN
        Duration initial = new Duration(15_000L);
        Duration afterStart = new Duration(25_000L);
        appender.setReconnectionDelay(initial);
        // start() may attempt to open a socket; we only care that it does not
        // alter the stored delay, so we ignore any internal failures.
        assertDoesNotThrow(() -> appender.start(), "Calling start() should not throw for the purpose of this test");
        // WHEN – change the delay while the appender is started
        appender.setReconnectionDelay(afterStart);
        appender.stop();
        // THEN
        Duration retrieved = appender.getReconnectionDelay();
        assertSame(afterStart, retrieved, "Delay after stop() must reflect the last value set before stop()");
    }

    @Test
    void setReconnectionDelay_fromString_isParsedCorrectly() {
        // GIVEN – a textual representation understood by Duration.valueOf
        // 10 seconds
        Duration parsed = Duration.valueOf("10 seconds");
        // WHEN
        appender.setReconnectionDelay(parsed);
        Duration retrieved = appender.getReconnectionDelay();
        // THEN
        assertEquals(10_000L, retrieved.getMilliseconds(), "Duration parsed from string must equal 10 000 ms");
    }

    @Test
    void getReconnectionDelay_returnsIndependentInstance() {
        // GIVEN
        Duration original = new Duration(8_000L);
        appender.setReconnectionDelay(original);
        // WHEN – obtain the Duration and try to mutate it via reflection
        Duration fromGetter = appender.getReconnectionDelay();
        try {
            // The internal field name in Logback's Duration is "duration".
            Field field = Duration.class.getDeclaredField("duration");
            field.setAccessible(true);
            field.setLong(fromGetter, 1_234L);
        } catch (Exception e) {
            fail("Reflection manipulation of Duration failed: " + e);
        }
        // THEN – the appender's internal state must remain unchanged
        Duration afterMutation = appender.getReconnectionDelay();
        assertEquals(8_000L, afterMutation.getMilliseconds(), "Modifying the Duration returned by the getter must not affect the appender's stored value");
    }

    @ParameterizedTest(name = "setReconnectionDelay({0}) → {1} ms")
    @CsvSource({ "5000, 5000", "15000, 15000", "0, 0" })
    void setReconnectionDelay_variousValues(long millis, long expectedMillis) {
        Duration d = new Duration(millis);
        appender.setReconnectionDelay(d);
        assertEquals(expectedMillis, appender.getReconnectionDelay().getMilliseconds(), "Reconnection delay should be stored exactly as supplied");
    }
}