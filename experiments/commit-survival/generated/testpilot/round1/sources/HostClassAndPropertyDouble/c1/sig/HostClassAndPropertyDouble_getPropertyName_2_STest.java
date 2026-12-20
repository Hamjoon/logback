package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.HostClassAndPropertyDouble;
import org.junit.Test;
import static org.junit.Assert.*;

public class HostClassAndPropertyDouble_getPropertyName_2_STest {

    @Test
    public void testGetPropertyName() {
        // Normal case: non‑null property name
        HostClassAndPropertyDouble instance1 = new HostClassAndPropertyDouble(String.class, "myProperty");
        assertEquals("myProperty", instance1.getPropertyName());

        // Edge case: null property name should be returned as null
        HostClassAndPropertyDouble instance2 = new HostClassAndPropertyDouble(Integer.class, null);
        assertNull(instance2.getPropertyName());
    }
}
