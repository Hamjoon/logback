package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_getTimeBasedFileNamingAndTriggeringPolicy_5_SBTest {

    @Test
    public void testGetTimeBasedFileNamingAndTriggeringPolicy() throws Exception {
        // Create the policy instance
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Minimal required configuration
        policy.setContext(new ContextBase());
        policy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");

        // Mock a parent RollingFileAppender – the policy expects a non‑null parent
        @SuppressWarnings("unchecked")
        RollingFileAppender<Object> parent = Mockito.mock(RollingFileAppender.class);
        policy.setParent(parent);

        // The policy should not have a naming/triggering policy before start()
        assertNull("Policy should be null before start()", policy.getTimeBasedFileNamingAndTriggeringPolicy());

        // Start the policy – this creates the internal TimeBasedFileNamingAndTriggeringPolicy instance
        policy.start();
        assertTrue("Policy should be started", policy.isStarted());

        // Retrieve the policy via the public getter
        Object returnedPolicy = policy.getTimeBasedFileNamingAndTriggeringPolicy();
        assertNotNull("Returned policy must not be null after start()", returnedPolicy);

        // Use reflection to obtain the private field and compare the two references
        Field field = TimeBasedRollingPolicy.class.getDeclaredField("timeBasedFileNamingAndTriggeringPolicy");
        field.setAccessible(true);
        Object internalPolicy = field.get(policy);

        assertSame("Getter should return the exact internal instance", internalPolicy, returnedPolicy);
    }
}
