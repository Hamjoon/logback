package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.HostClassAndPropertyDouble;
import org.junit.Test;
import static org.junit.Assert.*;

public class HostClassAndPropertyDouble_hashCode_3_STest {

    @Test
    public void testHashCode() {
        // two objects with identical state should have identical hash codes
        HostClassAndPropertyDouble obj1 = new HostClassAndPropertyDouble(String.class, "myProperty");
        HostClassAndPropertyDouble obj2 = new HostClassAndPropertyDouble(String.class, "myProperty");
        assertEquals("Hash codes must be equal for equal objects", obj1.hashCode(), obj2.hashCode());

        // an object with a different host class should (very likely) have a different hash code
        HostClassAndPropertyDouble obj3 = new HostClassAndPropertyDouble(Integer.class, "myProperty");
        assertNotEquals("Hash codes should differ when host class differs", obj1.hashCode(), obj3.hashCode());

        // hashCode must be consistent across multiple invocations
        int firstCall = obj1.hashCode();
        int secondCall = obj1.hashCode();
        assertEquals("hashCode must be consistent across calls", firstCall, secondCall);
    }
}
