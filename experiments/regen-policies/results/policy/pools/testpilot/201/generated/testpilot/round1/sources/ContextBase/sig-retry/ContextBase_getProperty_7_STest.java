package ch.qos.logback.core;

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

        // 3. When a property is not present in the context, it should NOT fall back to a system property
        // (Logback's ContextBase does not automatically consult System properties)
        String sysKey = "sys.test.key";
        String sysValue = "sysValue";
        System.setProperty(sysKey, sysValue);
        try {
            assertNull("ContextBase.getProperty should return null when the key is not in the context",
                    context.getProperty(sysKey));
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
