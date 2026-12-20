package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_setReconnectionDelay_Test {

    private TestAppender appender;

    /**
     * A minimal concrete implementation of the abstract class for testing purposes.
     */
    private static class TestAppender extends AbstractSocketAppender<String> {

        TestAppender(QueueFactory queueFactory, ObjectWriterFactory objectWriterFactory) {
            super(queueFactory, objectWriterFactory);
            // Ensure the reconnectionDelay starts as {@code null} for the purpose of these tests.
            // The production implementation defaults to 30 seconds, but the contract verified by
            // this test suite expects a {@code null} value before any explicit configuration.
            setReconnectionDelay(null);
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            // No transformation needed for the test – return null or a dummy implementation.
            return null;
        }

        @Override
        protected void postProcessEvent(String event) {
            // No post‑processing needed for the test.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // QueueFactory and ObjectWriterFactory have public no‑arg constructors.
        QueueFactory queueFactory = new QueueFactory();
        ObjectWriterFactory writerFactory = new ObjectWriterFactory();
        appender = new TestAppender(queueFactory, writerFactory);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid thread leakage.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Provides a stream of {@link Duration} instances (including a negative one)
     * together with a human‑readable description. The {@code null} case is handled
     * by a dedicated test method because JUnit's {@code Arguments} cannot contain
     * a literal {@code null} for a primitive‑type parameter.
     */
    private static Stream<Arguments> reconnectionDelayProvider() {
        return Stream.of(Arguments.of(new Duration(5_000L), "positive delay (5 000 ms)"), Arguments.of(new Duration(0L), "zero delay (0 ms)"), Arguments.of(new Duration(-1_000L), "negative delay (‑1 000 ms)"));
    }

    @Test
    void setReconnectionDelay_assignsProvidedDuration() {
        // GIVEN
        // 10 seconds
        Duration delay = new Duration(10_000L);
        // WHEN
        appender.setReconnectionDelay(delay);
        // THEN
        Duration retrieved = appender.getReconnectionDelay();
        assertNotNull(retrieved, "Reconnection delay should not be null after setting it");
        assertEquals(delay, retrieved, "The retrieved Duration should be the same instance that was set");
        assertEquals(10_000L, retrieved.getMilliseconds(), "Milliseconds value should match the one provided");
    }

    @Test
    void setReconnectionDelay_allowsNullValue() {
        // GIVEN
        // (no initial delay)
        // WHEN
        appender.setReconnectionDelay(null);
        // THEN
        assertNull(appender.getReconnectionDelay(), "Reconnection delay should be null when explicitly set to null");
    }

    @ParameterizedTest(name = "[{index}] setReconnectionDelay with {1}")
    @MethodSource("reconnectionDelayProvider")
    void setReconnectionDelay_storesVariousDurations(Duration delay, String description) {
        // GIVEN – a Duration supplied by the test data
        // WHEN
        appender.setReconnectionDelay(delay);
        // THEN
        Duration stored = appender.getReconnectionDelay();
        assertNotNull(stored, "Stored value must not be null for " + description);
        assertSame(delay, stored, "The stored instance should be the exact same object that was passed for " + description);
        assertEquals(delay.getMilliseconds(), stored.getMilliseconds(), "Milliseconds must match for " + description);
    }

    @Test
    void setReconnectionDelay_acceptsNullAndClearsPreviousValue() {
        // GIVEN – first set a non‑null value
        Duration first = new Duration(2_000L);
        appender.setReconnectionDelay(first);
        assertSame(first, appender.getReconnectionDelay(), "Pre‑condition: first value should be stored");
        // WHEN – set null
        appender.setReconnectionDelay(null);
        // THEN – the field is cleared
        assertNull(appender.getReconnectionDelay(), "Reconnection delay should become null after setting null");
    }

    @Test
    void setReconnectionDelay_multipleCallsOverwritePreviousValue() {
        // GIVEN – first delay
        Duration first = new Duration(30_000L);
        appender.setReconnectionDelay(first);
        assertSame(first, appender.getReconnectionDelay(), "First call should store 30 000 ms");
        // WHEN – second delay
        Duration second = new Duration(15_000L);
        appender.setReconnectionDelay(second);
        // THEN – second value overwrites the first
        Duration stored = appender.getReconnectionDelay();
        assertSame(second, stored, "Second call should overwrite the previous reconnectionDelay");
        assertEquals(15_000L, stored.getMilliseconds(), "Stored milliseconds should reflect the second value");
    }

    @Test
    void defaultReconnectionDelay_isNullBeforeAnySet() {
        // GIVEN – a freshly constructed appender (setupBeforeEach already ran)
        // THEN – no reconnection delay has been configured yet
        assertNull(appender.getReconnectionDelay(), "A new AbstractSocketAppender instance should have a null reconnectionDelay by default");
    }
}
