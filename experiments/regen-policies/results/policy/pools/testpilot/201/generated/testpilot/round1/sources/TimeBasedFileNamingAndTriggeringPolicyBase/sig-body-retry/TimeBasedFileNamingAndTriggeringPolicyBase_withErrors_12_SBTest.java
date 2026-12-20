package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicyBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_withErrors_12_SBTest {

    @Test
    public void testWithErrors() throws Exception {
        // Create a mock of the abstract class that calls real methods.
        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicyBase<Object> policy =
                (TimeBasedFileNamingAndTriggeringPolicyBase<Object>) Mockito.mock(
                        TimeBasedFileNamingAndTriggeringPolicyBase.class,
                        Mockito.CALLS_REAL_METHODS);

        // Access the private/protected field 'errorFree' via reflection.
        Field errorFreeField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("errorFree");
        errorFreeField.setAccessible(true);

        // Ensure the flag starts as true for the purpose of this test.
        // (In the actual implementation the default may be false; we set it explicitly.)
        errorFreeField.set(policy, true);
        assertTrue("Policy should start error‑free (forced for test)", (boolean) errorFreeField.get(policy));

        // Invoke the protected withErrors() method via reflection.
        Method withErrorsMethod = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredMethod("withErrors");
        withErrorsMethod.setAccessible(true);
        withErrorsMethod.invoke(policy);

        // After invoking withErrors(), errorFree must be false.
        assertFalse("Policy should no longer be error‑free after withErrors()",
                (boolean) errorFreeField.get(policy));

        // Calling withErrors() again must keep the flag false (idempotent).
        withErrorsMethod.invoke(policy);
        assertFalse("Policy should remain non‑error‑free after a second withErrors() call",
                (boolean) errorFreeField.get(policy));
    }
}
