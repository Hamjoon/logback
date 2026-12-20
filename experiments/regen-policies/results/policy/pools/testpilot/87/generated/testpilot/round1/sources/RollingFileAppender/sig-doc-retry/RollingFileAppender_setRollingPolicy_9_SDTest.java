package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.TriggeringPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link RollingFileAppender#setRollingPolicy(RollingPolicy)}.
 */
public class RollingFileAppender_setRollingPolicy_9_SDTest {

    @Test
    public void testSetRollingPolicy() throws Exception {
        // Create the appender and give it a context (required for the internal logic)
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        Context context = new ContextBase();          // use a concrete Context implementation
        appender.setContext(context);

        // -----------------------------------------------------------------
        // 1) Simple RollingPolicy (does NOT implement TriggeringPolicy)
        // -----------------------------------------------------------------
        RollingPolicy simplePolicy = Mockito.mock(RollingPolicy.class);
        // make setContext a no‑op (the real method is void)
        Mockito.doNothing().when(simplePolicy).setContext(Mockito.any(Context.class));

        appender.setRollingPolicy(simplePolicy);

        // Verify that the rolling policy was stored
        assertSame("RollingPolicy should be stored unchanged", simplePolicy,
                getPrivateField(appender, "rollingPolicy"));
        // Verify that the triggering policy was NOT set (remains null)
        assertNull("TriggeringPolicy should stay null when policy does not implement it",
                getPrivateField(appender, "triggeringPolicy"));
        // Verify that the policy received the appender's context
        Mockito.verify(simplePolicy).setContext(context);

        // -----------------------------------------------------------------
        // 2) RollingPolicy that also implements TriggeringPolicy
        // -----------------------------------------------------------------
        // Create a mock that implements both interfaces
        RollingPolicy combinedPolicy = Mockito.mock(RollingPolicy.class,
                Mockito.withSettings().extraInterfaces(TriggeringPolicy.class));
        // Cast to TriggeringPolicy for verification later
        @SuppressWarnings("unchecked")
        TriggeringPolicy<Object> combinedTrigger = (TriggeringPolicy<Object>) combinedPolicy;
        Mockito.doNothing().when(combinedPolicy).setContext(Mockito.any(Context.class));

        appender.setRollingPolicy(combinedPolicy);

        // Verify that the rolling policy field now points to the combined policy
        assertSame("RollingPolicy should be updated to the combined policy", combinedPolicy,
                getPrivateField(appender, "rollingPolicy"));
        // Verify that the triggering policy field was also set to the same instance
        assertSame("TriggeringPolicy should be set to the combined policy when it implements TriggeringPolicy",
                combinedTrigger, getPrivateField(appender, "triggeringPolicy"));
        // Verify that the combined policy also received the context
        Mockito.verify(combinedPolicy).setContext(context);
    }

    /**
     * Helper that uses reflection to read a private field from the appender.
     *
     * @param target    the object containing the field
     * @param fieldName the name of the private field
     * @return the value of the field
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
