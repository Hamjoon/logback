package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getProperty_7_STest {

    @Test
    public void testGetProperty() {
        ContextBase context = new ContextBase();

        // 1. Null key should return null
        assertNull("getProperty(null) must return null", context.getProperty(null));

        // 2. Property set via ContextBase should be returned
        context.putProperty("ctxKey", "ctxValue");
        assertEquals("ctxValue", context.getProperty("ctxKey"));

        // 3. When a property is not present in the context, it should fall back to a system property
        String sysKey = "sys.test.key";
        String sysValue = "sysValue";
        System.setProperty(sysKey, sysValue);
        try {
            // No context entry for sysKey yet, should retrieve the system property
            assertEquals("Should retrieve system property when not defined in context",
                    sysValue, context.getProperty(sysKey));
        } finally {
            System.clearProperty(sysKey);
        }

        // 4. Context property must override a system property with the same key
        System.setProperty(sysKey, sysValue);
        try {
            context.putProperty(sysKey, "ctxOverride");
            assertEquals("Context property should override system property",
                    "ctxOverride", context.getProperty(sysKey));
        } finally {
            System.clearProperty(sysKey);
        }
    }
}
