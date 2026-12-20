package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.Test;

import java.util.Properties;

import static org.junit.Assert.*;

import org.mockito.Mockito;

/**
 * Tests for {@link ContextUtil#addProperties(Properties)}.
 *
 * This version of the test avoids using constants that are not present in the
 * version of Logback bundled with the kata and works with the non‑static
 * {@code ContextUtil} API that the project provides.
 */
public class ContextUtil_addProperties_1_STest {

    @Test
    public void testAddProperties() {
        // -----------------------------------------------------------------
        // arrange – preserve original system properties so we can restore them
        // -----------------------------------------------------------------
        String[] keys = {
                "logback.configurationFile",
                "logback.debug",
                "logback.statusListenerClass"
        };
        String[] originalValues = new String[keys.length];
        for (int i = 0; i < keys.length; i++) {
            originalValues[i] = System.getProperty(keys[i]);
        }

        // set test system properties
        System.setProperty("logback.configurationFile", "test-config.xml");
        System.setProperty("logback.debug", "true");
        System.setProperty("logback.statusListenerClass", "com.example.MyStatusListener");

        // mock a Context that returns a known name
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getName()).thenReturn("myTestContext");

        // create the ContextUtil instance that works with the mocked context
        ContextUtil contextUtil = new ContextUtil(mockContext);

        Properties props = new Properties();

        try {
            // -----------------------------------------------------------------
            // act – add the properties
            // -----------------------------------------------------------------
            contextUtil.addProperties(props);

            // -----------------------------------------------------------------
            // assert – verify that the expected entries are present
            // -----------------------------------------------------------------
            // system‑property based entries
            assertEquals("test-config.xml",
                    props.getProperty("logback.configurationFile"));
            assertEquals("true",
                    props.getProperty("logback.debug"));
            assertEquals("com.example.MyStatusListener",
                    props.getProperty("logback.statusListenerClass"));

            // context name entry
            assertEquals("myTestContext",
                    props.getProperty("logback.contextName"));

            // no unexpected keys should be present (3 system props + 1 context name)
            assertEquals(4, props.size());
        } finally {
            // -----------------------------------------------------------------
            // cleanup – restore original system properties
            // -----------------------------------------------------------------
            for (int i = 0; i < keys.length; i++) {
                if (originalValues[i] != null) {
                    System.setProperty(keys[i], originalValues[i]);
                } else {
                    System.clearProperty(keys[i]);
                }
            }
            // No static state to reset because we used an instance of ContextUtil
        }
    }
}
