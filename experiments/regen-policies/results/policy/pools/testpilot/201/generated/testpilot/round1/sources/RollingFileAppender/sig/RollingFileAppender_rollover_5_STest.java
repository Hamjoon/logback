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
import ch.qos.logback.core.rolling.RollingPolicy;

/**
 * Test for {@link RollingFileAppender#rollover()}.
 */
public class RollingFileAppender_rollover_5_STest {

    @Test
    public void testRollover() {
        // Create the appender under test
        RollingFileAppender<Object> appender = new RollingFileAppender<>();

        // Mock a RollingPolicy and stub its lifecycle methods
        RollingPolicy mockPolicy = Mockito.mock(RollingPolicy.class);
        Mockito.doNothing().when(mockPolicy).start();
        Mockito.doNothing().when(mockPolicy).rollover();

        // Wire the mock policy into the appender
        appender.setContext(ContextUtil.getContext());
        appender.setRollingPolicy(mockPolicy);

        // Start the appender (which will start the policy)
        appender.start();

        // Invoke the method under test
        appender.rollover();

        // Verify that the rolling policy's rollover method was called exactly once
        Mockito.verify(mockPolicy, Mockito.times(1)).rollover();
    }
}
