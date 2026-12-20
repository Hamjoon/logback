package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SiftingAppenderBase_getTimeout_Test {

    private TestSiftingAppender appender;

    /**
     * Concrete implementation used for the tests.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        @Override
        protected void append(String event) {
            // no‑op for testing
        }

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            // never ends life in this test
            return false;
        }

        @Override
        protected long getTimestamp(String event) {
            return System.currentTimeMillis();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestSiftingAppender();
        // The base class does not require explicit start() for getTimeout(),
        // but calling start() mirrors typical usage and ensures internal
        // initialisation (if any) is performed.
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the appender to release any resources that could have been
        // allocated during the test (e.g., internal tracker threads).
        appender.stop();
    }

    private static Stream<Arguments> zeroAndNegativeDurationsProvider() {
        return Stream.of(Arguments.of(new Duration(0L)), Arguments.of(new Duration(-500L)));
    }

    @Test
    void getTimeout_returnsDefaultWhenNotSet() {
        // Given – the appender has just been created (setupBeforeEach)
        // When
        Duration timeout = appender.getTimeout();
        // Then – the default timeout should be equal to the constant used by
        // AppenderTracker (DEFAULT_TIMEOUT). The Duration class stores the value
        // in milliseconds, so we compare the raw long values.
        assertNotNull(timeout, "Timeout must not be null");
        assertEquals(AppenderTracker.DEFAULT_TIMEOUT, timeout.getMilliseconds(), "Default timeout should match AppenderTracker.DEFAULT_TIMEOUT");
    }

    @Test
    void getTimeout_reflectsValueSetViaSetTimeout() {
        // Given
        // 42 seconds
        long customMs = 42_000L;
        Duration customDuration = new Duration(customMs);
        appender.setTimeout(customDuration);
        // When
        Duration timeout = appender.getTimeout();
        // Then
        assertNotNull(timeout, "Timeout must not be null after setting a value");
        assertEquals(customMs, timeout.getMilliseconds(), "Timeout should reflect the value supplied to setTimeout()");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getTimeout_returnsNullWhenSetToNull() {
        // Given
        appender.setTimeout(null);
        // When
        Duration timeout = appender.getTimeout();
        // Then
        assertNull(timeout, "Timeout should be null after setTimeout(null)");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getTimeout_multipleSetTimeout_overwritesPreviousValue() {
        // First set
        appender.setTimeout(new Duration(2_000L));
        // Second set – should win
        Duration second = new Duration(8_000L);
        appender.setTimeout(second);
        // When
        Duration timeout = appender.getTimeout();
        // Then
        assertNotNull(timeout);
        assertEquals(8_000L, timeout.getMilliseconds(), "Second setTimeout call should overwrite the first");
        assertSame(second, timeout, "Returned instance should be the same as the last set value");
    }

    @Test
    void getTimeout_multipleSetTimeout_lastCallNullWins() {
        // First set a non‑null value
        appender.setTimeout(new Duration(3_000L));
        // Then set null
        appender.setTimeout(null);
        // When
        Duration timeout = appender.getTimeout();
        // Then
        assertNull(timeout, "A later setTimeout(null) should result in a null timeout");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "setTimeout({0}) should be returned unchanged")
    @MethodSource("zeroAndNegativeDurationsProvider")
    void getTimeout_zeroAndNegativeDurations(Duration input) {
        // Given
        appender.setTimeout(input);
        // When
        Duration timeout = appender.getTimeout();
        // Then
        assertNotNull(timeout);
        assertEquals(input.getMilliseconds(), timeout.getMilliseconds(), "Timeout should preserve the exact millisecond value");
        assertSame(input, timeout, "Returned instance must be the same reference");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getTimeout_returnsSameInstanceAsProvided() {
        // Given
        Duration customDuration = new Duration(1_234L);
        appender.setTimeout(customDuration);
        // When
        Duration timeout = appender.getTimeout();
        // Then
        assertSame(customDuration, timeout, "getTimeout() must return the exact same Duration instance that was set");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getTimeout_valueUnchangedAfterStart() {
        // Create a fresh appender without the @BeforeEach start()
        TestSiftingAppender fresh = new TestSiftingAppender();
        Duration custom = new Duration(7_000L);
        fresh.setTimeout(custom);
        // When: start the appender
        fresh.start();
        // Then: timeout must stay the same
        assertSame(custom, fresh.getTimeout(), "Timeout should remain unchanged after start()");
        // clean‑up
        fresh.stop();
    }

    @Test
    void getTimeout_valueUnchangedAfterStop() {
        // Given: timeout already set and appender started (handled by @BeforeEach)
        Duration custom = new Duration(4_000L);
        appender.setTimeout(custom);
        // When: stop the appender
        appender.stop();
        // Then: the timeout field must retain its value
        assertSame(custom, appender.getTimeout(), "Timeout should retain its value after stop()");
    }
}
