package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

public class OptionHelper_propertyLookup_7_SBTest {

    @Test
    public void testPropertyLookup() {
        // --------------------------------------------------------------------
        // 1) Value found in the first PropertyContainer (pc1) – pc2 must not be consulted
        // --------------------------------------------------------------------
        PropertyContainer pc1 = Mockito.mock(PropertyContainer.class);
        PropertyContainer pc2 = Mockito.mock(PropertyContainer.class);

        Mockito.when(pc1.getProperty("key1")).thenReturn("valueFromPc1");
        // also set a system property to ensure it is *not* used when pc1 has a value
        System.setProperty("key1", "valueFromSystem");

        String result1 = OptionHelper.propertyLookup("key1", pc1, pc2);
        assertEquals("valueFromPc1", result1);
        // pc2 should never be called for this key
        Mockito.verify(pc2, Mockito.never()).getProperty(Mockito.anyString());

        // --------------------------------------------------------------------
        // 2) Value not in pc1 but present in the second PropertyContainer (pc2)
        // --------------------------------------------------------------------
        Mockito.when(pc1.getProperty("key2")).thenReturn(null);
        Mockito.when(pc2.getProperty("key2")).thenReturn("valueFromPc2");
        System.setProperty("key2", "valueFromSystem2");

        String result2 = OptionHelper.propertyLookup("key2", pc1, pc2);
        assertEquals("valueFromPc2", result2);
        // both containers should have been queried
        Mockito.verify(pc1).getProperty("key2");
        Mockito.verify(pc2).getProperty("key2");

        // --------------------------------------------------------------------
        // 3) Neither container supplies a value – fallback to a system property
        // --------------------------------------------------------------------
        Mockito.when(pc1.getProperty("key3")).thenReturn(null);
        Mockito.when(pc2.getProperty("key3")).thenReturn(null);
        System.setProperty("key3", "valueFromSystem3");

        String result3 = OptionHelper.propertyLookup("key3", pc1, pc2);
        assertEquals("valueFromSystem3", result3);

        // --------------------------------------------------------------------
        // Clean up the system properties we introduced
        // --------------------------------------------------------------------
        System.clearProperty("key1");
        System.clearProperty("key2");
        System.clearProperty("key3");
    }
}
