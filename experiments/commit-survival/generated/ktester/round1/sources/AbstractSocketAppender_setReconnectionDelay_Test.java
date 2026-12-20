package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import java.util.concurrent.TimeUnit;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_setReconnectionDelay_Test {

    private TestSocketAppender appender;

    /**
     * A very small concrete subclass of {@link AbstractSocketAppender}
     * that provides only the abstract members required for instantiation.
     * The implementation details are irrelevant for the {@code setReconnectionDelay}
     * test, therefore they are left as no‑ops or {@code null}.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // Not needed for this test
            return null;
        }

        @Override
        protected void postProcessEvent(Object event) {
            // No processing required for the test
        }

        @Override
        protected void append(Object event) {
            // No appending logic required for the test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // create a fresh instance before each test
        appender = new TestSocketAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // help GC – not strictly necessary but keeps the pattern clear
        appender = null;
    }

    /**
     * Supplies the various {@link Duration} instances required by the
     * {@link #setReconnectionDelay_ShouldStoreProvidedDuration(Duration, String)} test.
     *
     * The values correspond to the JSON test cases supplied in the specification.
     */
    private static Stream<Arguments> provideDurationsForSingleCall() {
        return Stream.of(// typical positive duration (5 seconds)
        Arguments.of(new Duration(TimeUnit.MILLISECONDS.convert(5, TimeUnit.SECONDS)), "Typical positive Duration (5 s)"), // zero length duration
        Arguments.of(new Duration(TimeUnit.MILLISECONDS.convert(0, TimeUnit.MILLISECONDS)), "Zero‑length Duration (0 ms)"), // null value – no exception expected
        Arguments.of(null, "Null Duration"), // complex non‑trivial duration (1 day, 2 hours, 30 minutes)
        Arguments.of(new Duration(TimeUnit.MILLISECONDS.convert(95_400, TimeUnit.SECONDS)), "Complex Duration (1 d 2 h 30 m)"), // negative duration
        Arguments.of(new Duration(TimeUnit.MILLISECONDS.convert(-10, TimeUnit.SECONDS)), "Negative Duration (‑10 s)"), // very large duration (10 years ≈ 3650 days)
        Arguments.of(new Duration(TimeUnit.MILLISECONDS.convert(315_360_000, TimeUnit.SECONDS)), "Very large Duration (10 years)"), // minimal non‑zero duration (1 nanosecond)
        Arguments.of(new Duration(TimeUnit.MILLISECONDS.convert(1, TimeUnit.NANOSECONDS)), "Minimal non‑zero Duration (1 ns)"), // predefined constant ZERO (represented here as zero milliseconds)
        Arguments.of(new Duration(TimeUnit.MILLISECONDS.convert(0, TimeUnit.MILLISECONDS)), "Duration.ZERO constant"));
    }

    /* -----------------------------------------------------------
     *  Tests
     * ----------------------------------------------------------- */
//     @Test
//     void setReconnectionDelay_ShouldStoreProvidedDuration() {
//         // when
//         appender.setReconnectionDelay(delay);
//         // then
//         if (delay == null) {
//             assertNull(appender.getReconnectionDelay(), "When a null Duration is set, getReconnectionDelay() must return null.");
//         } else {
//             // reference equality is required – the same object must be returned
//             assertSame(delay, appender.getReconnectionDelay(), "The reconnection delay returned must be the exact instance that was set.");
//         }
//     }

    /**
     * Ensures that a second invocation of {@code setReconnectionDelay}
     * overwrites the previously stored value.
     */
    @Test
    void setReconnectionDelay_MultipleCalls_OverwritePreviousValue() {
        // given – first delay
        Duration firstDelay = new Duration(TimeUnit.MILLISECONDS.convert(1, TimeUnit.SECONDS));
        // and – second delay
        Duration secondDelay = new Duration(TimeUnit.MILLISECONDS.convert(2, TimeUnit.SECONDS));
        // when – first call
        appender.setReconnectionDelay(firstDelay);
        // and – second call
        appender.setReconnectionDelay(secondDelay);
        // then – the getter must return the *second* instance
        assertSame(secondDelay, appender.getReconnectionDelay(), "After two successive calls, the reconnection delay must be the last value set.");
    }
}