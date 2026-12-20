package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_hashCode_6_SBTest {

    @Test
    public void testHashCode() {
        // selector with mixed‑case elements
        ElementSelector selector1 = new ElementSelector();
        selector1.addElement("ABC");
        selector1.addElement("def");

        // same logical elements, different case
        ElementSelector selector2 = new ElementSelector();
        selector2.addElement("abc");
        selector2.addElement("DEF");

        // hashCode must be case‑insensitive, therefore equal
        assertEquals("Hash codes should be equal for case‑insensitive elements",
                selector1.hashCode(), selector2.hashCode());

        // a selector with a different element should produce a different hash code
        ElementSelector selector3 = new ElementSelector();
        selector3.addElement("abc");
        selector3.addElement("DEF");
        selector3.addElement("xyz"); // extra element

        assertNotEquals("Hash codes should differ when the element set differs",
                selector1.hashCode(), selector3.hashCode());
    }
}
