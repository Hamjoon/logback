package ch.qos.logback.core.sift;

import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class SiftingAppenderBase_getTimeout_Test {

    private TestSiftingAppender appender;

//     @Mock
    private Discriminator<String> // mock discriminator for the base class
    discriminator;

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
        // Supply the stub discriminator so that start() does not throw NPE.
        appender.setDiscriminator(discriminator);
        // Starting mirrors typical usage and ensures any internal initialisation is performed.
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the appender to release any resources that could have been allocated during the test.
        appender.stop();
    }

    private static Stream<Arguments> zeroAndNegativeDurationsProvider() {
        return Stream.of(Arguments.of(new Duration(0L)), Arguments.of(new Duration(-500L)));
    }

    @Test
    void getTimeout_returnsDefaultWhenNotSet() {
        Duration timeout = appender.getTimeout();
        assertNotNull(timeout, "Timeout must not be null");
        assertEquals(AppenderTracker.DEFAULT_TIMEOUT, timeout.getMilliseconds(), "Default timeout should match AppenderTracker.DEFAULT_TIMEOUT");
    }

    @Test
    void getTimeout_reflectsValueSetViaSetTimeout() {
        long customMs = 42_000L;
        Duration customDuration = new Duration(customMs);
        appender.setTimeout(customDuration);
        Duration timeout = appender.getTimeout();
        assertNotNull(timeout, "Timeout must not be null after setting a value");
        assertEquals(customMs, timeout.getMilliseconds(), "Timeout should reflect the value supplied to setTimeout()");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getTimeout_returnsNullWhenSetToNull() {
        appender.setTimeout(null);
        Duration timeout = appender.getTimeout();
        assertNull(timeout, "Timeout should be null after setTimeout(null)");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getTimeout_multipleSetTimeout_overwritesPreviousValue() {
        appender.setTimeout(new Duration(2_000L));
        Duration second = new Duration(8_000L);
        appender.setTimeout(second);
        Duration timeout = appender.getTimeout();
        assertNotNull(timeout);
        assertEquals(8_000L, timeout.getMilliseconds(), "Second setTimeout call should overwrite the first");
        assertSame(second, timeout, "Returned instance should be the same as the last set value");
    }

    @Test
    void getTimeout_multipleSetTimeout_lastCallNullWins() {
        appender.setTimeout(new Duration(3_000L));
        appender.setTimeout(null);
        Duration timeout = appender.getTimeout();
        assertNull(timeout, "A later setTimeout(null) should result in a null timeout");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "setTimeout({0}) should be returned unchanged")
    @MethodSource("zeroAndNegativeDurationsProvider")
    void getTimeout_zeroAndNegativeDurations(Duration input) {
        appender.setTimeout(input);
        Duration timeout = appender.getTimeout();
        assertNotNull(timeout);
        assertEquals(input.getMilliseconds(), timeout.getMilliseconds(), "Timeout should preserve the exact millisecond value");
        assertSame(input, timeout, "Returned instance must be the same reference");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getTimeout_returnsSameInstanceAsProvided() {
        Duration customDuration = new Duration(1_234L);
        appender.setTimeout(customDuration);
        Duration timeout = appender.getTimeout();
        assertSame(customDuration, timeout, "getTimeout() must return the exact same Duration instance that was set");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getTimeout_valueUnchangedAfterStart() {
        TestSiftingAppender fresh = new TestSiftingAppender();
        fresh.setDiscriminator(discriminator);
        Duration custom = new Duration(7_000L);
        fresh.setTimeout(custom);
        fresh.start();
        assertSame(custom, fresh.getTimeout(), "Timeout should remain unchanged after start()");
        fresh.stop();
    }

    @Test
    void getTimeout_valueUnchangedAfterStop() {
        Duration custom = new Duration(4_000L);
        appender.setTimeout(custom);
        appender.stop();
        assertSame(custom, appender.getTimeout(), "Timeout should retain its value after stop()");
    }
}