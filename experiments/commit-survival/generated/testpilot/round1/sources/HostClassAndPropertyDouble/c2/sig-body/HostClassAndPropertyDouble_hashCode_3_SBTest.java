package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class HostClassAndPropertyDouble_hashCode_3_SBTest {

    @Test
    public void testHashCode() {
        // case 1: both hostClass and propertyName are non‑null
        HostClassAndPropertyDouble bothNonNull = new HostClassAndPropertyDouble(String.class, "myProp");
        int expectedBothNonNull = 1;
        expectedBothNonNull = 31 * expectedBothNonNull + String.class.hashCode();
        expectedBothNonNull = 31 * expectedBothNonNull + "myProp".hashCode();
        assertEquals("Hash code with both fields non‑null should follow the contract", 
                     expectedBothNonNull, bothNonNull.hashCode());

        // case 2: both fields are null
        HostClassAndPropertyDouble bothNull = new HostClassAndPropertyDouble(null, null);
        int expectedBothNull = 1;
        expectedBothNull = 31 * expectedBothNull + 0;               // hostClass == null
        expectedBothNull = 31 * expectedBothNull + 0;               // propertyName == null
        assertEquals("Hash code with both fields null should follow the contract", 
                     expectedBothNull, bothNull.hashCode());

        // case 3: hostClass non‑null, propertyName null
        HostClassAndPropertyDouble hostOnly = new HostClassAndPropertyDouble(Integer.class, null);
        int expectedHostOnly = 1;
        expectedHostOnly = 31 * expectedHostOnly + Integer.class.hashCode();
        expectedHostOnly = 31 * expectedHostOnly + 0;               // propertyName == null
        assertEquals("Hash code with only hostClass non‑null should follow the contract", 
                     expectedHostOnly, hostOnly.hashCode());

        // case 4: hostClass null, propertyName non‑null
        HostClassAndPropertyDouble propOnly = new HostClassAndPropertyDouble(null, "anotherProp");
        int expectedPropOnly = 1;
        expectedPropOnly = 31 * expectedPropOnly + 0;               // hostClass == null
        expectedPropOnly = 31 * expectedPropOnly + "anotherProp".hashCode();
        assertEquals("Hash code with only propertyName non‑null should follow the contract", 
                     expectedPropOnly, propOnly.hashCode());

        // case 5: consistency – multiple invocations return the same value
        int first = bothNonNull.hashCode();
        int second = bothNonNull.hashCode();
        assertEquals("hashCode should be consistent across multiple invocations", first, second);
    }
}
