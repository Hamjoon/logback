package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import java.time.Instant;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class TimeBasedFileNamingAndTriggeringPolicyBase_setDateInCurrentPeriod_Test {

    private DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy;

    private Context context;

    @BeforeEach
    void setupBeforeEach() {
        // The concrete implementation used for testing
        policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        // A minimal context is required because the base class extends ContextAwareBase
        context = new ContextBase();
        policy.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the policy is stopped after each test to avoid side‑effects
        if (policy.isStarted()) {
            policy.stop();
        }
    }

    /**
     * Provides the test data for {@link #setDateInCurrentPeriod_mapsTimestampToInstant(long, Instant)}.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> timestampProvider() {
        return Stream.of(// Typical positive timestamp (2021‑06‑01T12:00:00Z)
        arguments(1622548800000L, Instant.parse("2021-06-01T12:00:00Z")), // Epoch timestamp (1970‑01‑01T00:00:00Z)
        arguments(0L, Instant.parse("1970-01-01T00:00:00Z")), // Negative timestamp (1 second before epoch)
        arguments(-1000L, Instant.parse("1969-12-31T23:59:59.999Z")), // Maximum long value (far future)
        arguments(Long.MAX_VALUE, Instant.parse("292278994-08-17T07:12:55.807Z")));
    }

    @Test
    void setDateInCurrentPeriod_assignsCorrectInstant() {
        // GIVEN
        // an arbitrary epoch milli value
        long timestamp = 1_600_000_000_000L;
        // WHEN
        policy.setDateInCurrentPeriod(timestamp);
        // THEN
        Instant expected = Instant.ofEpochMilli(timestamp);
        Assertions.assertEquals(expected, policy.dateInCurrentPeriod, "dateInCurrentPeriod should be set to the Instant derived from the supplied timestamp");
    }

    @Test
    void setDateInCurrentPeriod_overwritesPreviousValue() {
        // GIVEN – first call
        // 2021‑06‑01T12:00:00Z
        long firstTimestamp = 1622548800000L;
        policy.setDateInCurrentPeriod(firstTimestamp);
        assertEquals(Instant.ofEpochMilli(firstTimestamp), policy.dateInCurrentPeriod, "Initial call should set the correct Instant");
        // WHEN – second call with a different timestamp
        // 2021‑06‑02T12:00:00Z
        long secondTimestamp = 1622635200000L;
        policy.setDateInCurrentPeriod(secondTimestamp);
        // THEN – the field must reflect the most recent value
        assertEquals(Instant.ofEpochMilli(secondTimestamp), policy.dateInCurrentPeriod, "Subsequent call must replace the previous Instant");
    }

    @Test
    void setDateInCurrentPeriod_handlesZeroAndNegativeTimestamps() {
        // Zero timestamp (epoch start)
        policy.setDateInCurrentPeriod(0L);
        Assertions.assertEquals(Instant.ofEpochMilli(0L), policy.dateInCurrentPeriod, "Zero timestamp should map to Instant.EPOCH");
        // Negative timestamp (before epoch)
        long negativeTimestamp = -123456789L;
        policy.setDateInCurrentPeriod(negativeTimestamp);
        Assertions.assertEquals(Instant.ofEpochMilli(negativeTimestamp), policy.dateInCurrentPeriod, "Negative timestamps should be represented correctly as Instants before the epoch");
    }

    /**
     * Parameterized test that verifies the {@code setDateInCurrentPeriod} method stores the exact
     * {@link Instant} that corresponds to the supplied epoch‑millisecond timestamp.
     *
     * The data set mirrors the JSON test cases for typical, zero, negative and maximum long values.
     */
    @ParameterizedTest(name = "[{index}] timestamp={0} → expectedInstant={1}")
    @MethodSource("timestampProvider")
    void setDateInCurrentPeriod_mapsTimestampToInstant(long timestamp, Instant expectedInstant) {
        // WHEN
        policy.setDateInCurrentPeriod(timestamp);
        // THEN
        assertEquals(expectedInstant, policy.dateInCurrentPeriod, () -> "dateInCurrentPeriod should be set to the Instant derived from timestamp " + timestamp);
    }
}
