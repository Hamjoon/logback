package ch.qos.logback.core.sift;

import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import ch.qos.logback.core.model.SiftModel;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SiftingAppenderBase_setTimeout_Test {

    /**
     * Concrete implementation used for testing.
     */
    private SiftingAppenderBase<String> appender;

    /**
     * Simple concrete subclass of {@link SiftingAppenderBase}.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        @Override
        protected void append(String event) {
            // No‑op – not needed for setTimeout tests.
        }

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            // Always return false – irrelevant for the tested behaviour.
            return false;
        }

        @Override
        protected long getTimestamp(String event) {
            // Return a deterministic timestamp; not used in these tests.
            return System.currentTimeMillis();
        }
    }

    /**
     * Minimal stub discriminator that is always started and returns a constant
     * discriminating value. This satisfies the {@code start()} method of
     * {@link SiftingAppenderBase} without pulling in any real configuration.
     */
    private static class DummyDiscriminator implements Discriminator<String> {

        @Override
        public String getDiscriminatingValue(String event) {
            return "dummy";
        }

        @Override
        public String getKey() {
            return "dummyKey";
        }

        @Override
        public void start() {
            // No‑op – we consider it started.
        }

        @Override
        public void stop() {
            // No‑op.
        }

        @Override
        public boolean isStarted() {
            return true;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestSiftingAppender();
        // Provide a dummy discriminator so that SiftingAppenderBase.start()
        // does not throw a NullPointerException.
        appender.setDiscriminator(new DummyDiscriminator());
        // Start the appender to bring it into a consistent lifecycle state.
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the appender to release any internal resources (e.g., thread pools).
        if (appender != null) {
            appender.stop();
        }
        appender = null;
    }

    /**
     * Supplies the different {@link Duration} values required by the parameterised test.
     */
    private static Stream<Arguments> timeoutProvider() {
        // 3 seconds – reused for reference‑equality test
        Duration preCreated = new Duration(3000L);
        return Stream.of(Arguments.of(new Duration(5000L), "positive 5‑second duration"), Arguments.of(new Duration(0L), "zero duration"), Arguments.of(null, "null value"), Arguments.of(new Duration(-1000L), "negative duration (-1 s)"), Arguments.of(new Duration(Long.MAX_VALUE), "maximum long value"), Arguments.of(preCreated, "reference‑equality test with pre‑created instance"));
    }

    @Test
    void setTimeout_assignsProvidedDuration() {
        // given
        // 42 seconds
        Duration newTimeout = new Duration(42_000L);
        // when
        appender.setTimeout(newTimeout);
        // then
        assertSame(newTimeout, appender.getTimeout(), "The timeout set via setTimeout should be returned unchanged by getTimeout()");
    }

    @Test
    void setTimeout_allowsNullValue() {
        // given
        Duration nullTimeout = null;
        // when
        appender.setTimeout(nullTimeout);
        // then
        assertNull(appender.getTimeout(), "When null is passed to setTimeout, getTimeout should return null");
    }

    /* --------------------------------------------------------------
     *  Parameterised tests covering normal, zero, negative, large,
     *  null and reference‑equality cases.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} ⇒ timeout={1}")
    @MethodSource("timeoutProvider")
    void setTimeout_variousInputs(Duration input, String description) {
        // when
        appender.setTimeout(input);
        // then
        assertSame(input, appender.getTimeout(), "Getter should return the exact same reference that was set. [" + description + "]");
    }

    /* --------------------------------------------------------------
     *  Verify that a later call overwrites the previously stored value.
     * -------------------------------------------------------------- */
    @Test
    void setTimeout_multipleCalls_lastValueWins() {
        // given
        // 2 seconds
        Duration first = new Duration(2000L);
        // 8 seconds
        Duration second = new Duration(8000L);
        // when
        appender.setTimeout(first);
        appender.setTimeout(second);
        // then
        assertSame(second, appender.getTimeout(), "The second call to setTimeout should overwrite the first value");
    }

    /* --------------------------------------------------------------
     *  Ensure that setTimeout does not affect any other fields of the
     *  SiftingAppenderBase instance.
     * -------------------------------------------------------------- */
    @Test
    void setTimeout_noSideEffectOnOtherFields() {
        // given – capture the default values before mutating timeout
        int defaultMaxAppenderCount = appender.getMaxAppenderCount();
        SiftModel defaultSiftModel = appender.getSiftModel();
        Discriminator<String> defaultDiscriminator = appender.getDiscriminator();
        String defaultDiscriminatorKey = appender.getDiscriminatorKey();
        // when
        appender.setTimeout(new Duration(3000L));
        // then – only timeout should have changed
        assertEquals(defaultMaxAppenderCount, appender.getMaxAppenderCount(), "maxAppenderCount must stay unchanged");
        assertSame(defaultSiftModel, appender.getSiftModel(), "siftModel must stay unchanged (should be null by default)");
        assertSame(defaultDiscriminator, appender.getDiscriminator(), "discriminator must stay unchanged (should be null by default)");
        assertEquals(defaultDiscriminatorKey, appender.getDiscriminatorKey(), "discriminatorKey must stay unchanged (should be null by default)");
    }
}
