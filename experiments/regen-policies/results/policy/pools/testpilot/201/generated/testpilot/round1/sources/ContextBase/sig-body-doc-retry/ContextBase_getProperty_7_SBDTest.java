package ch.qos.logback.core;

import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getProperty_7_SBDTest {

    // The original constants are not public, so we use the actual key strings here.
    private static final String CONTEXT_NAME_KEY = "contextName";
    private static final String HOSTNAME_KEY = "HOSTNAME";

    @Test
    public void testGetProperty() {
        // Arrange
        ContextBase context = new ContextBase();
        context.setName("myContext");
        context.putProperty("customKey", "customValue");

        // Act & Assert

        // 1. Special key CONTEXT_NAME should return the context name
        assertEquals("myContext", context.getProperty(CONTEXT_NAME_KEY));

        // 2. Special key HOSTNAME should return the host name resolved by NetworkAddressUtil
        String expectedHostname = NetworkAddressUtil.getLocalHostName();
        assertEquals(expectedHostname, context.getProperty(HOSTNAME_KEY));

        // 3. Normal property stored in the map should be returned
        assertEquals("customValue", context.getProperty("customKey"));

        // 4. Unknown key should return null
        assertNull(context.getProperty("nonExistingKey"));
    }
}
