package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementSelector;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_equals_5_STest {

    @Test
    public void testEquals() {
        // same instance – should be true (reflexive)
        ElementSelector selectorA = new ElementSelector("a.b");
        assertTrue(selectorA.equals(selectorA));

        // different instances with identical pattern – should be true (symmetry)
        ElementSelector selectorB = new ElementSelector("a.b");
        assertTrue(selectorA.equals(selectorB));
        assertTrue(selectorB.equals(selectorA));

        // transitivity check
        ElementSelector selectorC = new ElementSelector("a.b");
        assertTrue(selectorB.equals(selectorC));
        assertTrue(selectorA.equals(selectorC));

        // different pattern – should be false
        ElementSelector selectorDiff = new ElementSelector("a.c");
        assertFalse(selectorA.equals(selectorDiff));

        // null comparison – should be false
        assertFalse(selectorA.equals(null));

        // comparison with an unrelated type – should be false
        assertFalse(selectorA.equals("a.b"));
    }
}
