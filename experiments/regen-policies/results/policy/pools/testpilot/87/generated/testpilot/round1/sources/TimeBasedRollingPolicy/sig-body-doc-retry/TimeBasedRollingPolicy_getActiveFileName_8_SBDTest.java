package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicyBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_getActiveFileName_8_SBDTest {

    @Test
    public void testGetActiveFileName() throws Exception {
        // Create the policy instance
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // -----------------------------------------------------------------
        // 1) When the parent (appender) supplies an explicit file name,
        //    getActiveFileName() must return that name unchanged.
        // -----------------------------------------------------------------
        // The field that holds the parent's raw file property is private,
        // so we set it via reflection.
        Field parentFileField = TimeBasedRollingPolicy.class.getDeclaredField("parentsRawFileProperty");
        parentFileField.setAccessible(true);
        parentFileField.set(policy, "explicit.log");

        assertEquals("explicit.log", policy.getActiveFileName());

        // -----------------------------------------------------------------
        // 2) When the parent does NOT supply a file name (null), the policy
        //    must delegate to its TimeBasedFileNamingAndTriggeringPolicy
        //    and return the generated name for the current period.
        // -----------------------------------------------------------------
        // Reset the parent property to null
        parentFileField.set(policy, null);

        // Mock the naming/triggering policy to control the generated name
        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicyBase<Object> mockNamingPolicy =
                (TimeBasedFileNamingAndTriggeringPolicyBase<Object>) Mockito.mock(TimeBasedFileNamingAndTriggeringPolicyBase.class);
        Mockito.when(mockNamingPolicy.getCurrentPeriodsFileNameWithoutCompressionSuffix())
               .thenReturn("generated-2023-01-01.log");

        // Inject the mock into the private field of TimeBasedRollingPolicy
        Field namingField = TimeBasedRollingPolicy.class.getDeclaredField("timeBasedFileNamingAndTriggeringPolicy");
        namingField.setAccessible(true);
        namingField.set(policy, mockNamingPolicy);

        // Verify that the policy now returns the name supplied by the mock
        assertEquals("generated-2023-01-01.log", policy.getActiveFileName());
    }
}
