package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementSelector;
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
        selector1.add("Foo");
        selector1.add("Bar");

        ElementSelector selector2 = new ElementSelector();
        selector2.add("foo");
        selector2.add("bar");

        assertEquals("HashCodes must be case‑insensitive", selector1.hashCode(), selector2.hashCode());

        // Same elements, different order -> same hashCode (XOR is commutative)
        ElementSelector selector3 = new ElementSelector();
        selector3.add("Bar");
        selector3.add("Foo");

        assertEquals("HashCodes must be order‑independent due to XOR", selector1.hashCode(), selector3.hashCode());
    }
}
