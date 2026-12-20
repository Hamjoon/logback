package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.rolling.RollingPolicy;
import ch.qos.logback.core.rolling.TriggeringPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link RollingFileAppender#start()}.
 */
public class RollingFileAppender_start_1_STest {

    @Test
    public void testStart() {
        // Create the appender (raw type is sufficient for the test)
        RollingFileAppender<?> appender = new RollingFileAppender<>();

        // Provide a minimal context – ContextUtil supplies a default one
        appender.setContext(ContextUtil.getContext());

        // Set a dummy output file (required by FileAppender.start())
        appender.setFile("target/rollingFileAppenderTest.log");

        // Configure a valid file name pattern – the pattern itself is not exercised,
        // we only need a non‑null instance so that RollingFileAppender.start() proceeds.
        FileNamePattern fileNamePattern = new FileNamePattern("test-%d{yyyy-MM-dd}.log", null);
        appender.setFileNamePattern(fileNamePattern);

        // Mock the RollingPolicy and TriggeringPolicy – the appender will delegate to them.
        RollingPolicy rollingPolicy = Mockito.mock(RollingPolicy.class);
        TriggeringPolicy triggeringPolicy = Mockito.mock(TriggeringPolicy.class);

        // The policies expect a reference to their parent appender.
        Mockito.when(rollingPolicy.getParent()).thenReturn(appender);
        Mockito.when(triggeringPolicy.getParent()).thenReturn(appender);

        // Attach the mocked policies to the appender.
        appender.setRollingPolicy(rollingPolicy);
        appender.setTriggeringPolicy(triggeringPolicy);

        // Invoke the method under test.
        appender.start();

        // Verify that the appender reports itself as started.
        assertTrue("Appender should be started when all required components are present", appender.isStarted());

        // Verify that the appender delegated the start call to both policies.
        Mockito.verify(rollingPolicy, Mockito.times(1)).start();
        Mockito.verify(triggeringPolicy, Mockito.times(1)).start();
    }
}
