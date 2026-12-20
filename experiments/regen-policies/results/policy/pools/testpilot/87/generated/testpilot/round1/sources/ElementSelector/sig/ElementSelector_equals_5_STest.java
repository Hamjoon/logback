package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementSelector;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_equals_5_STest {

    @Test
    public void testEquals() {
        // same pattern -> equal
        ElementSelector selectorA = new ElementSelector("myPattern");
        ElementSelector selectorB = new ElementSelector("myPattern");
        // different pattern -> not equal
        ElementSelector selectorC = new ElementSelector("otherPattern");

        // reflexive
        assertTrue("An object must be equal to itself", selectorA.equals(selectorA));

        // symmetric & logical equality
        assertTrue("Selectors with identical patterns must be equal", selectorA.equals(selectorB));
        assertTrue("Equality must be symmetric", selectorB.equals(selectorA));

        // inequality with different pattern
        assertFalse("Selectors with different patterns must not be equal", selectorA.equals(selectorC));

        // inequality with null
        assertFalse("Selector must not be equal to null", selectorA.equals(null));

        // inequality with object of another type
        assertFalse("Selector must not be equal to an object of a different class", selectorA.equals("myPattern"));
    }
}
