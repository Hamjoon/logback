package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import java.io.File;
import org.junit.Test;
import static org.junit.Assert.*;

public class TriggeringPolicyBase_start_1_STest {

    @Test
    public void testStart() {
        // ----- Scenario 1: start without a context (should NOT start) -----
        TriggeringPolicyBase<Object> policyWithoutContext = new TriggeringPolicyBase<Object>() {
            @Override
            public boolean isTriggeringEvent(File file, Object event) {
                // For the purpose of this test the triggering logic is irrelevant.
                return false;
            }
        };
        policyWithoutContext.start();
        assertFalse("Policy should not be started when no context is set",
                policyWithoutContext.isStarted());

        // ----- Scenario 2: start with a proper context (should start) -----
        TriggeringPolicyBase<Object> policyWithContext = new TriggeringPolicyBase<Object>() {
            @Override
            public boolean isTriggeringEvent(File file, Object event) {
                // For the purpose of this test the triggering logic is irrelevant.
                return false;
            }
        };
        policyWithContext.setContext(new ContextBase()); // provide a valid context
        policyWithContext.start();
        assertTrue("Policy should be started when a context is set",
                policyWithContext.isStarted());
    }
}
