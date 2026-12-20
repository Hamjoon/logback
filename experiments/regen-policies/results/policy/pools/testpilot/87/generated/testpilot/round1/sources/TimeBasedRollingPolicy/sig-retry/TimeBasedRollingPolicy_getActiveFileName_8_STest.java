package ch.qos.logback.core.rolling;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link TimeBasedRollingPolicy#getActiveFileName()}.
 *
 * The test uses a static file name pattern (no %d token) so the
 * expected active file name is deterministic and does not depend on the
 * current system time.
 */
public class TimeBasedRollingPolicy_getActiveFileName_8_STest {

    @Test
    public void testGetActiveFileName() {
        // Arrange: create a TimeBasedRollingPolicy instance and configure it
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Minimal required context
        policy.setContext(new ContextBase());

        // Use a static file name pattern – this makes the active file name predictable
        String staticPattern = "test.log";
        policy.setFileNamePattern(staticPattern);

        // The rolling policy expects a parent FileAppender; a mock is sufficient for the test
        @SuppressWarnings("unchecked")
        FileAppender<Object> mockAppender = Mockito.mock(FileAppender.class);
        policy.setParent(mockAppender);

        // Act: start the policy (initialises internal state) and retrieve the active file name
        policy.start();
        String activeFileName = policy.getActiveFileName();

        // Assert: the active file name should be exactly the static pattern we supplied
        assertEquals("The active file name should match the static pattern", staticPattern, activeFileName);
    }
}
