package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link RollingFileAppender#setRollingPolicy(RollingPolicy)}.
 */
public class RollingFileAppender_setRollingPolicy_9_SBDTest {

    /**
     * A thin subclass that exposes the protected fields via getters so that
     * the test can verify the internal state after invoking {@code setRollingPolicy}.
     */
    private static class TestAppender extends RollingFileAppender<Object> {
        @Override
        public RollingPolicy getRollingPolicy() {
            return this.rollingPolicy;
        }

        @Override
        public TriggeringPolicy<Object> getTriggeringPolicy() {
            return this.triggeringPolicy;
        }
    }

    @Test
    public void testSetRollingPolicy() {
        // Create a mock that implements both RollingPolicy and TriggeringPolicy
        RollingPolicy mockPolicy = Mockito.mock(
                RollingPolicy.class,
                Mockito.withSettings().extraInterfaces(TriggeringPolicy.class));

        // Verify that the mock indeed implements TriggeringPolicy
        assertTrue("Mock should implement TriggeringPolicy", mockPolicy instanceof TriggeringPolicy);

        // Instantiate the test appender
        TestAppender appender = new TestAppender();

        // Initially both policies should be null
        assertNull(appender.getRollingPolicy());
        assertNull(appender.getTriggeringPolicy());

        // Set the rolling policy
        appender.setRollingPolicy(mockPolicy);

        // The rolling policy field must now reference the mock
        assertSame("Rolling policy should be set to the supplied instance",
                mockPolicy, appender.getRollingPolicy());

        // Because the supplied policy also implements TriggeringPolicy,
        // the appender's triggeringPolicy must be set to the same instance
        assertSame("Triggering policy should be set to the supplied instance when it implements TriggeringPolicy",
                mockPolicy, appender.getTriggeringPolicy());
    }
}
