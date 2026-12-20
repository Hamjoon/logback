package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class OptionHelper_propertyLookup_7_STest {

    @Test
    public void testPropertyLookup() {
        // Create mock PropertyContainers
        PropertyContainer pc1 = mock(PropertyContainer.class);
        PropertyContainer pc2 = mock(PropertyContainer.class);

        // -----------------------------------------------------------------
        // 1. Key found in the first container – should return that value
        // -----------------------------------------------------------------
        when(pc1.getProperty("key1")).thenReturn("valueFromPc1");
        when(pc2.getProperty("key1")).thenReturn("valueFromPc2"); // should be ignored
        assertEquals("valueFromPc1", OptionHelper.propertyLookup("key1", pc1, pc2));

        // -----------------------------------------------------------------
        // 2. Key not in the first container but present in the second
        // -----------------------------------------------------------------
        when(pc1.getProperty("key2")).thenReturn(null);
        when(pc2.getProperty("key2")).thenReturn("valueFromPc2");
        assertEquals("valueFromPc2", OptionHelper.propertyLookup("key2", pc1, pc2));

        // -----------------------------------------------------------------
        // 3. Key absent from both containers – should return null
        // -----------------------------------------------------------------
        when(pc1.getProperty("key3")).thenReturn(null);
        when(pc2.getProperty("key3")).thenReturn(null);
        assertNull(OptionHelper.propertyLookup("key3", pc1, pc2));

        // -----------------------------------------------------------------
        // 4. Null key – the method is expected to throw NullPointerException
        // -----------------------------------------------------------------
        try {
            OptionHelper.propertyLookup(null, pc1, pc2);
            fail("Expected NullPointerException when key is null");
        } catch (NullPointerException e) {
            // expected exception
        }
    }
}
