package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.HostClassAndPropertyDouble;
import org.junit.Test;

import static org.junit.Assert.*;

public class HostClassAndPropertyDouble_getPropertyName_2_STest {

    @Test
    public void testGetPropertyName() {
        // Normal case: non‑null property name
        HostClassAndPropertyDouble instance = new HostClassAndPropertyDouble(String.class, "myProperty");
        assertEquals("myProperty", instance.getPropertyName());

        // Edge case: null property name should be returned as null
        HostClassAndPropertyDouble nullInstance = new HostClassAndPropertyDouble(Integer.class, null);
        assertNull(nullInstance.getPropertyName());
    }
}
