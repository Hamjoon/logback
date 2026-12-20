package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_getSystemProperties_13_SBDTest {

    @Test
    public void testGetSystemProperties() {
        // Obtain the properties via the method under test
        java.util.Properties fromHelper = OptionHelper.getSystemProperties();

        // Obtain the properties directly from the JDK
        java.util.Properties fromSystem = System.getProperties();

        // The helper should return the same instance as System.getProperties()
        assertSame("OptionHelper.getSystemProperties() should return the same Properties object as System.getProperties()", 
                   fromSystem, fromHelper);

        // The returned properties should contain a well‑known system property
        assertNotNull("The returned properties should contain the 'java.version' key", 
                      fromHelper.getProperty("java.version"));
    }
}
