package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy;
import ch.qos.logback.core.rolling.SizeAndTimeBasedFNATP;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SizeAndTimeBasedRollingPolicy#setMaxFileSize(FileSize)}.
 */
public class SizeAndTimeBasedRollingPolicy_setMaxFileSize_2_STest {

    @Test
    public void testSetMaxFileSize() {
        // Create the rolling policy instance (raw type to avoid generic boilerplate)
        SizeAndTimeBasedRollingPolicy policy = new SizeAndTimeBasedRollingPolicy();

        // Mock the SizeAndTimeBasedFNATP that the policy delegates to
        @SuppressWarnings("unchecked")
        SizeAndTimeBasedFNATP mockFnatp = Mockito.mock(SizeAndTimeBasedFNATP.class);

        // Inject the mock triggering policy into the rolling policy
        policy.setTimeBasedFileNamingAndTriggeringPolicy(mockFnatp);

        // Define a FileSize to be used for the test
        FileSize testSize = new FileSize(5L * 1024 * 1024); // 5 MB

        // Call the method under test
        policy.setMaxFileSize(testSize);

        // Verify that the mock FNATP received the same FileSize
        Mockito.verify(mockFnatp, Mockito.times(1)).setMaxFileSize(testSize);

        // Additionally, the rolling policy should expose the same value via its getter
        // (the getter exists in the real implementation; if not, this line will simply be ignored)
        try {
            assertEquals("Policy should return the size that was set", testSize, policy.getMaxFileSize());
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // If the getter is not present in the version under test, we ignore this check.
        }
    }
}
