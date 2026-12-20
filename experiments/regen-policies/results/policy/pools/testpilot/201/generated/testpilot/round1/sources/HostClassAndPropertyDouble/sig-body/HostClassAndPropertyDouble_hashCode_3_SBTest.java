package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.HostClassAndPropertyDouble;
import org.junit.Test;
import static org.junit.Assert.*;

public class HostClassAndPropertyDouble_hashCode_3_SBTest {

    @Test
    public void testHashCode() {
        // Objects with identical state must have identical hash codes
        HostClassAndPropertyDouble a1 = new HostClassAndPropertyDouble(String.class, "prop");
        HostClassAndPropertyDouble a2 = new HostClassAndPropertyDouble(String.class, "prop");
        assertEquals("Identical objects should have same hashCode", a1.hashCode(), a2.hashCode());

        // Objects differing in hostClass should (very likely) have different hash codes
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Integer.class, "prop");
        assertNotEquals("Different hostClass should change hashCode", a1.hashCode(), b.hashCode());

        // Objects differing in propertyName should (very likely) have different hash codes
        HostClassAndPropertyDouble c = new HostClassAndPropertyDouble(String.class, "other");
        assertNotEquals("Different propertyName should change hashCode", a1.hashCode(), c.hashCode());

        // Null hostClass handling
        HostClassAndPropertyDouble d1 = new HostClassAndPropertyDouble(null, "prop");
        HostClassAndPropertyDouble d2 = new HostClassAndPropertyDouble(null, "prop");
        assertEquals("Null hostClass should be handled correctly", d1.hashCode(), d2.hashCode());

        // Both fields null
        HostClassAndPropertyDouble e1 = new HostClassAndPropertyDouble(null, null);
        HostClassAndPropertyDouble e2 = new HostClassAndPropertyDouble(null, null);
        assertEquals("Both fields null should be handled correctly", e1.hashCode(), e2.hashCode());

        // Verify the actual calculation matches the implementation contract
        final int prime = 31;
        int expected = 1;
        expected = prime * expected + (String.class == null ? 0 : String.class.hashCode());
        expected = prime * expected + ("prop".hashCode());
        assertEquals("Hash code should follow the documented algorithm", expected, a1.hashCode());

        // Verify calculation when hostClass is null
        expected = 1;
        expected = prime * expected + 0; // hostClass null
        expected = prime * expected + ("prop".hashCode());
        assertEquals("Hash code with null hostClass should follow algorithm", expected, d1.hashCode());

        // Verify calculation when propertyName is null
        expected = 1;
        expected = prime * expected + (String.class.hashCode());
        expected = prime * expected + 0; // propertyName null
        assertEquals("Hash code with null propertyName should follow algorithm", expected, new HostClassAndPropertyDouble(String.class, null).hashCode());
    }
}
