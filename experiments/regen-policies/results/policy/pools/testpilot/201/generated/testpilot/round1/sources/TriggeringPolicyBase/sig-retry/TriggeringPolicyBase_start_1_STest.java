package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.TriggeringPolicyBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.File;

/**
 * Tests for {@link TriggeringPolicyBase#start()}.
 */
public class TriggeringPolicyBase_start_1_STest {

    @Test
    public void testStart() {
        // -----------------------------------------------------------------
        // Helper concrete implementation of the abstract TriggeringPolicyBase
        // -----------------------------------------------------------------
        class TestPolicy extends TriggeringPolicyBase<Object> {
            @Override
            public boolean isTriggeringEvent(File activeFile, Object event) {
                // For the purpose of this test the triggering logic is irrelevant.
                return false;
            }
        }

        // --------------------------------------------------------------
        // 1) No Context set – start() must NOT mark the policy as started
        // --------------------------------------------------------------
        TestPolicy policyNoContext = Mockito.spy(new TestPolicy());
        policyNoContext.start();

        // the policy should not be started
        assertFalse("Policy should not be started when context is missing", policyNoContext.isStarted());

        // an error message about the missing context should have been logged
        Mockito.verify(policyNoContext).addError(Mockito.matches(".*No context.*"));

        // --------------------------------------------------------------
        // 2) Context is provided – start() must mark the policy as started
        // --------------------------------------------------------------
        TestPolicy policyWithContext = Mockito.spy(new TestPolicy());
        Context mockContext = Mockito.mock(Context.class);
        policyWithContext.setContext(mockContext);
        policyWithContext.start();

        // the policy should now be started
        assertTrue("Policy should be started when a context is set", policyWithContext.isStarted());

        // no error should have been logged in this case
        Mockito.verify(policyWithContext, Mockito.never()).addError(Mockito.anyString());
    }
}
