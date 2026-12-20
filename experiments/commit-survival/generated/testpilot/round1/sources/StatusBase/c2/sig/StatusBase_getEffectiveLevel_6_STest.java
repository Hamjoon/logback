package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getEffectiveLevel_6_STest {

    /**
     * Minimal concrete implementation of {@link StatusBase} required for testing.
     */
    private static class TestStatus extends StatusBase {
        private final String message;

        TestStatus(String message) {
            this.message = message;
        }

        @Override
        public String getMessage() {
            return message;
        }

        @Override
        public Throwable getThrowable() {
            return null;
        }

        @Override
        public long getTimestamp() {
            return System.currentTimeMillis();
        }

        @Override
        public String getOrigin() {
            return "test-origin";
        }
    }

    @Test
    public void testGetEffectiveLevel() {
        // ----- scenario 1: no parent, effective level equals its own level -----
        TestStatus solo = new TestStatus("solo");
        solo.setLevel(7);
        assertEquals("Effective level without a parent should be its own level",
                7, solo.getEffectiveLevel());

        // ----- scenario 2: with a parent, effective level is inherited from the parent -----
        TestStatus parent = new TestStatus("parent");
        parent.setLevel(5);               // parent level = 5
        TestStatus child = new TestStatus("child");
        child.setLevel(2);                // child own level = 2 (should be ignored)
        child.setParent(parent);          // establish parent relationship

        // first call should compute and cache the effective level from the parent
        int firstEffective = child.getEffectiveLevel();
        assertEquals("Effective level should be inherited from parent", 5, firstEffective);

        // ----- scenario 3: cached value does not change after parent level is modified -----
        parent.setLevel(9);               // change parent level after caching
        int secondEffective = child.getEffectiveLevel();
        assertEquals("Effective level should remain cached after parent change", 5, secondEffective);
    }
}
