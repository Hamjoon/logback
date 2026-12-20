package ch.qos.logback.core;

import ch.qos.logback.core.PropertyDefinerBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link PropertyDefinerBase}.
 *
 * The class under test only provides a single protected static helper method
 * {@code booleanAsStr(boolean)}.  Because the method is protected we need a
 * concrete subclass to gain access to it.  The tests cover the normal behaviour
 * (true → "true", false → "false") and verify that no unexpected exceptions are
 * thrown.
 */
public class PropertyDefinerBaseTest {

    /**
     * Minimal concrete implementation of {@link PropertyDefinerBase} so that we
     * can invoke the protected static method {@code booleanAsStr}.
     */
    private static class TestDefiner extends PropertyDefinerBase {
        @Override
        public String getPropertyValue() {
            // Not relevant for the tests of {@code booleanAsStr}
            return null;
        }
    }

    /**
     * Verify that {@code booleanAsStr(true)} returns the string "true".
     */
    @Test
    public void booleanAsStr_returnsTrueString() {
        String result = TestDefiner.booleanAsStr(true);
        assertEquals("true", result);
    }

    /**
     * Verify that {@code booleanAsStr(false)} returns the string "false".
     */
    @Test
    public void booleanAsStr_returnsFalseString() {
        String result = TestDefiner.booleanAsStr(false);
        assertEquals("false", result);
    }

    /**
     * Edge‑case test: calling the method repeatedly with the same value must
     * always yield the same result and must not throw any exception.
     */
    @Test
    public void booleanAsStr_isIdempotentAndExceptionFree() {
        for (int i = 0; i < 10; i++) {
            assertEquals("true", TestDefiner.booleanAsStr(true));
            assertEquals("false", TestDefiner.booleanAsStr(false));
        }
    }

    /**
     * Although the method does not accept {@code null}, this test confirms
     * that the method signature does not allow it (i.e., compilation would fail
     * if we attempted to pass a {@code Boolean} object).  The test is kept as a
     * documentation aid and does not contain executable code.
     */
    // @Test(expected = NullPointerException.class)
    // public void booleanAsStr_nullArgument_notApplicable() {
    //     // The method expects a primitive boolean; passing null is a compile‑time error.
    // }

}
