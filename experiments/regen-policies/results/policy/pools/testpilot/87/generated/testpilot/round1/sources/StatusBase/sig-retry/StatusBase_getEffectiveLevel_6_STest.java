package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getEffectiveLevel_6_STest {

    /**
     * Simple concrete implementation of {@link StatusBase} that exposes a
     * {@code setLevel} method (the original class does not provide a public
     * setter) and forwards the required constructor arguments.
     */
    private static class TestStatus extends StatusBase {

        TestStatus(int level) {
            super(level, "dummy message", null);
        }

        /** Allows the test to change the underlying level after construction. */
        void setLevel(int level) {
            this.level = level;
        }
    }

    @Test
    public void testGetEffectiveLevel() {
        // 1) When effectiveLevel is not set, getEffectiveLevel should return the current level
        TestStatus status = new TestStatus(Status.WARN); // WARN = 1
        assertEquals("Effective level should equal the set level when not overridden",
                Status.WARN, status.getEffectiveLevel());

        // 2) After explicitly setting an effective level, getEffectiveLevel must return that value
        status.setEffectiveLevel(Status.ERROR); // ERROR = 2
        assertEquals("Effective level should reflect the explicitly set effective level",
                Status.ERROR, status.getEffectiveLevel());

        // 3) Changing the underlying level should no longer affect the effective level
        status.setLevel(Status.INFO); // INFO = 0
        assertEquals("Effective level should remain the overridden value even after base level changes",
                Status.ERROR, status.getEffectiveLevel());
    }
}
