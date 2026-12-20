package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_hashCode_6_SBTest {

    @Test
    public void testHashCode() {
        // Case‑insensitivity: same strings with different cases must yield the same hash code
        ElementSelector selector1 = new ElementSelector();
        selector1.addElement("ABC");
        selector1.addElement("def");
        int hash1 = selector1.hashCode();

        ElementSelector selector2 = new ElementSelector();
        selector2.addElement("abc");
        selector2.addElement("DEF");
        int hash2 = selector2.hashCode();

        assertEquals("Hash codes should be case‑insensitive", hash1, hash2);

        // Empty selector should produce 0
        ElementSelector empty = new ElementSelector();
        assertEquals("Empty selector hashCode should be 0", 0, empty.hashCode());

        // Order independence (XOR is commutative)
        ElementSelector selector3 = new ElementSelector();
        selector3.addElement("def");
        selector3.addElement("ABC");
        int hash3 = selector3.hashCode();

        assertEquals("Hash code should be order independent due to XOR", hash1, hash3);
    }
}
