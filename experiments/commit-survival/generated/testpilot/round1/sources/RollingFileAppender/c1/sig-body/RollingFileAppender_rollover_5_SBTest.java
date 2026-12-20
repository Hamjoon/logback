package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import static org.junit.Assert.*;

public class RollingFileAppender_rollover_5_SBTest {

    @Test
    public void testRollover() {
        // Record the order in which the protected methods are invoked.
        List<String> callOrder = new ArrayList<>();

        // Create a concrete instance that overrides the three protected hooks.
        RollingFileAppender<Object> appender = new RollingFileAppender<Object>() {
            @Override
            protected void closeOutputStream() {
                callOrder.add("closeOutputStream");
            }

            @Override
            protected void attemptRollover() {
                callOrder.add("attemptRollover");
            }

            @Override
            protected void attemptOpenFile() {
                callOrder.add("attemptOpenFile");
            }
        };

        // Provide a minimal context so that the appender does not hit NPEs.
        appender.setContext(new ContextBase());

        // Invoke the method under test.
        appender.rollover();

        // Verify that the three hooks were called exactly once and in the correct order.
        assertEquals(
                Arrays.asList("closeOutputStream", "attemptRollover", "attemptOpenFile"),
                callOrder
        );
    }
}
