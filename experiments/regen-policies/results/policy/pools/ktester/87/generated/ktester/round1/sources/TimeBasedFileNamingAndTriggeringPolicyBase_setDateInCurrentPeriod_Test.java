package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Instant;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
// <-- added import
import java.io.File;

@ExtendWith(MockitoExtension.class)
class TimeBasedFileNamingAndTriggeringPolicyBase_setDateInCurrentPeriod_Test {

    private TestPolicy policy;

    /**
     * Simple concrete implementation used only for testing the protected method.
     */
    static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        /**
         * expose the protected {@code dateInCurrentPeriod} for assertions
         */
        Instant getDateInCurrentPeriod() {
            return this.dateInCurrentPeriod;
        }

        /* --------------------------------------------------------------------- */
        /* Minimal implementations of the abstract members required by the base */
        /* --------------------------------------------------------------------- */
        @Override
        protected long computeNextCheck(long timestamp) {
            // Not relevant for the current tests – return a dummy value.
            return timestamp + 1;
        }

        @Override
        public ArchiveRemover getArchiveRemover() {
            return null;
        }

        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return null;
        }

        @Override
        public long getCurrentTime() {
            // Return the artificial time if it has been set, otherwise the system time.
            return (artificialCurrentTime != -1) ? artificialCurrentTime : System.currentTimeMillis();
        }

        @Override
        public String getElapsedPeriodsFileName() {
            return this.elapsedPeriodsFileName;
        }

        @Override
        protected boolean isErrorFree() {
            return this.errorFree;
        }

        @Override
        public boolean isStarted() {
            return this.started;
        }

        @Override
        public void setCurrentTime(long timeInMillis) {
            this.artificialCurrentTime = timeInMillis;
        }

        @Override
        public void setTimeBasedRollingPolicy(TimeBasedRollingPolicy<Object> _tbrp) {
            this.tbrp = _tbrp;
        }

        @Override
        public void start() {
            // No‑op – the real start logic is not needed for these tests.
            this.started = true;
        }

        @Override
        public void stop() {
            // No‑op – just clear the started flag.
            this.started = false;
        }

        @Override
        protected void withErrors() {
            this.errorFree = false;
        }

        // -----------------------------------------------------------------
        // The missing abstract method from TriggeringPolicy<E>
        // -----------------------------------------------------------------
        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            // For the purpose of these unit tests the triggering logic is irrelevant.
            // Returning false keeps the contract satisfied without affecting the
            // behaviour under test (which focuses solely on setDateInCurrentPeriod).
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        policy = new TestPolicy();
        // Ensure a clean state before each test.
        policy.setCurrentTime(-1);
        // make sure started flag is false
        policy.stop();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly necessary but keeps the pattern consistent.
        policy = null;
    }

    /**
     * Provides a stream of arguments: the input timestamp and the expected {@link Instant}.
     * The data mirrors the JSON test cases.
     */
    private static Stream<Arguments> timestampProvider() {
        return Stream.of(// Typical positive timestamp (2021‑07‑01T00:00:00Z)
        Arguments.of(1625097600000L, Instant.ofEpochMilli(1625097600000L)), // Epoch start (1970‑01‑01T00:00:00Z)
        Arguments.of(0L, Instant.ofEpochMilli(0L)), // Negative timestamp (just before epoch)
        Arguments.of(-1L, Instant.ofEpochMilli(-1L)), // Long.MAX_VALUE (far future)
        Arguments.of(Long.MAX_VALUE, Instant.ofEpochMilli(Long.MAX_VALUE)), // Long.MIN_VALUE (far past)
        Arguments.of(Long.MIN_VALUE, Instant.ofEpochMilli(Long.MIN_VALUE)), // Small non‑round timestamp (1970‑01‑01T00:02:03.456Z)
        Arguments.of(123456789L, Instant.ofEpochMilli(123456789L)));
    }

    @Test
    void setDateInCurrentPeriod_setsInstantCorrectly() {
        // GIVEN
        // an arbitrary timestamp
        long epochMillis = 1_640_000_000_000L;
        // WHEN
        policy.setDateInCurrentPeriod(epochMillis);
        // THEN
        Instant expected = Instant.ofEpochMilli(epochMillis);
        Assertions.assertEquals(expected, policy.getDateInCurrentPeriod(), "dateInCurrentPeriod should be set to the Instant representing the supplied epoch millis");
    }

    @Test
    void setDateInCurrentPeriod_overwritesPreviousValue() {
        // GIVEN
        long first = 1_600_000_000_000L;
        long second = 1_700_000_000_000L;
        policy.setDateInCurrentPeriod(first);
        Assertions.assertEquals(Instant.ofEpochMilli(first), policy.getDateInCurrentPeriod(), "initial value must be set correctly");
        // WHEN
        policy.setDateInCurrentPeriod(second);
        // THEN
        Assertions.assertEquals(Instant.ofEpochMilli(second), policy.getDateInCurrentPeriod(), "subsequent call must replace the previous Instant");
    }

    @Test
    void setDateInCurrentPeriod_acceptsZeroAndNegativeTimestamps() {
        // Zero epoch
        policy.setDateInCurrentPeriod(0L);
        Assertions.assertEquals(Instant.ofEpochMilli(0L), policy.getDateInCurrentPeriod(), "zero epoch should be handled");
        // Negative value (before 1970‑01‑01)
        long negative = -123456789L;
        policy.setDateInCurrentPeriod(negative);
        Assertions.assertEquals(Instant.ofEpochMilli(negative), policy.getDateInCurrentPeriod(), "negative epoch millis should be stored as‑is");
    }

    @ParameterizedTest(name = "setDateInCurrentPeriod({0}) should store {1}")
    @MethodSource("timestampProvider")
    void setDateInCurrentPeriod_storesCorrectInstant(long timestamp, Instant expectedInstant) {
        // WHEN
        policy.setDateInCurrentPeriod(timestamp);
        // THEN
        Assertions.assertEquals(expectedInstant, policy.getDateInCurrentPeriod(), () -> "For timestamp " + timestamp + " the stored Instant should be " + expectedInstant);
    }

    /**
     * Test that a second invocation overwrites the previously stored value.
     * This mirrors the last JSON case which supplies two timestamps.
     */
    @Test
    void setDateInCurrentPeriod_secondCallOverwritesFirst() {
        // GIVEN – first timestamp (2021‑07‑01)
        long firstTimestamp = 1625097600000L;
        policy.setDateInCurrentPeriod(firstTimestamp);
        Assertions.assertEquals(Instant.ofEpochMilli(firstTimestamp), policy.getDateInCurrentPeriod(), "First call must store the correct Instant");
        // WHEN – second timestamp (2021‑07‑02)
        long secondTimestamp = 1625184000000L;
        policy.setDateInCurrentPeriod(secondTimestamp);
        // THEN – the value must be the second Instant
        Assertions.assertEquals(Instant.ofEpochMilli(secondTimestamp), policy.getDateInCurrentPeriod(), "Second call must overwrite the previous Instant");
    }
}
