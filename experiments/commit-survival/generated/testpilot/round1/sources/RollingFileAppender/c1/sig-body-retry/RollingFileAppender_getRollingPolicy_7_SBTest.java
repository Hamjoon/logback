package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.ContextBase;               // <-- added import
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link RollingFileAppender#getRollingPolicy()}.
 */
public class RollingFileAppender_getRollingPolicy_7_SBTest {

    @Test
    public void testGetRollingPolicy() {
        // Create a RollingFileAppender instance (type parameter is irrelevant for this test)
        RollingFileAppender<Object> appender = new RollingFileAppender<>();

        // Provide a minimal context so that the appender can be configured without NPEs
        appender.setContext(new ContextBase());   // <-- use ContextBase directly

        // Mock a RollingPolicy – we only need the reference, no behaviour
        RollingPolicy mockPolicy = Mockito.mock(RollingPolicy.class);

        // Assign the mock policy to the appender
        appender.setRollingPolicy(mockPolicy);

        // Verify that the getter returns exactly the same instance that was set
        assertThat(appender.getRollingPolicy(), Matchers.sameInstance(mockPolicy));
    }
}
