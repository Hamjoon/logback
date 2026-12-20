package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_getElapsedPeriodsFileName_5_SBTest {

    /**
     * Minimal concrete subclass of {@link TimeBasedFileNamingAndTriggeringPolicyBase}
     * that provides no‑op implementations for the abstract methods.
     */
    private static class DummyPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        // The start/stop methods are already implemented in the superclass,
        // so we provide concrete (no‑op) implementations without @Override.
        public void start() {
            // no‑op
        }

        public void stop() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            return false;
        }

        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return null;
        }

        @Override
        public String getCurrentPeriodsFileName() {
            return null;
        }

        @Override
        public void rollover() {
            // no‑op
        }

        @Override
        public void setContext(Context context) {
            // no‑op
        }
    }

    @Test
    public void testGetElapsedPeriodsFileName() throws Exception {
        DummyPolicy policy = new DummyPolicy();

        // 1. By default the field should be null.
        assertNull("elapsedPeriodsFileName should be null before any assignment",
                policy.getElapsedPeriodsFileName());

        // 2. Use reflection to set the private field 'elapsedPeriodsFileName'.
        Field field = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("elapsedPeriodsFileName");
        field.setAccessible(true);
        String expected = "archived-2023-12-15.log";
        field.set(policy, expected);

        // 3. Verify that the getter returns the value we set.
        assertEquals("Getter should return the value assigned via reflection",
                expected, policy.getElapsedPeriodsFileName());
    }
}
