package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import org.junit.Assume;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class OptionHelper_propertyLookup_7_SBTest {

    @Test
    public void testPropertyLookup() {
        // --------------------------------------------------------------------
        // 1. pc1 overrides pc2
        // --------------------------------------------------------------------
        PropertyContainer pc1 = Mockito.mock(PropertyContainer.class);
        PropertyContainer pc2 = Mockito.mock(PropertyContainer.class);
        Mockito.when(pc1.getProperty("key1")).thenReturn("valueFromPc1");
        Mockito.when(pc2.getProperty("key1")).thenReturn("valueFromPc2");

        String result1 = OptionHelper.propertyLookup("key1", pc1, pc2);
        assertEquals("valueFromPc1", result1);

        // --------------------------------------------------------------------
        // 2. pc1 returns null, pc2 supplies the value
        // --------------------------------------------------------------------
        Mockito.when(pc1.getProperty("key2")).thenReturn(null);
        Mockito.when(pc2.getProperty("key2")).thenReturn("valueFromPc2Only");

        String result2 = OptionHelper.propertyLookup("key2", pc1, pc2);
        assertEquals("valueFromPc2Only", result2);

        // --------------------------------------------------------------------
        // 3. Both containers return null → fallback to a System property
        // --------------------------------------------------------------------
        String sysKey = "optionHelper.test.sysProp";
        String sysValue = "systemValue";
        System.setProperty(sysKey, sysValue);
        try {
            Mockito.when(pc1.getProperty(sysKey)).thenReturn(null);
            Mockito.when(pc2.getProperty(sysKey)).thenReturn(null);

            String result3 = OptionHelper.propertyLookup(sysKey, pc1, pc2);
            assertEquals(sysValue, result3);
        } finally {
            System.clearProperty(sysKey);
        }

        // --------------------------------------------------------------------
        // 4. No container value, no system property → fallback to an environment variable
        // --------------------------------------------------------------------
        // Use a common env variable that is very likely to exist on most platforms.
        String envKey = "PATH";
        String envValue = System.getenv(envKey);
        Assume.assumeTrue("Environment variable PATH must be defined for this part of the test", envValue != null);

        Mockito.when(pc1.getProperty(envKey)).thenReturn(null);
        Mockito.when(pc2.getProperty(envKey)).thenReturn(null);

        String result4 = OptionHelper.propertyLookup(envKey, pc1, pc2);
        assertEquals(envValue, result4);
    }
}
