package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.FileAppender;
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
    public void testGetTimeBasedFileNamingAndTriggeringPolicy() throws Exception {
        // Arrange – create a TimeBasedRollingPolicy and configure it
        TimeBasedRollingPolicy<Object> rollingPolicy = new TimeBasedRollingPolicy<>();
        ContextBase context = new ContextBase();
        rollingPolicy.setContext(context);
        rollingPolicy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");

        // The policy expects a parent appender; we provide a mock FileAppender.
        @SuppressWarnings("unchecked")
        FileAppender<Object> mockAppender = (FileAppender<Object>) Mockito.mock(FileAppender.class);
        rollingPolicy.setParent(mockAppender);

        // Act – start the policy (which creates the internal FNATP) and retrieve it
        rollingPolicy.start();
        Object fnatp = rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy();

        // Assert – the FNATP must be created and must carry the same pattern
        assertNotNull("The TimeBasedFileNamingAndTriggeringPolicy should not be null after start()", fnatp);
        // Use reflection to avoid a direct compile‑time dependency on the FNATP type
        Object fileNamePattern = fnatp.getClass()
                                      .getMethod("getFileNamePattern")
                                      .invoke(fnatp);
        assertThat("File name pattern should be propagated to the FNATP",
                fileNamePattern.toString(),
                is("test-%d{yyyy-MM-dd}.log"));

        // Clean‑up
        rollingPolicy.stop();
    }
}
