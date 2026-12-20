package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Unit test for {@link RollingFileAppender#rollover()}.
 * The test verifies that invoking {@code rollover()} on a {@link RollingFileAppender}
 * delegates the call to the configured {@link RollingPolicy}.
 */
public class RollingFileAppender_rollover_5_STest {

    @Test
    public void testRollover() {
        // Create a RollingFileAppender instance (generic type is irrelevant for this test)
        RollingFileAppender<Object> appender = new RollingFileAppender<>();

        // Provide a minimal context – ContextUtil supplies a default one
        appender.setContext(ContextUtil.getContext());

        // Set a dummy file name (the file will not actually be written)
        appender.setFile("target/rolling-test.log");

        // Create a mock RollingPolicy
        RollingPolicy mockPolicy = Mockito.mock(RollingPolicy.class);

        // Stub the lifecycle methods so that start() succeeds and the policy reports as started
        Mockito.doNothing().when(mockPolicy).start();
        Mockito.when(mockPolicy.isStarted()).thenReturn(true);
        // The rollover method itself does nothing (the default mock behaviour is fine)

        // Attach the mock policy to the appender
        appender.setRollingPolicy(mockPolicy);

        // Start the appender – this will invoke mockPolicy.start()
        appender.start();

        // Invoke the method under test
        appender.rollover();

        // Verify that the mock policy's rollover() method was called exactly once
        Mockito.verify(mockPolicy, Mockito.times(1)).rollover();
    }
}
