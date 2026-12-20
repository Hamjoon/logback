package ch.qos.logback.core;

import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getProperty_7_SBDTest {

    @Test
    public void testGetProperty() {
        // Arrange
        ContextBase context = new ContextBase();
        context.setName("myContext");
        context.putProperty("customKey", "customValue");

        // Act & Assert

        // 1. Special key CONTEXT_NAME should return the context name
        assertEquals("myContext", context.getProperty(ContextBase.CONTEXT_NAME_KEY));

        // 2. Special key HOSTNAME should return the host name resolved by NetworkAddressUtil
        String expectedHostname = NetworkAddressUtil.getLocalHostName();
        assertEquals(expectedHostname, context.getProperty(ContextBase.HOSTNAME_KEY));

        // 3. Normal property stored in the map should be returned
        assertEquals("customValue", context.getProperty("customKey"));

        // 4. Unknown key should return null
        assertNull(context.getProperty("nonExistingKey"));
    }
}
