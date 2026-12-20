package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicyBase;
import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.File;

/**
 * Tests for {@link TimeBasedFileNamingAndTriggeringPolicyBase#setTimeBasedRollingPolicy(TimeBasedRollingPolicy)}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_setTimeBasedRollingPolicy_10_STest {

    /**
     * A concrete subclass that exposes the protected {@code tbrp} field via a getter.
     * It also provides a trivial implementation of the abstract {@code isTriggeringEvent}
     * method required by {@link TimeBasedFileNamingAndTriggeringPolicyBase}.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {
        TimeBasedRollingPolicy<Object> getTbrp() {
            return this.tbrp;
        }

        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            // For the purpose of this test the triggering logic is irrelevant.
            // Returning false keeps the implementation simple.
            return false;
        }
    }

    @Test
    public void testSetTimeBasedRollingPolicy() {
        // -----------------------------------------------------------------
        // 1. Verify that a non‑null rolling policy is stored and its context
        //    is propagated to the naming/triggering policy.
        // -----------------------------------------------------------------
        TestPolicy policy = new TestPolicy();

        // initially there is no context attached to the policy
        assertNull("Context should be null before a rolling policy is set", policy.getContext());

        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<Object> mockTbrp = (TimeBasedRollingPolicy<Object>) Mockito.mock(TimeBasedRollingPolicy.class);
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockTbrp.getContext()).thenReturn(mockContext);

        // invoke the method under test
        policy.setTimeBasedRollingPolicy(mockTbrp);

        // the internal field must reference the supplied mock
        assertSame("The TimeBasedRollingPolicy should be stored in the policy", mockTbrp, policy.getTbrp());

        // the context of the policy must be the same as the rolling policy's context
        assertSame("The context should be propagated from the rolling policy", mockContext, policy.getContext());

        // -----------------------------------------------------------------
        // 2. Verify that passing null clears the stored rolling policy but does
        //    not alter the already‑set context (the implementation only clears
        //    the reference; it does not reset the context).
        // -----------------------------------------------------------------
        policy.setTimeBasedRollingPolicy(null);
        assertNull("The stored TimeBasedRollingPolicy should be cleared when null is passed", policy.getTbrp());
        // The context remains unchanged – this matches the behaviour of the
        // actual Logback implementation.
        assertSame("Context should remain unchanged after setting a null rolling policy", mockContext, policy.getContext());
    }
}
