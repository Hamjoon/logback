package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicyBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_isErrorFree_13_SBTest {

    @Test
    public void testIsErrorFree() throws Exception {
        // Create a mock that calls real (non‑abstract) methods.
        TimeBasedFileNamingAndTriggeringPolicyBase<Object> policy =
                Mockito.mock(TimeBasedFileNamingAndTriggeringPolicyBase.class, Mockito.CALLS_REAL_METHODS);

        // Access the protected 'errorFree' field via reflection.
        Field errorFreeField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("errorFree");
        errorFreeField.setAccessible(true);

        // Scenario 1: errorFree == true
        errorFreeField.set(policy, true);
        assertTrue("isErrorFree() should return true when errorFree field is true", policy.isErrorFree());

        // Scenario 2: errorFree == false
        errorFreeField.set(policy, false);
        assertFalse("isErrorFree() should return false when errorFree field is false", policy.isErrorFree());
    }
}
