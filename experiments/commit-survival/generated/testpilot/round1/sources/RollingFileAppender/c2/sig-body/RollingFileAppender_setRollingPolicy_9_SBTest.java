package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class RollingFileAppender_setRollingPolicy_9_SBTest {

    @Test
    public void testSetRollingPolicy() throws Exception {
        // -----------------------------------------------------------------
        // 1. Verify that a plain RollingPolicy is stored in the rollingPolicy
        //    field and does NOT affect the triggeringPolicy field.
        // -----------------------------------------------------------------
        RollingFileAppender<Object> appender = new RollingFileAppender<>();

        // create a simple mock RollingPolicy
        RollingPolicy plainPolicy = Mockito.mock(RollingPolicy.class);
        appender.setRollingPolicy(plainPolicy);

        // use reflection to read the protected fields
        Field rollingPolicyField = RollingFileAppender.class.getDeclaredField("rollingPolicy");
        rollingPolicyField.setAccessible(true);
        Object storedRollingPolicy = rollingPolicyField.get(appender);
        assertSame("The rollingPolicy field should contain the policy we set", plainPolicy, storedRollingPolicy);

        Field triggeringPolicyField = RollingFileAppender.class.getDeclaredField("triggeringPolicy");
        triggeringPolicyField.setAccessible(true);
        Object storedTriggeringPolicy = triggeringPolicyField.get(appender);
        assertNull("triggeringPolicy should remain null when the policy does not implement TriggeringPolicy",
                storedTriggeringPolicy);

        // -----------------------------------------------------------------
        // 2. Verify that a RollingPolicy that also implements TriggeringPolicy
        //    is stored in both fields.
        // -----------------------------------------------------------------
        // Mockito can create a mock that implements multiple interfaces.
        RollingPolicy combinedPolicy = Mockito.mock(RollingPolicy.class,
                Mockito.withSettings().extraInterfaces(TriggeringPolicy.class));

        // reset the appender to a clean state
        appender = new RollingFileAppender<>();

        appender.setRollingPolicy(combinedPolicy);

        // re‑read the fields
        storedRollingPolicy = rollingPolicyField.get(appender);
        assertSame("The rollingPolicy field should contain the combined policy", combinedPolicy, storedRollingPolicy);

        storedTriggeringPolicy = triggeringPolicyField.get(appender);
        assertSame("The triggeringPolicy field should also contain the combined policy",
                combinedPolicy, storedTriggeringPolicy);
    }
}
