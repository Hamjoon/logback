package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementSelector;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_equals_5_STest {

    @Test
    public void testEquals() {
        // same instance should be equal to itself
        ElementSelector selectorA = new ElementSelector("appender");
        assertTrue(selectorA.equals(selectorA));

        // two different instances with the same element name must be equal
        ElementSelector selectorB = new ElementSelector("appender");
        assertTrue(selectorA.equals(selectorB));
        assertTrue(selectorB.equals(selectorA));

        // instances with different element names must not be equal
        ElementSelector selectorC = new ElementSelector("logger");
        assertFalse(selectorA.equals(selectorC));

        // comparison with null must return false
        assertFalse(selectorA.equals(null));

        // comparison with an object of a different type must return false
        assertFalse(selectorA.equals("appender"));
    }
}
