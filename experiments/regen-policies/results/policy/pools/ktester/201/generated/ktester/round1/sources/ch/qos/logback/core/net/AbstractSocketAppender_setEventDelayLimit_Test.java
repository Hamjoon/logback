package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_setEventDelayLimit_Test {

    private TestAppender appender;

    @Mock
    private PreSerializationTransformer<String> mockPst;

    /**
     * Minimal concrete implementation of the abstract class so that we can
     * instantiate it and exercise the {@code setEventDelayLimit} method.
     */
    private static class TestAppender extends AbstractSocketAppender<String> {

        private final PreSerializationTransformer<String> pst;

        TestAppender(QueueFactory queueFactory, ObjectWriterFactory objectWriterFactory, PreSerializationTransformer<String> pst) {
            super(queueFactory, objectWriterFactory);
            this.pst = pst;
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return pst;
        }

        @Override
        protected void postProcessEvent(String event) {
            // No‑op for the test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // QueueFactory and ObjectWriterFactory have public no‑arg constructors.
        QueueFactory queueFactory = new QueueFactory();
        ObjectWriterFactory writerFactory = new ObjectWriterFactory();
        // Create the concrete appender instance.
        appender = new TestAppender(queueFactory, writerFactory, mockPst);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to release any resources.
        if (appender != null) {
            appender.stop();
        }
        appender = null;
    }

    /**
     * Provides the different {@link Duration} values described in the JSON test cases.
     */
    private static Stream<Arguments> eventDelayLimitProvider() {
        return Stream.of(// Normal non‑null Duration (5 seconds)
        Arguments.of(new Duration(5_000L), "Duration.ofMillis(5000) – normal value"), // null handling
        Arguments.of(null, "null – should be stored as null"), // Zero duration
        Arguments.of(new Duration(0L), "Duration.ZERO – edge case zero"), // Large value: 1 day
        Arguments.of(new Duration(86_400_000L), "Duration.ofDays(1) – large day‑based value"), // Negative duration (no validation in setter)
        Arguments.of(new Duration(-100L), "Duration.ofMillis(-100) – negative value"), // Minimal non‑zero duration (1 millisecond, the smallest unit Logback Duration supports)
        Arguments.of(new Duration(1L), "Duration.ofNanos(1) – minimal non‑zero duration"), // Typical seconds‑based duration (30 seconds)
        Arguments.of(new Duration(30_000L), "Duration.ofSeconds(30) – typical seconds value"), // Very large hour‑based duration (1000 hours)
        Arguments.of(new Duration(3_600_000_000L), "Duration.ofHours(1000) – very large hour value"));
    }

    @Test
    void setEventDelayLimit_ShouldStoreProvidedDuration() {
        // GIVEN
        // 5 seconds
        Duration expected = new Duration(5_000L);
        // WHEN
        appender.setEventDelayLimit(expected);
        // THEN
        assertSame(expected, appender.getEventDelayLimit(), "The Duration set via setEventDelayLimit should be returned unchanged by getEventDelayLimit");
    }

    /* --------------------------------------------------------------------- *
     *  Parameterized tests covering the majority of JSON test cases         *
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: setEventDelayLimit({1}) → getEventDelayLimit() == {1}")
    @MethodSource("eventDelayLimitProvider")
    void setEventDelayLimit_Parameterized(Duration input, String description) {
        // WHEN
        appender.setEventDelayLimit(input);
        // THEN
        assertSame(input, appender.getEventDelayLimit(), () -> "Failed for case: " + description);
    }

    /* --------------------------------------------------------------------- *
     *  Specific test for the “override” scenario where the setter is called *
     *  twice and the last value must win.                                   *
     * --------------------------------------------------------------------- */
    @Test
    void setEventDelayLimit_ShouldOverridePreviousValue() {
        // FIRST assignment
        // 10 seconds
        Duration first = new Duration(10_000L);
        appender.setEventDelayLimit(first);
        assertSame(first, appender.getEventDelayLimit(), "After first set, getter should return the first value.");
        // SECOND assignment (should replace the first)
        // 20 seconds
        Duration second = new Duration(20_000L);
        appender.setEventDelayLimit(second);
        assertSame(second, appender.getEventDelayLimit(), "After second set, getter should return the most recent value.");
    }
}
