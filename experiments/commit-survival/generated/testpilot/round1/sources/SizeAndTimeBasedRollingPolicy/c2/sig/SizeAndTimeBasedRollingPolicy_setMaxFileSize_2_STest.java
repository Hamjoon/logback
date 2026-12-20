package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy;
import ch.qos.logback.core.rolling.SizeAndTimeBasedFNATP;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SizeAndTimeBasedRollingPolicy_setMaxFileSize_2_STest {

    @Test
    public void testSetMaxFileSize() {
        // Create the rolling policy instance (type parameter is irrelevant for this test)
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();

        // Mock the triggering policy that the rolling policy delegates to
        @SuppressWarnings("unchecked")
        SizeAndTimeBasedFNATP<Object> mockTriggeringPolicy = mock(SizeAndTimeBasedFNATP.class);

        // Wire the mock into the rolling policy
        policy.setTimeBasedFileNamingAndTriggeringPolicy(mockTriggeringPolicy);

        // Define a FileSize to use for the test
        FileSize testSize = FileSize.valueOf("10MB");

        // Invoke the method under test
        policy.setMaxFileSize(testSize);

        // Verify that the rolling policy stored the value correctly
        assertEquals("Rolling policy should return the size that was set", testSize, policy.getMaxFileSize());

        // Verify that the triggering policy received the same value
        verify(mockTriggeringPolicy, times(1)).setMaxFileSize(testSize);
    }
}
