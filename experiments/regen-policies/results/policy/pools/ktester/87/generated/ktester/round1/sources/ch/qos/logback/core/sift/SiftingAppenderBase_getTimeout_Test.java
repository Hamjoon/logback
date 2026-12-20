package ch.qos.logback.core.sift;

import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SiftingAppenderBase_getTimeout_Test {

    private TestSiftingAppender appender;

    /**
     * Concrete test implementation of the abstract base class.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {

        @Override
        protected void append(Object event) {
            // No‑op – not needed for timeout tests
        }

        @Override
        protected boolean eventMarksEndOfLife(Object event) {
            return false;
        }

        @Override
        protected long getTimestamp(Object event) {
            return System.currentTimeMillis();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSiftingAppender();
        // No need to start the appender for timeout tests; starting would require a discriminator.
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop only if the appender was started; harmless otherwise.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    @Test
    void getTimeout_returnsDefaultDuration() {
        // Expected default duration (milliseconds) taken from the constant.
        Duration expected = new Duration(AppenderTracker.DEFAULT_TIMEOUT);
        // Act
        Duration actual = appender.getTimeout();
        // Assert
        assertNotNull(actual, "Timeout should never be null");
        assertEquals(expected, actual, "Default timeout does not match the value defined by AppenderTracker.DEFAULT_TIMEOUT");
    }

    @Test
    void getTimeout_returnsCustomDurationAfterSet() {
        // Arrange: create a custom duration and set it on the appender (12,345 ms)
        Duration custom = new Duration(12_345L);
        appender.setTimeout(custom);
        // Act: retrieve the timeout
        Duration actual = appender.getTimeout();
        // Assert: the retrieved value matches the one we set
        assertEquals(custom, actual, "Timeout after setTimeout() should match the provided duration");
    }
}