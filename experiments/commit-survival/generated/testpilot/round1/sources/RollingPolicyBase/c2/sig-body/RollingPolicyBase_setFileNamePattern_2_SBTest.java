package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.RollingPolicyBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

public class RollingPolicyBase_setFileNamePattern_2_SBTest {

    @Test
    public void testSetFileNamePattern() throws Exception {
        // Create a real‑method mock of the abstract RollingPolicyBase
        @SuppressWarnings("unchecked")
        RollingPolicyBase<Object> policy = Mockito.mock(RollingPolicyBase.class, Mockito.CALLS_REAL_METHODS);

        // Define a file name pattern and invoke the method under test
        String pattern = "logs/app-%d{yyyy-MM-dd}.%i.log.gz";
        policy.setFileNamePattern(pattern);

        // Use reflection to read the protected field that stores the pattern
        Field field = RollingPolicyBase.class.getDeclaredField("fileNamePatternStr");
        field.setAccessible(true);
        String storedPattern = (String) field.get(policy);

        // Verify that the internal state matches the supplied pattern
        assertEquals("The fileNamePatternStr field should be set to the supplied pattern",
                     pattern, storedPattern);
    }
}
