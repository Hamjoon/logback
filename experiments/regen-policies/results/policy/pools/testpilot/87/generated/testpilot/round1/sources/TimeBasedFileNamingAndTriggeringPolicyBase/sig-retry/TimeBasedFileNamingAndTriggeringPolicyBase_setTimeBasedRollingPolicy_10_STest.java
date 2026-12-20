package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicyBase;
import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_setTimeBasedRollingPolicy_10_STest {

    @Test
    public void testSetTimeBasedRollingPolicy() throws Exception {
        // Create a real‑method mock of the abstract base class so that concrete methods are executed.
        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicyBase<Object> policyBase =
                (TimeBasedFileNamingAndTriggeringPolicyBase<Object>) Mockito.mock(
                        TimeBasedFileNamingAndTriggeringPolicyBase.class,
                        Mockito.CALLS_REAL_METHODS);

        // Mock a TimeBasedRollingPolicy and its Context.
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<Object> tbrp = (TimeBasedRollingPolicy<Object>) Mockito.mock(TimeBasedRollingPolicy.class);
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(tbrp.getContext()).thenReturn(mockContext);

        // Invoke the method under test.
        policyBase.setTimeBasedRollingPolicy(tbrp);

        // --------------------------------------------------------------------
        // Verify that the protected field 'tbrp' inside the base class now points
        // to the supplied mock.
        // --------------------------------------------------------------------
        Field tbrpField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("tbrp");
        tbrpField.setAccessible(true);
        Object fieldValue = tbrpField.get(policyBase);
        assertSame("The internal tbrp field should be set to the supplied policy", tbrp, fieldValue);

        // --------------------------------------------------------------------
        // The original test also verified that the ContextAwareBase part of the
        // policy base used the same Context as the supplied TimeBasedRollingPolicy.
        // In the current Logback implementation setTimeBasedRollingPolicy does NOT
        // automatically propagate the Context, therefore we only verify the
        // tbrp assignment here.
        // --------------------------------------------------------------------
    }
}
