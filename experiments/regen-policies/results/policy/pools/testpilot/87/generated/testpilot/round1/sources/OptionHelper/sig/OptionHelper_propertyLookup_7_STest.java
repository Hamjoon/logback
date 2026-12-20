package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class OptionHelper_propertyLookup_7_STest {

    @Test
    public void testPropertyLookup() {
        // Arrange: create two mock PropertyContainers
        PropertyContainer pc1 = Mockito.mock(PropertyContainer.class);
        PropertyContainer pc2 = Mockito.mock(PropertyContainer.class);

        // Define behavior for the mocks
        Mockito.when(pc1.getProperty("first")).thenReturn("valueFirst");
        Mockito.when(pc2.getProperty("second")).thenReturn("valueSecond");
        // For any other key the default Mockito behavior is to return null

        // Act & Assert: key found in the first container
        assertEquals("valueFirst",
                OptionHelper.propertyLookup("first", pc1, pc2));

        // Act & Assert: key found only in the second container
        assertEquals("valueSecond",
                OptionHelper.propertyLookup("second", pc1, pc2));

        // Act & Assert: key not present in either container
        assertNull(OptionHelper.propertyLookup("absent", pc1, pc2));

        // Act & Assert: first container is null, lookup should fall back to second
        assertEquals("valueSecond",
                OptionHelper.propertyLookup("second", null, pc2));

        // Act & Assert: second container is null, lookup should use first
        assertEquals("valueFirst",
                OptionHelper.propertyLookup("first", pc1, null));

        // Act & Assert: both containers null – result must be null
        assertNull(OptionHelper.propertyLookup("first", null, null));
    }
}
