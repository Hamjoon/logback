package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class OptionHelper_propertyLookup_7_SBTest {

    @Test
    public void testPropertyLookup() {
        // ----- arrange ---------------------------------------------------------
        PropertyContainer pc1 = Mockito.mock(PropertyContainer.class);
        PropertyContainer pc2 = Mockito.mock(PropertyContainer.class);

        // key that is found in pc1
        Mockito.when(pc1.getProperty("pc1.key")).thenReturn("pc1Value");
        Mockito.when(pc2.getProperty(Mockito.anyString())).thenReturn(null);

        // key that is not in pc1 but is in pc2
        Mockito.when(pc1.getProperty("pc2.key")).thenReturn(null);
        Mockito.when(pc2.getProperty("pc2.key")).thenReturn("pc2Value");

        // key that is not in either container but is a system property
        String sysKey = "sys.prop.key";
        String sysValue = "systemValue";
        System.setProperty(sysKey, sysValue);
        Mockito.when(pc1.getProperty(sysKey)).thenReturn(null);
        Mockito.when(pc2.getProperty(sysKey)).thenReturn(null);

        // key that is not in containers nor system properties but is an env variable
        // Most OSes define PATH; we fall back to it.
        String envKey = "PATH";
        String envValue = System.getenv(envKey);
        assertNotNull("Test environment must contain a PATH variable", envValue);
        Mockito.when(pc1.getProperty(envKey)).thenReturn(null);
        Mockito.when(pc2.getProperty(envKey)).thenReturn(null);
        System.clearProperty(envKey); // ensure it is not a system property

        // key that is nowhere
        String missingKey = "missing.key.12345";
        Mockito.when(pc1.getProperty(missingKey)).thenReturn(null);
        Mockito.when(pc2.getProperty(missingKey)).thenReturn(null);
        System.clearProperty(missingKey);

        // ----- act & assert ----------------------------------------------------
        // 1. value from pc1
        assertEquals("pc1Value",
                OptionHelper.propertyLookup("pc1.key", pc1, pc2));

        // 2. value from pc2 when pc1 does not have it
        assertEquals("pc2Value",
                OptionHelper.propertyLookup("pc2.key", pc1, pc2));

        // 3. value from system property when containers miss it
        assertEquals(sysValue,
                OptionHelper.propertyLookup(sysKey, pc1, pc2));

        // 4. value from environment when everything else misses
        assertEquals(envValue,
                OptionHelper.propertyLookup(envKey, pc1, pc2));

        // 5. null when key cannot be resolved anywhere
        assertNull(OptionHelper.propertyLookup(missingKey, pc1, pc2));

        // ----- cleanup ---------------------------------------------------------
        System.clearProperty(sysKey);
    }
}
