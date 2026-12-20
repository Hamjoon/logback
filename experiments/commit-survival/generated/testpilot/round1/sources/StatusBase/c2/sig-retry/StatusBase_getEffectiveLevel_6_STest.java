package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Fixed test for {@link StatusBase#getEffectiveLevel()}.
 *
 * The original test failed because {@link StatusBase} does not provide a no‑arg
 * constructor nor a {@code setLevel(...)} method.  This version supplies a
 * minimal concrete subclass that forwards the required constructor arguments
 * to {@link StatusBase} and adds a simple {@code setLevel} helper used only for
 * the test scenario.
 */
public class StatusBase_getEffectiveLevel_6_STest {

    /**
     * Minimal concrete implementation of {@link StatusBase} required for testing.
     */
    private static class TestStatus extends StatusBase {

        /** Allows the test to change the level after construction. */
        public void setLevel(int level) {
            // {@code level} is a protected field in {@link StatusBase}
            this.level = level;
            // reset the cached effective level so that a subsequent call will
            // recompute it if needed (mirrors the behaviour of the real API).
            this.effectiveLevel = 0;
            this.effectiveLevelComputed = false;
        }

        TestStatus(int level, String message) {
            // The third argument is the origin object; we use a simple string.
            super(level, message, "test-origin");
        }

        @Override
        public Throwable getThrowable() {
            return null;
        }

        @Override
        public long getTimestamp() {
            return System.currentTimeMillis();
        }
    }

    @Test
    public void testGetEffectiveLevel() {
        // ----- scenario 1: no parent, effective level equals its own level -----
        TestStatus solo = new TestStatus(7, "solo");
        assertEquals("Effective level without a parent should be its own level",
                7, solo.getEffectiveLevel());

        // ----- scenario 2: with a parent, effective level is inherited from the parent -----
        TestStatus parent = new TestStatus(5, "parent");   // parent level = 5
        TestStatus child  = new TestStatus(2, "child");    // child own level = 2 (should be ignored)
        child.setParent(parent);                           // establish parent relationship

        // first call should compute and cache the effective level from the parent
        int firstEffective = child.getEffectiveLevel();
        assertEquals("Effective level should be inherited from parent", 5, firstEffective);

        // ----- scenario 3: cached value does not change after parent level is modified -----
        parent.setLevel(9);               // change parent level after caching
        int secondEffective = child.getEffectiveLevel();
        assertEquals("Effective level should remain cached after parent change", 5, secondEffective);
    }
}
