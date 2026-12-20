package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.RollingPolicy;
import ch.qos.logback.core.rolling.TriggeringPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test for {@link RollingFileAppender#start()}.
 */
public class RollingFileAppender_start_1_STest {

    @Test
    public void testStart() {
        // Create a concrete RollingFileAppender instance (generic type can be Object)
        RollingFileAppender<Object> appender = new RollingFileAppender<>();

        // Prepare a Logback context
        Context context = ContextUtil.getContext();
        appender.setContext(context);

        // Minimal required configuration for FileAppender
        appender.setFile("target/test.log");

        // Mock RollingPolicy and TriggeringPolicy
        RollingPolicy mockRollingPolicy = Mockito.mock(RollingPolicy.class);
        TriggeringPolicy<Object> mockTriggeringPolicy = Mockito.mock(TriggeringPolicy.class);

        // Attach mocks to the appender
        appender.setRollingPolicy(mockRollingPolicy);
        appender.setTriggeringPolicy(mockTriggeringPolicy);

        // Invoke start()
        appender.start();

        // Verify that the policies received the context and were started
        Mockito.verify(mockRollingPolicy).setContext(context);
        Mockito.verify(mockRollingPolicy).start();
        Mockito.verify(mockTriggeringPolicy).setContext(context);
        Mockito.verify(mockTriggeringPolicy).start();

        // The appender itself should be marked as started
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Clean up the test file (optional, not required for the assertion)
        java.io.File f = new java.io.File("target/test.log");
        if (f.exists()) {
            f.delete();
        }
    }
}
