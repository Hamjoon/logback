package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_isErrorFree_13_STest {

    /**
     * Verifies the behaviour of the protected {@code isErrorFree()} method.
     * <p>
     * The method simply returns the value of the internal {@code errorFree} flag.
     * By default the flag is {@code true}. The test flips the flag to {@code false}
     * via reflection and checks that the method reflects the change.
     */
    @Test
    public void testIsErrorFree() throws Exception {
        // Create a real‑method mock of the abstract base class.
        // CALLS_REAL_METHODS makes non‑abstract methods (including isErrorFree) execute the real code.
        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicyBase<Object> policy =
                (TimeBasedFileNamingAndTriggeringPolicyBase<Object>)
                        Mockito.mock(TimeBasedFileNamingAndTriggeringPolicyBase.class, Mockito.CALLS_REAL_METHODS);

        // 1. By default the policy should be error‑free.
        assertTrue("Policy should be error‑free after construction", policy.isErrorFree());

        // 2. Use reflection to set the internal flag to false.
        // The field name in the Logback source is 'errorFree'.
        Field errorFreeField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("errorFree");
        errorFreeField.setAccessible(true);
        errorFreeField.set(policy, Boolean.FALSE);

        // 3. Now isErrorFree() must report false.
        assertFalse("Policy should report not error‑free after flag manipulation", policy.isErrorFree());
    }
}
