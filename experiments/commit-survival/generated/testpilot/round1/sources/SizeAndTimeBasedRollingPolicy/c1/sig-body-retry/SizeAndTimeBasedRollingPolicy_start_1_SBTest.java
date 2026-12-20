package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import static org.junit.Assert.*;

public class SizeAndTimeBasedRollingPolicy_start_1_SBTest {

    /**
     * Verifies the behaviour of {@link SizeAndTimeBasedRollingPolicy#start()}:
     * <ul>
     *   <li>When {@code maxFileSize} is not set the policy must not start and must log an error.</li>
     *   <li>When {@code maxFileSize} is set and {@code totalSizeCap} is large enough the policy must start,
     *       initialise a {@link SizeAndTimeBasedFNATP} and report no error.</li>
     * </ul>
     */
    @Test
    public void testStart() {
        // -----------------------------------------------------------------
        // 1) Error path – maxFileSize is missing
        // -----------------------------------------------------------------
        TestPolicy<Object> missingSizePolicy = new TestPolicy<>();
        Context ctx = new ContextBase();
        missingSizePolicy.setContext(ctx);
        // a valid file name pattern is required for the parent start() to succeed
        missingSizePolicy.setFileNamePattern("test-%d{yyyy-MM-dd}.%i.log");
        // totalSizeCap is optional for this branch, but we set it to avoid NPEs
        missingSizePolicy.setTotalSizeCap(FileSize.valueOf("100MB"));
        // attach a minimal parent FileAppender so that the policy can safely query it
        FileAppender<Object> parentAppender1 = new FileAppender<>();
        parentAppender1.setContext(ctx);
        parentAppender1.setFile("dummy.log");
        parentAppender1.start();
        missingSizePolicy.setParent(parentAppender1);

        missingSizePolicy.start();

        // Policy must not be started and must have recorded the expected error message
        assertFalse("Policy should not be started when maxFileSize is null", missingSizePolicy.isStarted());
        assertNotNull("Error message should be recorded", missingSizePolicy.errorMessage);
        assertTrue("Error message should mention maxFileSize",
                missingSizePolicy.errorMessage.contains("maxFileSize property is mandatory"));

        // -----------------------------------------------------------------
        // 2) Successful path – maxFileSize is set and totalSizeCap is sufficient
        // -----------------------------------------------------------------
        TestPolicy<Object> okPolicy = new TestPolicy<>();
        okPolicy.setContext(ctx);
        okPolicy.setFileNamePattern("test-%d{yyyy-MM-dd}.%i.log");
        okPolicy.setMaxFileSize(FileSize.valueOf("10MB"));
        okPolicy.setTotalSizeCap(FileSize.valueOf("100MB"));
        // attach a parent appender for the same reason as above
        FileAppender<Object> parentAppender2 = new FileAppender<>();
        parentAppender2.setContext(ctx);
        parentAppender2.setFile("dummy.log");
        parentAppender2.start();
        okPolicy.setParent(parentAppender2);

        okPolicy.start();

        // Policy must be started, no error must have been recorded and the
        // triggering policy must be an instance of SizeAndTimeBasedFNATP
        assertTrue("Policy should be started when configuration is valid", okPolicy.isStarted());
        assertNull("No error should be recorded for a valid configuration", okPolicy.errorMessage);
        assertNotNull("timeBasedFileNamingAndTriggeringPolicy must be set", okPolicy.getTimeBasedFileNamingAndTriggeringPolicy());
        assertTrue("Triggering policy should be a SizeAndTimeBasedFNATP",
                okPolicy.getTimeBasedFileNamingAndTriggeringPolicy() instanceof SizeAndTimeBasedFNATP);
    }

    /**
     * Small test‑specific subclass that captures calls to {@code addError}.
     */
    private static class TestPolicy<E> extends SizeAndTimeBasedRollingPolicy<E> {
        String errorMessage;

        @Override
        public void addError(String msg) {
            this.errorMessage = msg;
            super.addError(msg);
        }
    }
}
