package ch.qos.logback.core;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.PropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test suite for {@link PropertyDefinerBase}.
 *
 * The class under test is abstract and only provides a single protected static
 * utility method {@code booleanAsStr(boolean)}.  To be able to instantiate the
 * class we create a minimal concrete subclass that implements the abstract
 * {@link PropertyDefiner#getPropertyValue()} method.
 *
 * The test cases cover:
 * <ul>
 *   <li>Normal behaviour of {@code booleanAsStr} for {@code true} and {@code false}</li>
 *   <li>Deterministic/consistent return values</li>
 *   <li>Visibility of the protected static method from a subclass in the same package</li>
 *   <li>Basic instantiation of a concrete subclass (ensuring the abstract class can be used)</li>
 * </ul>
 *
 * No edge‑case exceptions are expected because the method accepts a primitive
 * {@code boolean} which cannot be {@code null} and never throws.
 */
public class PropertyDefinerBaseTest {

    /**
     * Minimal concrete implementation of {@link PropertyDefinerBase} used only
     * for testing the protected static utility method and the ability to
     * instantiate the abstract class.
     */
    private static class ConcretePropertyDefiner extends PropertyDefinerBase {
        @Override
        public String getPropertyValue() {
            // simple dummy implementation
            return "dummy";
        }
    }

    /**
     * Verify that {@code booleanAsStr(true)} returns the canonical string
     * representation of {@link Boolean#TRUE}.
     */
    @Test
    public void testBooleanAsStrTrue() {
        String result = PropertyDefinerBase.booleanAsStr(true);
        assertEquals("true", result);
        assertSame(Boolean.TRUE.toString(), result);
    }

    /**
     * Verify that {@code booleanAsStr(false)} returns the canonical string
     * representation of {@link Boolean#FALSE}.
     */
    @Test
    public void testBooleanAsStrFalse() {
        String result = PropertyDefinerBase.booleanAsStr(false);
        assertEquals("false", result);
        assertSame(Boolean.FALSE.toString(), result);
    }

    /**
     * The method should be deterministic – repeated calls with the same
     * argument must yield equal (and actually the same cached) String
     * instances.
     */
    @Test
    public void testBooleanAsStrConsistency() {
        String firstTrue = PropertyDefinerBase.booleanAsStr(true);
        String secondTrue = PropertyDefinerBase.booleanAsStr(true);
        assertSame("Repeated true calls should return the same String instance",
                firstTrue, secondTrue);

        String firstFalse = PropertyDefinerBase.booleanAsStr(false);
        String secondFalse = PropertyDefinerBase.booleanAsStr(false);
        assertSame("Repeated false calls should return the same String instance",
                firstFalse, secondFalse);
    }

    /**
     * Ensure that a subclass in the same package can access the protected
     * static method without any visibility issues.
     */
    @Test
    public void testSubclassCanAccessBooleanAsStr() {
        ConcretePropertyDefiner definer = new ConcretePropertyDefiner();
        // Access via the subclass name – still resolves to the protected static method
        String trueStr = ConcretePropertyDefiner.booleanAsStr(true);
        String falseStr = ConcretePropertyDefiner.booleanAsStr(false);

        assertEquals("true", trueStr);
        assertEquals("false", falseStr);
    }

    /**
     * Simple sanity test that the concrete subclass can be instantiated and
     * that the inherited {@link PropertyDefiner#getPropertyValue()} works as
     * expected.
     */
    @Test
    public void testConcreteSubclassInstantiation() {
        ConcretePropertyDefiner definer = new ConcretePropertyDefiner();
        assertNotNull("Concrete subclass instance must not be null", definer);
        assertEquals("dummy", definer.getPropertyValue());
    }
}
