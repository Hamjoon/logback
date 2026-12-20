package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_withErrors_12_SBTest {

    @Test
    public void testWithErrors() throws Exception {
        // Create a concrete instance of a subclass (TimeBasedRollingPolicy) that inherits the protected method.
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        policy.setContext(new ContextBase()); // minimal context, not used by withErrors()

        // Initially the policy should be error‑free.
        assertTrue("errorFree should be true before invoking withErrors()",
                ((TimeBasedFileNamingAndTriggeringPolicyBase<?>) policy).isErrorFree());

        // Invoke the protected withErrors() method via reflection.
        Method withErrorsMethod = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredMethod("withErrors");
        withErrorsMethod.setAccessible(true);
        withErrorsMethod.invoke(policy);

        // After the call the flag must be false.
        assertFalse("errorFree should be false after invoking withErrors()",
                ((TimeBasedFileNamingAndTriggeringPolicyBase<?>) policy).isErrorFree());
    }
}
