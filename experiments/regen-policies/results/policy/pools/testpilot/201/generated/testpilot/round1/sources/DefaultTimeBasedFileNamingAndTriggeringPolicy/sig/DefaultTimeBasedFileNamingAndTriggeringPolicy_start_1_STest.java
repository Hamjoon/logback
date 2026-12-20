package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test for {@link DefaultTimeBasedFileNamingAndTriggeringPolicy#start()}.
 */
public class DefaultTimeBasedFileNamingAndTriggeringPolicy_start_1_STest {

    @Test
    public void testStart() {
        // Arrange: create a mock TimeBasedArchiveRemover and a policy that returns it
        final TimeBasedArchiveRemover mockRemover = Mockito.mock(TimeBasedArchiveRemover.class);
        DefaultTimeBasedFileNamingAndTriggeringPolicy policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy() {
            @Override
            protected TimeBasedArchiveRemover createArchiveRemover() {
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
        Mockito.verify(mockRemover, Mockito.times(1)).setFileNamePattern(Mockito.any());
        Mockito.verify(mockRemover, Mockito.times(1)).setContext(Mockito.any());
        Mockito.verify(mockRemover, Mockito.times(1)).start();
    }
}
