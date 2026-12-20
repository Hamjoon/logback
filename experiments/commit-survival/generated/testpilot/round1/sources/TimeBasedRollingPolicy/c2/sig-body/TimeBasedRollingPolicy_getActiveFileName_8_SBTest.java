package ch.qos.logback.core.rolling;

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
        // Mock the naming & triggering policy that supplies the fallback file name.
        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicy<Object> namingPolicy =
                Mockito.mock(TimeBasedFileNamingAndTriggeringPolicy.class);
        Mockito.when(namingPolicy.getCurrentPeriodsFileNameWithoutCompressionSuffix())
               .thenReturn("fallback.log");

        // Spy on the policy so we can stub getParentsRawFileProperty().
        TimeBasedRollingPolicy<Object> policy = Mockito.spy(new TimeBasedRollingPolicy<>());
        // Inject the mocked naming policy.
        policy.setTimeBasedFileNamingAndTriggeringPolicy(namingPolicy);

        // -----------------------------------------------------------------
        // Scenario 1: a parent raw‑file property is present – it should be
        // returned directly, bypassing the naming policy.
        // -----------------------------------------------------------------
        Mockito.doReturn("parentFile.log").when(policy).getParentsRawFileProperty();
        assertEquals("parentFile.log", policy.getActiveFileName());

        // -----------------------------------------------------------------
        // Scenario 2: no parent raw‑file property – the policy must fall back
        // to the naming policy's current period file name.
        // -----------------------------------------------------------------
        Mockito.doReturn(null).when(policy).getParentsRawFileProperty();
        assertEquals("fallback.log", policy.getActiveFileName());

        // Verify that the naming policy was consulted exactly once in the
        // second scenario.
        Mockito.verify(namingPolicy, Mockito.times(1))
               .getCurrentPeriodsFileNameWithoutCompressionSuffix();
    }
}
