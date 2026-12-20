package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.TriggeringPolicyBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class TriggeringPolicyBase_start_1_STest {

    @Test
    public void testStart() {
        // Create a concrete instance of the abstract TriggeringPolicyBase
        TriggeringPolicyBase<Object> policy = new TriggeringPolicyBase<Object>() {
            @Override
            public boolean isTriggeringEvent(Object event) {
                // Simple stub implementation – not relevant for this test
                return false;
            }
        };

        // Verify that the policy is not started before invoking start()
        assertFalse("Policy should not be started initially", policy.isStarted());

        // Provide a mock Context (required for a successful start)
        Context mockContext = Mockito.mock(Context.class);
        policy.setContext(mockContext);

        // Invoke the start method under test
        policy.start();

        // After start() the policy should report that it is started
        assertTrue("Policy should be started after start() is called with a context", policy.isStarted());
    }
}
