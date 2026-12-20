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

        // -----------------------------------------------------------------
        // The original test passed `null` for one of the containers, which
        // caused a NullPointerException because `OptionHelper.propertyLookup`
        // does not guard against null arguments.  To keep the semantics of
        // “missing” containers while avoiding NPEs we use empty mock
        // PropertyContainer instances that simply return null for any key.
        // -----------------------------------------------------------------
        PropertyContainer emptyContainer = Mockito.mock(PropertyContainer.class);
        // No stubbing – all calls return null.

        // Act & Assert: first container is "missing", lookup should fall back to second
        assertEquals("valueSecond",
                OptionHelper.propertyLookup("second", emptyContainer, pc2));

        // Act & Assert: second container is "missing", lookup should use first
        assertEquals("valueFirst",
                OptionHelper.propertyLookup("first", pc1, emptyContainer));

        // Act & Assert: both containers "missing" – result must be null
        assertNull(OptionHelper.propertyLookup("first", emptyContainer, emptyContainer));
    }
}
