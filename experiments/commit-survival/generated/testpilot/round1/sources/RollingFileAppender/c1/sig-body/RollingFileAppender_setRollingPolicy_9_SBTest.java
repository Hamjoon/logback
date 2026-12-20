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
import org.mockito.stubbing.Answer;
import java.lang.reflect.Field;

/**
 * Tests for {@link RollingFileAppender#setRollingPolicy(RollingPolicy)}.
 */
public class RollingFileAppender_setRollingPolicy_9_SBTest {

    @Test
    public void testSetRollingPolicy() throws Exception {
        // Create the appender instance (generic type is irrelevant for this test)
        RollingFileAppender<Object> appender = new RollingFileAppender<>();

        // -----------------------------------------------------------------
        // 1) Policy that does NOT implement TriggeringPolicy
        // -----------------------------------------------------------------
        RollingPolicy simplePolicy = Mockito.mock(RollingPolicy.class);
        appender.setRollingPolicy(simplePolicy);

        // Verify that the internal rollingPolicy field points to the supplied object
        Field rollingPolicyField = RollingFileAppender.class.getDeclaredField("rollingPolicy");
        rollingPolicyField.setAccessible(true);
        Object rollingPolicyValue = rollingPolicyField.get(appender);
        assertSame("rollingPolicy should be the policy we set", simplePolicy, rollingPolicyValue);

        // Verify that triggeringPolicy remains null because the policy does not implement TriggeringPolicy
        Field triggeringPolicyField = RollingFileAppender.class.getDeclaredField("triggeringPolicy");
        triggeringPolicyField.setAccessible(true);
        Object triggeringPolicyValue = triggeringPolicyField.get(appender);
        assertNull("triggeringPolicy should be null when policy does not implement TriggeringPolicy", triggeringPolicyValue);

        // -----------------------------------------------------------------
        // 2) Policy that ALSO implements TriggeringPolicy
        // -----------------------------------------------------------------
        // Create a mock that implements both RollingPolicy and TriggeringPolicy
        RollingPolicy combinedPolicy = Mockito.mock(RollingPolicy.class,
                Mockito.withSettings().extraInterfaces(TriggeringPolicy.class));
        appender.setRollingPolicy(combinedPolicy);

        // rollingPolicy should now reference the new policy
        rollingPolicyValue = rollingPolicyField.get(appender);
        assertSame("rollingPolicy should be updated to the new combined policy", combinedPolicy, rollingPolicyValue);

        // triggeringPolicy should be set to the same instance (cast to TriggeringPolicy)
        triggeringPolicyValue = triggeringPolicyField.get(appender);
        assertNotNull("triggeringPolicy should be set when policy implements TriggeringPolicy", triggeringPolicyValue);
        // The object stored must be the same instance we passed in
        assertSame("triggeringPolicy should reference the same object as the combined policy",
                combinedPolicy, triggeringPolicyValue);
    }
}
