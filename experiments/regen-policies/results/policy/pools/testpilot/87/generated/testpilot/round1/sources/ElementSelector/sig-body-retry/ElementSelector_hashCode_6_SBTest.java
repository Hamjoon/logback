package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_hashCode_6_SBTest {

    @Test
    public void testHashCode() {
        // Empty selector should yield 0
        ElementSelector empty = new ElementSelector();
        assertEquals("Empty selector hashCode should be 0", 0, empty.hashCode());

        // Same elements, different case -> same hashCode
        ElementSelector selector1 = new ElementSelector();
        selector1.addElement("Foo");
        selector1.addElement("Bar");

        ElementSelector selector2 = new ElementSelector();
        selector2.addElement("foo");
        selector2.addElement("bar");

        assertEquals("HashCodes must be case‑insensitive", selector1.hashCode(), selector2.hashCode());

        // Same elements, different order -> same hashCode (XOR is commutative)
        ElementSelector selector3 = new ElementSelector();
        selector3.addElement("Bar");
        selector3.addElement("Foo");

        assertEquals("HashCodes must be order‑independent due to XOR", selector1.hashCode(), selector3.hashCode());
    }
}
