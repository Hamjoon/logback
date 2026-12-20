package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.RollingPolicyBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link RollingPolicyBase#getParentsRawFileProperty()}.
 */
public class RollingPolicyBase_getParentsRawFileProperty_10_STest {

    /**
     * A minimal concrete implementation of {@link RollingPolicyBase} so that we can
     * instantiate it and exercise the getter/setter for the {@code parentsRawFileProperty}
     * field.
     */
    private static class DummyRollingPolicy extends RollingPolicyBase<Object> {
        // The abstract methods of RollingPolicyBase are not needed for this test,
        // so we provide no‑op implementations.
        @Override
        public void start() { /* no‑op */ }

        @Override
        public void stop() { /* no‑op */ }

        @Override
        public void rollover() { /* no‑op */ }
    }

    @Test
    public void testGetParentsRawFileProperty() {
        DummyRollingPolicy policy = new DummyRollingPolicy();

        // By default the property should be null.
        assertNull("Default parentsRawFileProperty should be null", policy.getParentsRawFileProperty());

        // Set a non‑null value and verify the getter returns the same value.
        String expected = "logFile.raw";
        policy.setParentsRawFileProperty(expected);
        assertEquals("Getter should return the value set via setter", expected,
                policy.getParentsRawFileProperty());

        // Setting the property to null should reset it to null.
        policy.setParentsRawFileProperty(null);
        assertNull("Getter should return null after resetting the property", policy.getParentsRawFileProperty());
    }
}
