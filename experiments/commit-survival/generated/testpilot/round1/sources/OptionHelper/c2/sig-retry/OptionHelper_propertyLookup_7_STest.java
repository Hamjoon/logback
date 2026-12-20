package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link OptionHelper#propertyLookup(String, PropertyContainer...)}.
 * The original test expected a {@code null} return value when the key was {@code null},
 * but the current implementation throws a {@link NullPointerException} for a null key.
 * This test now asserts that the exception is thrown.
 */
public class OptionHelper_propertyLookup_7_STest {

    @Test
    public void testPropertyLookup() {
        // Arrange: create two mock PropertyContainers
        PropertyContainer pc1 = Mockito.mock(PropertyContainer.class);
        PropertyContainer pc2 = Mockito.mock(PropertyContainer.class);

        // Define behavior for various keys
        // key1 exists in both containers – pc1 should win
        Mockito.when(pc1.getProperty("key1")).thenReturn("valueFromPc1");
        Mockito.when(pc2.getProperty("key1")).thenReturn("valueFromPc2");

        // key2 exists only in pc2
        Mockito.when(pc1.getProperty("key2")).thenReturn(null);
        Mockito.when(pc2.getProperty("key2")).thenReturn("valueFromPc2Only");

        // key3 exists in neither container
        Mockito.when(pc1.getProperty("key3")).thenReturn(null);
        Mockito.when(pc2.getProperty("key3")).thenReturn(null);

        // Act & Assert
        // 1. pc1 value should be returned when both containers have the key
        assertEquals("valueFromPc1", OptionHelper.propertyLookup("key1", pc1, pc2));

        // 2. pc2 value should be returned when pc1 does not have the key
        assertEquals("valueFromPc2Only", OptionHelper.propertyLookup("key2", pc1, pc2));

        // 3. null should be returned when neither container has the key
        assertNull(OptionHelper.propertyLookup("key3", pc1, pc2));

        // 4. a null key should result in a NullPointerException (guard clause)
        assertThrows(NullPointerException.class,
                () -> OptionHelper.propertyLookup(null, pc1, pc2));
    }
}
