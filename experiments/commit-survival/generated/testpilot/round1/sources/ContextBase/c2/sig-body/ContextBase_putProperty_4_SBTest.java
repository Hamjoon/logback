package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_putProperty_4_SBTest {

    @Test
    public void testPutProperty() {
        // Arrange
        ContextBase context = new ContextBase();

        // 1. Normal property – should be stored verbatim
        String normalKey = "myKey";
        String normalVal = "myVal";
        context.putProperty(normalKey, normalVal);

        // Assert normal property is stored
        assertEquals("Normal property value should be stored unchanged",
                normalVal, context.getProperty(normalKey));

        // 2. Hostname property – key is case‑insensitive and should be handled by putHostnameProperty
        String hostnameKey = "hostname"; // lower‑case to test case‑insensitivity
        String hostnameVal = "myHost";
        context.putProperty(hostnameKey, hostnameVal);

        // Assert that the hostname property is stored under the canonical HOSTNAME key
        assertEquals("Hostname property should be stored under the canonical HOSTNAME key",
                hostnameVal, context.getProperty(CoreConstants.HOSTNAME_KEY));
    }
}
