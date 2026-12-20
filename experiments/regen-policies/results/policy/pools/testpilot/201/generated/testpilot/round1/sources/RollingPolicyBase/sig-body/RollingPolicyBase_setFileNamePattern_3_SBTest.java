package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.RollingPolicyBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingPolicyBase_setFileNamePattern_3_SBTest {

    /**
     * Minimal concrete implementation of {@link RollingPolicyBase} so that we can
     * instantiate it and invoke the protected {@code fileNamePatternStr} field.
     */
    private static class DummyRollingPolicy extends RollingPolicyBase {
        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return false;
        }

        @Override
        public void rollover() {
            // no‑op
        }

        @Override
        public String getActiveFileName() {
            return null;
        }
    }

    @Test
    public void testSetFileNamePattern() throws Exception {
        DummyRollingPolicy policy = new DummyRollingPolicy();

        // first, set a non‑null pattern and verify the internal field is updated
        String pattern = "logs/app-%d{yyyy-MM-dd}.log.gz";
        policy.setFileNamePattern(pattern);

        java.lang.reflect.Field field = RollingPolicyBase.class
                .getDeclaredField("fileNamePatternStr");
        field.setAccessible(true);
        assertEquals("The fileNamePatternStr field should contain the pattern we set",
                pattern, field.get(policy));

        // second, set a null pattern and verify the field becomes null
        policy.setFileNamePattern(null);
        assertNull("The fileNamePatternStr field should be null after setting null",
                field.get(policy));
    }
}
