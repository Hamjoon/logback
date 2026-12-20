package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_withErrors_12_STest {

    @Test
    public void testWithErrors() throws Exception {
        // Create a concrete subclass (TimeBasedRollingPolicy) that inherits the protected method.
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Provide a mock Context to avoid NPEs inside the base class.
        Context mockContext = Mockito.mock(Context.class);
        policy.setContext(mockContext);

        // Access the private 'errorFree' flag defined in the base class.
        Field errorFreeField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("errorFree");
        errorFreeField.setAccessible(true);

        // Initially the policy should be error‑free.
        assertTrue("Policy should start error‑free", (Boolean) errorFreeField.get(policy));

        // Invoke the protected withErrors() method via reflection.
        Method withErrorsMethod = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredMethod("withErrors");
        withErrorsMethod.setAccessible(true);
        withErrorsMethod.invoke(policy);

        // After invoking withErrors(), the errorFree flag must be false.
        assertFalse("Policy should no longer be error‑free after withErrors()",
                (Boolean) errorFreeField.get(policy));
    }
}
