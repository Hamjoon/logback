package ch.qos.logback.core;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * JUnit 4 test cases for {@link PropertyDefinerBase}.
 *
 * The class under test contains only one protected static utility method
 * {@code booleanAsStr(boolean)}.  The tests verify its normal behaviour,
 * its determinism, and that it returns exactly the same String instances
 * as {@link Boolean#TRUE} and {@link Boolean#FALSE}.
 *
 * In addition a minimal concrete subclass of {@link PropertyDefinerBase}
 * is created to demonstrate that the protected static method can be
 * accessed from a subclass (which is a typical way a user of the library
 * would reach it) and that the abstract {@link PropertyDefiner#getPropertyValue()}
 * contract can be satisfied.
 */
public class PropertyDefinerBaseTest {

    /**
     * Verify that {@code booleanAsStr(true)} returns the string "true".
     */
    @Test
    public void testBooleanAsStrTrue() {
        String result = PropertyDefinerBase.booleanAsStr(true);
        assertEquals("true", result);
    }

    /**
     * Verify that {@code booleanAsStr(false)} returns the string "false".
     */
    @Test
    public void testBooleanAsStrFalse() {
        String result = PropertyDefinerBase.booleanAsStr(false);
        assertEquals("false", result);
    }

    /**
     * The method should return the exact same String objects that
     * {@link Boolean#TRUE} and {@link Boolean#FALSE} return via
     * {@code toString()}.  This guarantees no unnecessary allocations.
     */
    @Test
    public void testBooleanAsStrReturnsSameInstanceAsBooleanToString() {
        String trueStr = PropertyDefinerBase.booleanAsStr(true);
        String falseStr = PropertyDefinerBase.booleanAsStr(false);

        assertSame(Boolean.TRUE.toString(), trueStr);
        assertSame(Boolean.FALSE.toString(), falseStr);
    }

    /**
     * Repeated invocations must be deterministic – the same input must
     * always produce the same output.
     */
    @Test
    public void testBooleanAsStrDeterministic() {
        for (int i = 0; i < 20; i++) {
            assertEquals("true", PropertyDefinerBase.booleanAsStr(true));
            assertEquals("false", PropertyDefinerBase.booleanAsStr(false));
        }
    }

    /**
     * A minimal concrete subclass used to ensure that the protected static
     * method is reachable from a subclass and that the abstract
     * {@link PropertyDefiner#getPropertyValue()} method can be implemented.
     */
    private static class DummyPropertyDefiner extends PropertyDefinerBase {
        @Override
        public String getPropertyValue() {
            return "dummyValue";
        }
    }

    /**
     * Instantiate the dummy subclass and verify both the overridden
     * {@code getPropertyValue()} and the inherited static utility method.
     */
    @Test
    public void testSubclassAccessAndFunctionality() {
        DummyPropertyDefiner dummy = new DummyPropertyDefiner();

        // Verify the concrete implementation of the abstract method.
        assertEquals("dummyValue", dummy.getPropertyValue());

        // The protected static method can be called via the subclass
        // (static access through instance is legal, though not recommended).
        assertEquals("true", dummy.booleanAsStr(true));
        assertEquals("false", dummy.booleanAsStr(false));
    }
}
