package ch.qos.logback.core;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getProperty_7_SBTest {

    @Test
    public void testGetProperty() {
        // Arrange
        ContextBase context = new ContextBase();

        // set a context name and verify that the special key returns it
        String expectedName = "myTestContext";
        context.setName(expectedName);
        String nameFromProperty = context.getProperty(CoreConstants.CONTEXT_NAME_KEY);
        assertEquals("Context name should be returned for CONTEXT_NAME_KEY", expectedName, nameFromProperty);

        // put a regular property and verify retrieval
        String regularKey = "regularKey";
        String regularValue = "regularValue";
        context.putProperty(regularKey, regularValue);
        assertEquals("Regular property should be returned unchanged",
                regularValue, context.getProperty(regularKey));

        // Verify that HOSTNAME key is handled case‑insensitively and returns a non‑null value
        String hostnameFromUpper = context.getProperty(CoreConstants.HOSTNAME_KEY);
        String hostnameFromLower = context.getProperty(CoreConstants.HOSTNAME_KEY.toLowerCase());

        assertNotNull("Hostname should not be null for HOSTNAME_KEY", hostnameFromUpper);
        assertEquals("Hostname lookup should be case‑insensitive",
                hostnameFromUpper, hostnameFromLower);
        assertFalse("Hostname should not be empty", hostnameFromUpper.isEmpty());
    }
}
