package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class HostClassAndPropertyDouble_hashCode_3_SBTest {

    @Test
    public void testHashCode() {
        // case 1: both hostClass and propertyName are non‑null
        HostClassAndPropertyDouble obj1 = new HostClassAndPropertyDouble(String.class, "myProp");
        int expected1 = 31 * (31 + String.class.hashCode()) + "myProp".hashCode();
        assertEquals("Hash code with non‑null fields is incorrect", expected1, obj1.hashCode());

        // case 2: hostClass is null, propertyName non‑null
        HostClassAndPropertyDouble obj2 = new HostClassAndPropertyDouble(null, "myProp");
        int expected2 = 31 * (31 + 0) + "myProp".hashCode(); // hostClass hash contributes 0
        assertEquals("Hash code with null hostClass is incorrect", expected2, obj2.hashCode());

        // case 3: hostClass non‑null, propertyName null
        HostClassAndPropertyDouble obj3 = new HostClassAndPropertyDouble(Integer.class, null);
        int expected3 = 31 * (31 + Integer.class.hashCode()) + 0; // propertyName hash contributes 0
        assertEquals("Hash code with null propertyName is incorrect", expected3, obj3.hashCode());

        // case 4: both fields null
        HostClassAndPropertyDouble obj4 = new HostClassAndPropertyDouble(null, null);
        int expected4 = 31 * (31 + 0) + 0;
        assertEquals("Hash code with both fields null is incorrect", expected4, obj4.hashCode());

        // case 5: two equal objects must have identical hash codes
        HostClassAndPropertyDouble obj5a = new HostClassAndPropertyDouble(Long.class, "prop");
        HostClassAndPropertyDouble obj5b = new HostClassAndPropertyDouble(Long.class, "prop");
        assertEquals("Equal objects should have the same hash code", obj5a.hashCode(), obj5b.hashCode());
    }
}
