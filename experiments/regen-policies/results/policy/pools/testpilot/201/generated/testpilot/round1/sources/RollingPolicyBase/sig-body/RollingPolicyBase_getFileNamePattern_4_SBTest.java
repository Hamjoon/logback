package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.RollingPolicyBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.CALLS_REAL_METHODS;

/**
 * Tests the {@code getFileNamePattern()} method of {@link RollingPolicyBase}.
 */
public class RollingPolicyBase_getFileNamePattern_4_SBTest {

    @Test
    public void testGetFileNamePattern() {
        // Create a mock of the abstract class that calls real methods for concrete implementations.
        RollingPolicyBase policy = Mockito.mock(RollingPolicyBase.class, CALLS_REAL_METHODS);

        // Define a sample file name pattern.
        String expectedPattern = "logs/app-%d{yyyy-MM-dd}.log";

        // Use the public setter to store the pattern.
        policy.setFileNamePattern(expectedPattern);

        // Retrieve the pattern via the method under test.
        String actualPattern = policy.getFileNamePattern();

        // Verify that the retrieved pattern matches what was set.
        assertEquals("The file name pattern returned by getFileNamePattern() should match the value set via setFileNamePattern().",
                     expectedPattern, actualPattern);
    }
}
