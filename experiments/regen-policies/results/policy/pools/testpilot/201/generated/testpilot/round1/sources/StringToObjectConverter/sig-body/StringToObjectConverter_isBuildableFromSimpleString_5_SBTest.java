package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.StringToObjectConverter;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringToObjectConverter_isBuildableFromSimpleString_5_SBTest {

    @Test
    public void testIsBuildableFromSimpleString() {
        // Mock a ContextAware instance required by the converter constructor
        ContextAware mockContext = Mockito.mock(ContextAware.class);

        // String is always buildable from a simple string representation
        StringToObjectConverter stringConv = new StringToObjectConverter(String.class, mockContext);
        assertTrue("String should be buildable from simple string", stringConv.isBuildableFromSimpleString());

        // Primitive wrapper types (e.g., Integer) are also buildable from simple strings
        StringToObjectConverter intConv = new StringToObjectConverter(Integer.class, mockContext);
        assertTrue("Integer should be buildable from simple string", intConv.isBuildableFromSimpleString());

        // A generic Object does not have a simple‑string constructor, so it should not be buildable
        StringToObjectConverter objConv = new StringToObjectConverter(Object.class, mockContext);
        assertFalse("Object should NOT be buildable from simple string", objConv.isBuildableFromSimpleString());
    }
}
