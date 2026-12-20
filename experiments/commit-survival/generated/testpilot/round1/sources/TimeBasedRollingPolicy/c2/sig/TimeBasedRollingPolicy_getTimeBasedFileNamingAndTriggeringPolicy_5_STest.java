package ch.qos.logback.core.rolling;

import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.rolling.helper.TimeBasedFileNamingAndTriggeringPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests the {@link TimeBasedRollingPolicy#getTimeBasedFileNamingAndTriggeringPolicy()}
 * method. The test verifies that after the policy is started the returned
 * {@link TimeBasedFileNamingAndTriggeringPolicy} instance is non‑null and
 * correctly reflects the file name pattern that was configured on the
 * {@link TimeBasedRollingPolicy}.
 */
public class TimeBasedRollingPolicy_getTimeBasedFileNamingAndTriggeringPolicy_5_STest {

    @Test
    public void testGetTimeBasedFileNamingAndTriggeringPolicy() {
        // Arrange – create a TimeBasedRollingPolicy and configure it
        TimeBasedRollingPolicy<Object> rollingPolicy = new TimeBasedRollingPolicy<>();
        LoggerContext context = new LoggerContext();
        rollingPolicy.setContext(context);
        rollingPolicy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");

        // The policy expects a parent appender; we provide a mock.
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = (Appender<Object>) Mockito.mock(Appender.class);
        rollingPolicy.setParent(mockAppender);

        // Act – start the policy (which creates the internal FNATP) and retrieve it
        rollingPolicy.start();
        TimeBasedFileNamingAndTriggeringPolicy<Object> fnatp =
                rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy();

        // Assert – the FNATP must be created and must carry the same pattern
        assertNotNull("The TimeBasedFileNamingAndTriggeringPolicy should not be null after start()", fnatp);
        assertThat("File name pattern should be propagated to the FNATP",
                fnatp.getFileNamePattern().toString(),
                is("test-%d{yyyy-MM-dd}.log"));

        // Clean‑up
        rollingPolicy.stop();
    }
}
