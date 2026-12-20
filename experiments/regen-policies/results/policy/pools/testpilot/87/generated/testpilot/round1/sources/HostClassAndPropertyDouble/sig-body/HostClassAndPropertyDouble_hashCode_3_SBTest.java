package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class HostClassAndPropertyDouble_hashCode_3_SBTest {

    @Test
    public void testHashCode() {
        // Objects with identical state must have identical hash codes
        HostClassAndPropertyDouble obj1 = new HostClassAndPropertyDouble(String.class, "myProp");
        HostClassAndPropertyDouble obj2 = new HostClassAndPropertyDouble(String.class, "myProp");
        assertEquals("Hash codes should be equal for equal objects", obj1.hashCode(), obj2.hashCode());

        // Objects that differ in hostClass should (very likely) have different hash codes
        HostClassAndPropertyDouble objDiffHost = new HostClassAndPropertyDouble(Integer.class, "myProp");
        assertNotEquals("Hash codes should differ when hostClass differs", obj1.hashCode(), objDiffHost.hashCode());

        // Objects that differ in propertyName should (very likely) have different hash codes
        HostClassAndPropertyDouble objDiffProp = new HostClassAndPropertyDouble(String.class, "otherProp");
        assertNotEquals("Hash codes should differ when propertyName differs", obj1.hashCode(), objDiffProp.hashCode());

        // Verify hash code calculation when hostClass is null
        HostClassAndPropertyDouble objNullHost = new HostClassAndPropertyDouble(null, "myProp");
        int expectedNullHost = 1;
        expectedNullHost = 31 * expectedNullHost + 0; // hostClass == null
        expectedNullHost = 31 * expectedNullHost + "myProp".hashCode();
        assertEquals("Hash code with null hostClass is incorrect", expectedNullHost, objNullHost.hashCode());

        // Verify hash code calculation when propertyName is null
        HostClassAndPropertyDouble objNullProp = new HostClassAndPropertyDouble(String.class, null);
        int expectedNullProp = 1;
        expectedNullProp = 31 * expectedNullProp + String.class.hashCode();
        expectedNullProp = 31 * expectedNullProp + 0; // propertyName == null
        assertEquals("Hash code with null propertyName is incorrect", expectedNullProp, objNullProp.hashCode());

        // Verify hash code calculation when both fields are null
        HostClassAndPropertyDouble objBothNull = new HostClassAndPropertyDouble(null, null);
        int expectedBothNull = 1;
        expectedBothNull = 31 * expectedBothNull + 0; // hostClass == null
        expectedBothNull = 31 * expectedBothNull + 0; // propertyName == null
        assertEquals("Hash code with both fields null is incorrect", expectedBothNull, objBothNull.hashCode());
    }
}
