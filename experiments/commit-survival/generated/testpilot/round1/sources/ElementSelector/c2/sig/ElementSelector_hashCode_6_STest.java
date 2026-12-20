package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementSelector;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_hashCode_6_STest {

    @Test
    public void testHashCode() {
        // Create selectors with identical patterns
        ElementSelector selector1 = new ElementSelector("com.example.MyClass");
        ElementSelector selector2 = new ElementSelector("com.example.MyClass");

        // Create a selector with a different pattern
        ElementSelector selector3 = new ElementSelector("com.example.OtherClass");

        // Verify that equal objects have the same hash code
        assertEquals("Selectors with the same pattern should be equal", selector1, selector2);
        assertEquals("Equal selectors must have identical hash codes", selector1.hashCode(), selector2.hashCode());

        // Verify that the hash code is consistent across multiple invocations
        int firstHash = selector1.hashCode();
        int secondHash = selector1.hashCode();
        assertEquals("hashCode must be consistent across calls", firstHash, secondHash);

        // Verify that different selectors are not equal (hash code may differ, but equality is the primary contract)
        assertNotEquals("Selectors with different patterns should not be equal", selector1, selector3);
    }
}
