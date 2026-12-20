package ch.qos.logback.core.rolling;

import org.junit.Test;
import static org.junit.Assert.*;

public class RollingPolicyBase_getParentsRawFileProperty_11_STest {

    /**
     * Minimal concrete implementation of the abstract {@link RollingPolicyBase}.
     * It implements the missing abstract method {@code getActiveFileName()} and
     * provides a public wrapper for setting the {@code parentsRawFileProperty}
     * field (the original setter may be absent in the version under test).
     */
    private static class DummyRollingPolicy extends RollingPolicyBase {
        @Override
        public void start() {
            // no‑op for testing
        }

        @Override
        public void stop() {
            // no‑op for testing
        }

        @Override
        public void rollover() {
            // no‑op for testing
        }

        @Override
        public String getActiveFileName() {
            // not needed for this test
            return null;
        }

        /**
         * Public helper that sets the {@code parentsRawFileProperty} value.
         * It first tries to invoke the superclass setter (if it exists);
         * otherwise it falls back to direct field access via reflection.
         */
        public void setParentsRawFileProperty(String value) {
            try {
                // try the conventional public setter
                java.lang.reflect.Method setter =
                        RollingPolicyBase.class.getMethod("setParentsRawFileProperty", String.class);
                setter.invoke(this, value);
            } catch (NoSuchMethodException e) {
                // setter not present – set the protected field directly
                try {
                    java.lang.reflect.Field field =
                            RollingPolicyBase.class.getDeclaredField("parentsRawFileProperty");
                    field.setAccessible(true);
                    field.set(this, value);
                } catch (Exception ex) {
                    throw new RuntimeException("Unable to set parentsRawFileProperty", ex);
                }
            } catch (Exception e) {
                throw new RuntimeException("Failed to invoke setParentsRawFileProperty", e);
            }
        }
    }

    @Test
    public void testGetParentsRawFileProperty() {
        DummyRollingPolicy policy = new DummyRollingPolicy();

        // Verify the default value defined in RollingPolicyBase
        assertEquals("FILE", policy.getParentsRawFileProperty());

        // Change the property and verify the getter reflects the new value
        policy.setParentsRawFileProperty("CUSTOM_PROP");
        assertEquals("CUSTOM_PROP", policy.getParentsRawFileProperty());
    }
}
