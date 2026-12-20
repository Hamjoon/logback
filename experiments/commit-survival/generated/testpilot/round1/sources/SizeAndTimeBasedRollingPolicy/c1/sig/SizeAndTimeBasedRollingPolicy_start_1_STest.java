package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy;
import ch.qos.logback.core.rolling.SizeAndTimeBasedFNATP;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class SizeAndTimeBasedRollingPolicy_start_1_STest {

    @Test
    public void testStart() {
        // Arrange: create a mock Context and configure the rolling policy
        Context mockContext = mock(Context.class);
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();
        policy.setContext(mockContext);
        policy.setFileNamePattern("test-%d{yyyy-MM-dd}.%i.log");
        FileSize maxSize = FileSize.valueOf("10MB");
        policy.setMaxFileSize(maxSize);

        // Mock the SizeAndTimeBasedFNATP that the policy delegates to
        @SuppressWarnings("unchecked")
        SizeAndTimeBasedFNATP<Object> mockTrigger = mock(SizeAndTimeBasedFNATP.class);
        policy.setTimeBasedFileNamingAndTriggeringPolicy(mockTrigger);

        // Act: start the policy
        policy.start();

        // Assert: the policy should be started and the trigger should have been configured
        assertTrue("Policy should be started", policy.isStarted());
        verify(mockTrigger, times(1)).setMaxFileSize(eq(maxSize));
        verify(mockTrigger, times(1)).start();
    }
}
