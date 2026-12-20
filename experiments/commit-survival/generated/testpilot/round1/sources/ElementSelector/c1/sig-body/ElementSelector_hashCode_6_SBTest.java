package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementSelector;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_hashCode_6_SBTest {

    @Test
    public void testHashCode() {
        // Case‑insensitivity: same strings with different cases must yield the same hash code
        ElementSelector selector1 = new ElementSelector();
        selector1.add("ABC");
        selector1.add("def");
        int hash1 = selector1.hashCode();

        ElementSelector selector2 = new ElementSelector();
        selector2.add("abc");
        selector2.add("DEF");
        int hash2 = selector2.hashCode();

        assertEquals("Hash codes should be case‑insensitive", hash1, hash2);

        // Empty selector should produce 0
        ElementSelector empty = new ElementSelector();
        assertEquals("Empty selector hashCode should be 0", 0, empty.hashCode());

        // Order independence (XOR is commutative)
        ElementSelector selector3 = new ElementSelector();
        selector3.add("def");
        selector3.add("ABC");
        int hash3 = selector3.hashCode();

        assertEquals("Hash code should be order independent due to XOR", hash1, hash3);
    }
}
