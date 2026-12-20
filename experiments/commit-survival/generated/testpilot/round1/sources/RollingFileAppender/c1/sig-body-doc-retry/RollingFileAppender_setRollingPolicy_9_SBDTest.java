package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link RollingFileAppender#setRollingPolicy(RollingPolicy)}.
 */
public class RollingFileAppender_setRollingPolicy_9_SBDTest {

    @Test
    public void testSetRollingPolicy() {
        // Create the appender and give it a context (required for internal checks)
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        // ContextUtil#getContext() is an instance method in this version of Logback
        ContextUtil contextUtil = new ContextUtil();
        appender.setContext(contextUtil.getContext());

        // --------------------------------------------------------------------
        // 1) RollingPolicy that does NOT implement TriggeringPolicy
        // --------------------------------------------------------------------
        RollingPolicy simplePolicy = Mockito.mock(RollingPolicy.class);
        appender.setRollingPolicy(simplePolicy);

        // The rolling policy should be stored
        assertSame("RollingPolicy should be set", simplePolicy, appender.rollingPolicy);
        // No triggering policy should be set because the policy does not implement TriggeringPolicy
        assertNull("TriggeringPolicy should remain null when policy does not implement it",
                appender.triggeringPolicy);

        // --------------------------------------------------------------------
        // 2) RollingPolicy that ALSO implements TriggeringPolicy
        // --------------------------------------------------------------------
        // Create a mock that implements both interfaces
        RollingPolicy combinedPolicy = Mockito.mock(RollingPolicy.class,
                Mockito.withSettings().extraInterfaces(TriggeringPolicy.class));

        appender.setRollingPolicy(combinedPolicy);

        // Both fields must now reference the same object
        assertSame("RollingPolicy should be updated to the combined policy", combinedPolicy, appender.rollingPolicy);
        assertSame("TriggeringPolicy should be set to the combined policy",
                combinedPolicy, appender.triggeringPolicy);
    }
}
