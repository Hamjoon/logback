package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import org.junit.Test;
import java.util.Properties;
import static org.junit.Assert.*;

import org.mockito.Mockito;

/**
 * Tests for {@link ContextUtil#addProperties(Properties)}.
 */
public class ContextUtil_addProperties_1_STest {

    @Test
    public void testAddProperties() {
        // --- arrange ---------------------------------------------------------
        // Preserve original system properties so we can restore them later
        String[] keys = {
                CoreConstants.CONFIG_FILE_PROPERTY,
                CoreConstants.DEBUG_PROPERTY,
                CoreConstants.STATUS_LISTENER_CLASS
        };
        String[] originalValues = new String[keys.length];
        for (int i = 0; i < keys.length; i++) {
            originalValues[i] = System.getProperty(keys[i]);
        }

        // Set test system properties
        System.setProperty(CoreConstants.CONFIG_FILE_PROPERTY, "test-config.xml");
        System.setProperty(CoreConstants.DEBUG_PROPERTY, "true");
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS, "com.example.MyStatusListener");

        // Mock a Context that returns a known name
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getName()).thenReturn("myTestContext");
        ContextUtil.setContext(mockContext);

        Properties props = new Properties();

        try {
            // --- act -----------------------------------------------------------
            ContextUtil.addProperties(props);

            // --- assert --------------------------------------------------------
            // System‑property based entries
            assertEquals("test-config.xml",
                    props.getProperty(CoreConstants.CONFIG_FILE_PROPERTY));
            assertEquals("true",
                    props.getProperty(CoreConstants.DEBUG_PROPERTY));
            assertEquals("com.example.MyStatusListener",
                    props.getProperty(CoreConstants.STATUS_LISTENER_CLASS));

            // Context name entry
            assertEquals("myTestContext",
                    props.getProperty(CoreConstants.CONTEXT_NAME_PROPERTY));

            // No unexpected keys should be present
            assertEquals(4, props.size());
        } finally {
            // --- cleanup --------------------------------------------------------
            // Restore original system properties
            for (int i = 0; i < keys.length; i++) {
                if (originalValues[i] != null) {
                    System.setProperty(keys[i], originalValues[i]);
                } else {
                    System.clearProperty(keys[i]);
                }
            }
            // Reset the static context to avoid leaking the mock
            ContextUtil.setContext(null);
        }
    }
}
