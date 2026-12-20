package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link TimeBasedRollingPolicy#getActiveFileName()}.
 */
public class TimeBasedRollingPolicy_getActiveFileName_8_SBTest {

    @Test
    public void testGetActiveFileName() {
        // ----- arrange -------------------------------------------------------
        // Create a real instance and spy it so we can stub the protected method.
        TimeBasedRollingPolicy<Object> realPolicy = new TimeBasedRollingPolicy<>();
        TimeBasedRollingPolicy<Object> policy = Mockito.spy(realPolicy);

        // Mock the naming & triggering policy that supplies the fallback file name.
        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicy<Object> namingPolicy =
                Mockito.mock(TimeBasedFileNamingAndTriggeringPolicy.class);
        Mockito.when(namingPolicy.getCurrentPeriodsFileNameWithoutCompressionSuffix())
               .thenReturn("currentFile.log");

        // Inject the mock naming policy into the spied rolling policy.
        policy.setTimeBasedFileNamingAndTriggeringPolicy(namingPolicy);

        // Stub getParentsRawFileProperty(): first call returns a non‑null value,
        // second call returns null to force the fallback path.
        Mockito.doReturn("parentFile.log")
               .doReturn(null)
               .when(policy).getParentsRawFileProperty();

        // ----- act & assert ---------------------------------------------------
        // First invocation should return the value from getParentsRawFileProperty().
        String firstResult = policy.getActiveFileName();
        assertEquals("parentFile.log", firstResult);

        // Second invocation should fall back to the naming policy's file name.
        String secondResult = policy.getActiveFileName();
        assertEquals("currentFile.log", secondResult);
    }
}
