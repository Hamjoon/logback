package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link DefaultTimeBasedFileNamingAndTriggeringPolicy#start()}.
 */
public class DefaultTimeBasedFileNamingAndTriggeringPolicy_start_1_STest {

    @Test
    public void testStart() {
        // Arrange: create a mock TimeBasedArchiveRemover and a policy that returns it
        @SuppressWarnings("unchecked")
        final TimeBasedArchiveRemover<Object> mockRemover =
                (TimeBasedArchiveRemover<Object>) Mockito.mock(TimeBasedArchiveRemover.class);

        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy =
                new DefaultTimeBasedFileNamingAndTriggeringPolicy<Object>() {
                    @Override
                    protected TimeBasedArchiveRemover<Object> createArchiveRemover() {
                        return mockRemover;
                    }
                };

        // Provide a minimal context required by the policy
        policy.setContext(new ContextBase());

        // Set a valid file name pattern – this is the prerequisite for a successful start
        policy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");

        // Act: invoke start()
        policy.start();

        // Assert: the policy should be marked as started
        assertTrue("Policy should be started", policy.isStarted());

        // Verify that the archive remover was configured and started exactly once
        Mockito.verify(mockRemover, Mockito.times(1)).setFileNamePattern(Mockito.anyString());
        Mockito.verify(mockRemover, Mockito.times(1)).setContext(Mockito.any());
        Mockito.verify(mockRemover, Mockito.times(1)).start();
    }
}
