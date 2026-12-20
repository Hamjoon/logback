package ch.qos.logback.core;

import ch.qos.logback.core.PropertyDefinerBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link PropertyDefinerBase}.
 *
 * <p>The class under test only contains a single static protected utility
 * method {@code booleanAsStr(boolean)}.  Because the test class resides in the
 * same package ({@code ch.qos.logback.core}) it can access the protected
 * member directly without reflection or subclassing.</p>
 *
 * <p>Three independent experts contributed one test each, covering the
 * typical, edge‑case and behavioural aspects of the method:</p>
 *
 * <ul>
 *   <li>Expert 1 – verifies the conversion of {@code true}.</li>
 *   <li>Expert 2 – verifies the conversion of {@code false}.</li>
 *   <li>Expert 3 – checks that the method is deterministic and
 *        returns a non‑null, correctly cased string for both inputs.</li>
 * </ul>
 */
public class PropertyDefinerBaseTest {

    /**
     * Expert 1: Typical case – {@code true} should be converted to the literal
     * string {@code "true"}.
     */
    @Test
    public void booleanAsStr_ShouldReturnTrueString_WhenInputIsTrue() {
        String result = PropertyDefinerBase.booleanAsStr(true);
        assertNotNull("Result must not be null", result);
        assertEquals("The string representation of true is incorrect", "true", result);
    }

    /**
     * Expert 2: Typical case – {@code false} should be converted to the literal
     * string {@code "false"}.
     */
    @Test
    public void booleanAsStr_ShouldReturnFalseString_WhenInputIsFalse() {
        String result = PropertyDefinerBase.booleanAsStr(false);
        assertNotNull("Result must not be null", result);
        assertEquals("The string representation of false is incorrect", "false", result);
    }

    /**
     * Expert 3: Consistency & edge‑case checks.
     *
     * <p>Ensures that repeated invocations with the same argument yield equal
     * strings and that the returned values are correctly cased (lower‑case) and
     * never {@code null}.</p>
     */
    @Test
    public void booleanAsStr_ShouldBeDeterministicAndCaseSensitive() {
        // true → true
        String firstTrue = PropertyDefinerBase.booleanAsStr(true);
        String secondTrue = PropertyDefinerBase.booleanAsStr(true);
        assertEquals("Repeated true conversions must be equal", firstTrue, secondTrue);
        assertTrue("Result must be lower‑case", firstTrue.equals(firstTrue.toLowerCase()));

        // false → false
        String firstFalse = PropertyDefinerBase.booleanAsStr(false);
        String secondFalse = PropertyDefinerBase.booleanAsStr(false);
        assertEquals("Repeated false conversions must be equal", firstFalse, secondFalse);
        assertTrue("Result must be lower‑case", firstFalse.equals(firstFalse.toLowerCase()));
    }
}
