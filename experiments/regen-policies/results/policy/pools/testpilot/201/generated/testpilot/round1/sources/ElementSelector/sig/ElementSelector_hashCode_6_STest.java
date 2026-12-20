package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementSelector;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_hashCode_6_STest {

    @Test
    public void testHashCode() {
        // Two selectors built from the same pattern must be equal and therefore share the same hash code
        ElementSelector selectorA = new ElementSelector("configuration");
        ElementSelector selectorB = new ElementSelector("configuration");
        // A selector built from a different pattern should (in practice) produce a different hash code
        ElementSelector selectorC = new ElementSelector("appender");

        assertEquals("Hash codes of equal selectors should be identical",
                selectorA.hashCode(), selectorB.hashCode());

        assertNotEquals("Hash codes of different selectors should differ",
                selectorA.hashCode(), selectorC.hashCode());
    }
}
