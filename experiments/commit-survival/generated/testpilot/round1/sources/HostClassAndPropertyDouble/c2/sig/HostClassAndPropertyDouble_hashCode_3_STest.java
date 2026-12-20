package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class HostClassAndPropertyDouble_hashCode_3_STest {

    @Test
    public void testHashCode() {
        // Create two instances with identical state
        HostClassAndPropertyDouble h1 = new HostClassAndPropertyDouble(String.class, "myProperty");
        HostClassAndPropertyDouble h2 = new HostClassAndPropertyDouble(String.class, "myProperty");

        // Hash code must be consistent across multiple invocations
        int hash1First = h1.hashCode();
        int hash1Second = h1.hashCode();
        assertEquals("hashCode should be deterministic", hash1First, hash1Second);

        // Equal objects must have the same hash code
        assertEquals("Objects with same host class and property must have equal hashCodes",
                h1.hashCode(), h2.hashCode());

        // Objects that differ in property should (very likely) have different hash codes
        HostClassAndPropertyDouble h3 = new HostClassAndPropertyDouble(String.class, "otherProperty");
        assertNotEquals("Different property should lead to different hashCodes",
                h1.hashCode(), h3.hashCode());

        // Objects that differ in host class should (very likely) have different hash codes
        HostClassAndPropertyDouble h4 = new HostClassAndPropertyDouble(Integer.class, "myProperty");
        assertNotEquals("Different host class should lead to different hashCodes",
                h1.hashCode(), h4.hashCode());
    }
}
