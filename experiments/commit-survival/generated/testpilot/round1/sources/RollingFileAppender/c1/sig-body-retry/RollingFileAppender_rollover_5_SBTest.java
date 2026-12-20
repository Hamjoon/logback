package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.RollingPolicyBase;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * Verifies that {@link RollingFileAppender#rollover()} invokes the three
 * internal steps in the correct order:
 *
 * 1. {@code closeOutputStream()}
 * 2. {@code RollingPolicy#rollover()}
 * 3. {@code openFile(String)}
 *
 * The test creates a concrete subclass of {@code RollingFileAppender} that
 * overrides the two protected hook methods and supplies a tiny {@code RollingPolicy}
 * implementation that records its invocation.
 */
public class RollingFileAppender_rollover_5_SBTest {

    @Test
    public void testRollover() {
        // Record the order in which the protected methods and the rolling policy are invoked.
        List<String> callOrder = new ArrayList<>();

        // -----------------------------------------------------------------
        // 1) Subclass RollingFileAppender to intercept the two protected hooks.
        // -----------------------------------------------------------------
        RollingFileAppender<Object> appender = new RollingFileAppender<Object>() {
            @Override
            protected void closeOutputStream() {
                callOrder.add("closeOutputStream");
                // delegate to the original implementation to keep behaviour unchanged
                super.closeOutputStream();
            }

            @Override
            protected void openFile(String fileName) {
                callOrder.add("openFile");
                // delegate to the original implementation (FileAppender) to avoid NPEs
                super.openFile(fileName);
            }
        };

        // -----------------------------------------------------------------
        // 2) Provide a minimal context so that the appender and policy do not
        //    encounter NullPointerExceptions.
        // -----------------------------------------------------------------
        appender.setContext(new ContextBase());

        // -----------------------------------------------------------------
        // 3) Install a tiny RollingPolicy that only records its invocation.
        // -----------------------------------------------------------------
        RollingPolicy policy = new RollingPolicyBase() {
            @Override
            public void rollover() {
                callOrder.add("rollover");
            }
        };
        policy.setContext(appender.getContext());
        appender.setRollingPolicy(policy);

        // -----------------------------------------------------------------
        // 4) Set a non‑null file name so that openFile(String) will be called.
        // -----------------------------------------------------------------
        appender.setFile("dummy.log");

        // -----------------------------------------------------------------
        // 5) Execute the method under test.
        // -----------------------------------------------------------------
        appender.rollover();

        // -----------------------------------------------------------------
        // 6) Verify the exact order of the three steps.
        // -----------------------------------------------------------------
        assertEquals(
                Arrays.asList("closeOutputStream", "rollover", "openFile"),
                callOrder
        );
    }
}
