package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.HostClassAndPropertyDouble;
import org.junit.Test;
import static org.junit.Assert.*;

public class HostClassAndPropertyDouble_hashCode_3_STest {

    @Test
    public void testHashCode() {
        // Create two instances with identical state
        HostClassAndPropertyDouble obj1 = new HostClassAndPropertyDouble(String.class, "myProperty");
        HostClassAndPropertyDouble obj2 = new HostClassAndPropertyDouble(String.class, "myProperty");

        // Hash codes must be equal for equal objects
        assertEquals("Hash codes should be equal for objects with same host class and property",
                obj1.hashCode(), obj2.hashCode());

        // Consistency: multiple invocations must return the same value
        int firstCall = obj1.hashCode();
        int secondCall = obj1.hashCode();
        assertEquals("hashCode should be consistent across multiple calls", firstCall, secondCall);

        // Create an instance that differs in host class
        HostClassAndPropertyDouble objDiffClass = new HostClassAndPropertyDouble(Integer.class, "myProperty");
        assertNotEquals("Hash codes should differ when host class differs",
                obj1.hashCode(), objDiffClass.hashCode());

        // Create an instance that differs in property name
        HostClassAndPropertyDouble objDiffProp = new HostClassAndPropertyDouble(String.class, "otherProperty");
        assertNotEquals("Hash codes should differ when property name differs",
                obj1.hashCode(), objDiffProp.hashCode());

        // Edge case: both fields null (if constructor permits nulls)
        HostClassAndPropertyDouble objBothNull = new HostClassAndPropertyDouble(null, null);
        HostClassAndPropertyDouble objBothNull2 = new HostClassAndPropertyDouble(null, null);
        assertEquals("Hash codes should be equal when both fields are null", 
                objBothNull.hashCode(), objBothNull2.hashCode());
    }
}
