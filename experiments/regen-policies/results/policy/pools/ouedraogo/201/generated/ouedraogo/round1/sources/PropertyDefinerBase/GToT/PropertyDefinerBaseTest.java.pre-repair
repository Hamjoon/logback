package ch.qos.logback.core;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.PropertyDefiner;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link PropertyDefinerBase}.
 *
 * The class under test contains only one static helper method
 * {@code booleanAsStr(boolean)} and is an abstract base class that
 * implements {@link PropertyDefiner}.  The tests therefore:
 *
 * <ul>
 *   <li>verify the normal behaviour of {@code booleanAsStr}</li>
 *   <li>exercise the method via a concrete subclass (required because the
 *       class is abstract)</li>
 *   <li>exercise a few inherited {@link ContextAwareBase} methods to make
 *       sure the subclass can be instantiated without side‑effects.</li>
 *   <li>cover edge‑case / error scenarios (there are none for a primitive
 *       boolean, but we still confirm that the method never throws).</li>
 * </ul>
 */
public class PropertyDefinerBaseTest {

    /**
     * Minimal concrete implementation of {@link PropertyDefinerBase}
     * required for instantiation in tests.
     */
    private static class DummyPropertyDefiner extends PropertyDefinerBase {
        @Override
        public String getPropertyValue() {
            // simple deterministic value – not used by the tests that focus on booleanAsStr
            return "dummy";
        }
    }

    /**
     * Verify that {@code booleanAsStr(true)} returns the string
     * representation of {@link Boolean#TRUE}.
     */
    @Test
    public void booleanAsStr_whenTrue_returnsTrueString() {
        String result = PropertyDefinerBase.booleanAsStr(true);
        assertEquals("true", result);
        // also compare with Boolean.TRUE.toString() to guarantee exact match
        assertEquals(Boolean.TRUE.toString(), result);
    }

    /**
     * Verify that {@code booleanAsStr(false)} returns the string
     * representation of {@link Boolean#FALSE}.
     */
    @Test
    public void booleanAsStr_whenFalse_returnsFalseString() {
        String result = PropertyDefinerBase.booleanAsStr(false);
        assertEquals("false", result);
        assertEquals(Boolean.FALSE.toString(), result);
    }

    /**
     * Edge‑case test: the method must never throw an exception for any
     * boolean value.  This test calls the method twice with both possible
     * inputs and asserts that no exception propagates.
     */
    @Test
    public void booleanAsStr_neverThrowsException() {
        // true
        PropertyDefinerBase.booleanAsStr(true);
        // false
        PropertyDefinerBase.booleanAsStr(false);
        // If we reach this point, no exception was thrown.
    }

    /**
     * Ensure that a concrete subclass can be instantiated and that the
     * inherited {@link ContextAwareBase} contract works (setting and
     * retrieving a {@link Context}).  The test does not depend on the
     * actual implementation of {@code Context}; using {@code null} is
     * sufficient to verify that no NPE is thrown by the base class.
     */
    @Test
    public void subclassInstantiation_andContextAwareMethods_work() {
        DummyPropertyDefiner definer = new DummyPropertyDefiner();

        // setContext should accept null without throwing
        definer.setContext(null);
        // getContext should return the same null value
        assertNull(definer.getContext());

        // getPropertyValue is implemented by the dummy subclass
        assertEquals("dummy", definer.getPropertyValue());

        // The inherited status‑adding methods should not throw.
        definer.addInfo("info message");
        definer.addWarn("warn message");
        definer.addError("error message");
    }
}
