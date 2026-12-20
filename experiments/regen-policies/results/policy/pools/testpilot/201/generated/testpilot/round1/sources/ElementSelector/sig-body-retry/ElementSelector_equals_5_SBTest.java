package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_equals_5_SBTest {

    @Test
    public void testEquals() {
        // equal selectors with same elements in same order
        ElementSelector selectorA = new ElementSelector();
        selectorA.addElement("first");
        selectorA.addElement("second");

        ElementSelector selectorB = new ElementSelector();
        selectorB.addElement("first");
        selectorB.addElement("second");

        assertTrue("Selectors with identical content should be equal", selectorA.equals(selectorB));
        assertTrue("Equality should be symmetric", selectorB.equals(selectorA));
        assertTrue("An object must be equal to itself", selectorA.equals(selectorA));

        // different size
        ElementSelector selectorC = new ElementSelector();
        selectorC.addElement("first");
        assertFalse("Selectors with different sizes must not be equal", selectorA.equals(selectorC));

        // same size but different element
        ElementSelector selectorD = new ElementSelector();
        selectorD.addElement("first");
        selectorD.addElement("different");
        assertFalse("Selectors with differing elements must not be equal", selectorA.equals(selectorD));

        // null comparison
        assertFalse("Selector must not be equal to null", selectorA.equals(null));

        // comparison with different type
        assertFalse("Selector must not be equal to an object of another class", selectorA.equals("some string"));

        // after mutation, equality changes
        selectorB.addElement("extra");
        assertFalse("Selectors should become unequal after one is mutated", selectorA.equals(selectorB));
    }
}
