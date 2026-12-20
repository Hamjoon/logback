package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_equals_5_SBTest {

    @Test
    public void testEquals() {
        // Reflexive
        ElementSelector selectorA = new ElementSelector();
        selectorA.addElement("first");
        selectorA.addElement("second");
        assertTrue("Selector should be equal to itself", selectorA.equals(selectorA));

        // Symmetric and same content
        ElementSelector selectorB = new ElementSelector();
        selectorB.addElement("first");
        selectorB.addElement("second");
        assertTrue("Selectors with identical elements should be equal (A vs B)", selectorA.equals(selectorB));
        assertTrue("Selectors with identical elements should be equal (B vs A)", selectorB.equals(selectorA));

        // Different size
        ElementSelector selectorC = new ElementSelector();
        selectorC.addElement("first");
        assertFalse("Selectors with different sizes must not be equal", selectorA.equals(selectorC));

        // Same size, different element
        ElementSelector selectorD = new ElementSelector();
        selectorD.addElement("first");
        selectorD.addElement("different");
        assertFalse("Selectors with same size but different elements must not be equal", selectorA.equals(selectorD));

        // Comparison with null
        assertFalse("Selector must not be equal to null", selectorA.equals(null));

        // Comparison with an object of another type
        assertFalse("Selector must not be equal to an object of a different class", selectorA.equals("some string"));
    }
}
