package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicyBase;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_setTimeBasedRollingPolicy_10_SBTest {

    @Test
    public void testSetTimeBasedRollingPolicy() throws Exception {
        // Create a real‑method mock of the abstract base class.
        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicyBase<Object> policy =
                Mockito.mock(TimeBasedFileNamingAndTriggeringPolicyBase.class, Mockito.CALLS_REAL_METHODS);

        // Mock a TimeBasedRollingPolicy that will be injected.
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<Object> mockTbrp = Mockito.mock(TimeBasedRollingPolicy.class);

        // Use reflection to obtain the private field that stores the reference.
        Field tbrpField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("tbrp");
        tbrpField.setAccessible(true);

        // 1️⃣ Verify that after setting a non‑null policy the field holds the same instance.
        policy.setTimeBasedRollingPolicy(mockTbrp);
        Object stored = tbrpField.get(policy);
        assertSame("The tbrp field should reference the policy that was set", mockTbrp, stored);

        // 2️⃣ Verify that setting null clears the reference.
        policy.setTimeBasedRollingPolicy(null);
        Object cleared = tbrpField.get(policy);
        assertNull("The tbrp field should be null after setting a null policy", cleared);
    }
}
