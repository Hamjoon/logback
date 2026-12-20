package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link RollingFileAppender#setTriggeringPolicy(TriggeringPolicy)}.
 * The test verifies that the method correctly assigns the triggering policy
 * and, when the supplied policy also implements {@link RollingPolicy},
 * assigns it to the rollingPolicy field as well.
 */
public class RollingFileAppender_setTriggeringPolicy_10_SBTest {

    @Test
    public void testSetTriggeringPolicy() {
        // Create a fresh appender instance
        RollingFileAppender<Object> appender = new RollingFileAppender<>();

        // -----------------------------------------------------------------
        // 1) Policy that does NOT implement RollingPolicy
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        TriggeringPolicy<Object> simplePolicy = Mockito.mock(TriggeringPolicy.class);
        // pre‑condition checks
        assertNull("triggeringPolicy should be null before setting", appender.triggeringPolicy);
        assertNull("rollingPolicy should be null before setting", appender.rollingPolicy);

        // invoke the method under test
        appender.setTriggeringPolicy(simplePolicy);

        // verify that only triggeringPolicy is set
        assertSame("triggeringPolicy must be the supplied instance", simplePolicy, appender.triggeringPolicy);
        assertNull("rollingPolicy must remain null when policy is not a RollingPolicy", appender.rollingPolicy);

        // -----------------------------------------------------------------
        // 2) Policy that ALSO implements RollingPolicy
        // -----------------------------------------------------------------
        // Create a mock that implements both interfaces
        @SuppressWarnings("unchecked")
        RollingPolicy rollingPolicyMock = Mockito.mock(
                RollingPolicy.class,
                Mockito.withSettings().extraInterfaces(TriggeringPolicy.class));

        // Cast to TriggeringPolicy to pass to the setter
        @SuppressWarnings("unchecked")
        TriggeringPolicy<Object> rollingPolicyAsTrigger = (TriggeringPolicy<Object>) rollingPolicyMock;

        // invoke the method again with the dual‑type mock
        appender.setTriggeringPolicy(rollingPolicyAsTrigger);

        // verify that both fields now reference the same mock
        assertSame("triggeringPolicy must be the supplied RollingPolicy instance",
                rollingPolicyAsTrigger, appender.triggeringPolicy);
        assertSame("rollingPolicy must be set when policy implements RollingPolicy",
                rollingPolicyMock, appender.rollingPolicy);
    }
}
