package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertTrue;

/**
 * Tests the {@link RollingFileAppender#rollover()} method.
 * The test verifies that the appender correctly delegates the rollover
 * operation to the configured {@link RollingPolicy}.
 */
public class RollingFileAppender_rollover_5_SDTest {

    @Test
    public void testRollover() {
        // -----------------------------------------------------------------
        // Arrange – create a RollingFileAppender and a mock RollingPolicy
        // -----------------------------------------------------------------
        ContextBase context = new ContextBase();
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        appender.setContext(context);
        // a dummy file name – the actual file is never touched in this test
        appender.setFile("target/test.log");

        RollingPolicy mockPolicy = Mockito.mock(RollingPolicy.class);
        // the appender may query the active file name during start()
        Mockito.when(mockPolicy.getActiveFileName()).thenReturn("target/test.log");
        // make the mock behave like a started policy
        Mockito.when(mockPolicy.isStarted()).thenReturn(true);
        Mockito.doNothing().when(mockPolicy).start();

        // inject the mock policy
        appender.setRollingPolicy(mockPolicy);

        // -----------------------------------------------------------------
        // Act – start the appender (which also starts the policy) and invoke rollover
        // -----------------------------------------------------------------
        appender.start();
        appender.rollover();

        // -----------------------------------------------------------------
        // Assert – the mock policy's rollover() method must have been called exactly once
        // -----------------------------------------------------------------
        Mockito.verify(mockPolicy, Mockito.times(1)).rollover();

        // The appender should still be in the started state after a successful rollover
        assertTrue(appender.isStarted());
    }
}
