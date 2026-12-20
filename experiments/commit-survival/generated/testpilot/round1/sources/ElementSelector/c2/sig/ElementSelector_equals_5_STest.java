package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementSelector;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_equals_5_STest {

    @Test
    public void testEquals() {
        // Arrange: create selectors with same and different patterns
        ElementSelector selectorA1 = new ElementSelector("a/b");
        ElementSelector selectorA2 = new ElementSelector("a/b");
        ElementSelector selectorB  = new ElementSelector("a/c");

        // Reflexive
        assertTrue("An object must be equal to itself", selectorA1.equals(selectorA1));

        // Symmetric & consistent for equal objects
        assertTrue("Selectors with identical patterns must be equal", selectorA1.equals(selectorA2));
        assertTrue("Symmetry: the reverse must also be true", selectorA2.equals(selectorA1));

        // Different patterns -> not equal
        assertFalse("Selectors with different patterns must not be equal", selectorA1.equals(selectorB));

        // Comparison with null -> not equal
        assertFalse("Selector must not be equal to null", selectorA1.equals(null));

        // Comparison with different type -> not equal
        assertFalse("Selector must not be equal to an object of another class", selectorA1.equals("a/b"));
    }
}
