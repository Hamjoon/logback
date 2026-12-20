package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.RollingPolicyBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingPolicyBase_getParentsRawFileProperty_11_STest {

    // Minimal concrete implementation of the abstract RollingPolicyBase
    private static class DummyRollingPolicy extends RollingPolicyBase {
        @Override
        public void start() {
            // no-op for testing
        }

        @Override
        public void stop() {
            // no-op for testing
        }

        @Override
        public void rollover() {
            // no-op for testing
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
