package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.InOrder;
import org.mockito.Mockito;

/**
 * Tests the {@link RollingFileAppender#rollover()} method.
 * The test verifies that the three internal steps are invoked
 * in the correct order: {@code closeOutputStream()},
 * {@code attemptRollover()} and {@code attemptOpenFile()}.
 */
public class RollingFileAppender_rollover_5_SBDTest {

    @Test
    public void testRollover() {
        // Create a spy so we can verify internal method calls without performing real I/O.
        RollingFileAppender<Object> appender = Mockito.spy(new RollingFileAppender<>());

        // Minimal configuration required for the appender to be started.
        appender.setContext(ContextUtil.getContext());
        appender.setFile("target/rollingfileappender-test.log");

        // Stub the three protected methods that would otherwise touch the file system.
        Mockito.doNothing().when(appender).closeOutputStream();
        Mockito.doNothing().when(appender).attemptRollover();
        Mockito.doNothing().when(appender).attemptOpenFile();

        // The appender must be started so that its internal lock is initialized.
        appender.start();

        // Invoke the method under test.
        appender.rollover();

        // Verify that the three steps were called exactly once and in the correct order.
        InOrder inOrder = Mockito.inOrder(appender);
        inOrder.verify(appender, Mockito.times(1)).closeOutputStream();
        inOrder.verify(appender, Mockito.times(1)).attemptRollover();
        inOrder.verify(appender, Mockito.times(1)).attemptOpenFile();

        // No other interactions should have occurred.
        Mockito.verifyNoMoreInteractions(appender);
    }
}
