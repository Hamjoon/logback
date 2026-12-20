package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link StringToObjectConverter#isBuildableFromSimpleString()}.
 *
 * The current Logback version provides a no‑arg constructor for
 * {@code StringToObjectConverter}. The target type and the {@code ContextAware}
 * instance have to be supplied via the corresponding setter methods.
 */
public class StringToObjectConverter_isBuildableFromSimpleString_5_SBTest {

    @Test
    public void testIsBuildableFromSimpleString() {
        // Mock a ContextAware instance required by the converter
        ContextAware mockContext = Mockito.mock(ContextAware.class);

        // ---- String ---------------------------------------------------------
        StringToObjectConverter stringConv = new StringToObjectConverter();
        stringConv.setTargetType(String.class);          // tell the converter what we want
        stringConv.setContextAware(mockContext);         // give it a context for error reporting
        assertTrue("String should be buildable from simple string",
                stringConv.isBuildableFromSimpleString());

        // ---- Integer (primitive wrapper) ------------------------------------
        StringToObjectConverter intConv = new StringToObjectConverter();
        intConv.setTargetType(Integer.class);
        intConv.setContextAware(mockContext);
        assertTrue("Integer should be buildable from simple string",
                intConv.isBuildableFromSimpleString());

        // ---- Object (no simple‑string constructor) -------------------------
        StringToObjectConverter objConv = new StringToObjectConverter();
        objConv.setTargetType(Object.class);
        objConv.setContextAware(mockContext);
        assertFalse("Object should NOT be buildable from simple string",
                objConv.isBuildableFromSimpleString());
    }
}
