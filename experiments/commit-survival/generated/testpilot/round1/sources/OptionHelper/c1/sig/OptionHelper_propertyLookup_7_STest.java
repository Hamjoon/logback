package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class OptionHelper_propertyLookup_7_STest {

    @Test
    public void testPropertyLookup() {
        // arrange – set a system property that will be used as a fallback
        System.setProperty("sysKey", "sysValue");

        // create two mock PropertyContainer instances
        PropertyContainer pc1 = Mockito.mock(PropertyContainer.class);
        PropertyContainer pc2 = Mockito.mock(PropertyContainer.class);

        // pc1 has precedence over pc2
        Mockito.when(pc1.getProperty("key1")).thenReturn("valueFromPc1");
        Mockito.when(pc2.getProperty("key1")).thenReturn("valueFromPc2");

        // key only present in pc2
        Mockito.when(pc2.getProperty("key2")).thenReturn("valueOnlyInPc2");

        // act & assert – key found in pc1 (highest priority)
        assertEquals("valueFromPc1",
                OptionHelper.propertyLookup("key1", pc1, pc2));

        // act & assert – key not in pc1 but in pc2
        assertEquals("valueOnlyInPc2",
                OptionHelper.propertyLookup("key2", pc1, pc2));

        // act & assert – key not in either container, fallback to system property
        assertEquals("sysValue",
                OptionHelper.propertyLookup("sysKey", pc1, pc2));

        // act & assert – null key should yield null without invoking containers
        assertNull(OptionHelper.propertyLookup(null, pc1, pc2));

        // clean up the system property to avoid side‑effects on other tests
        System.clearProperty("sysKey");
    }
}
