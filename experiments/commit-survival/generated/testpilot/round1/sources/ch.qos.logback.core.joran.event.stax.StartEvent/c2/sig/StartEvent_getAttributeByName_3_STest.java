package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class StartEvent_getAttributeByName_3_STest {

    @Test
    public void testGetAttributeByName() {
        // Arrange – create a mock Attributes that returns a known value for a given name
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        Mockito.when(mockAttributes.getValue("existing")).thenReturn("value123");
        Mockito.when(mockAttributes.getValue("absent")).thenReturn(null);

        // ElementPath is not used by getAttributeByName, so a simple mock is sufficient
        ElementPath mockPath = Mockito.mock(ElementPath.class);

        // Create the StartEvent with the mocked dependencies
        StartEvent startEvent = new StartEvent(mockPath, mockAttributes);

        // Act & Assert – existing attribute should be returned correctly
        String resultExisting = startEvent.getAttributeByName("existing");
        assertEquals("value123", resultExisting);

        // Act & Assert – unknown attribute should yield null
        String resultAbsent = startEvent.getAttributeByName("absent");
        assertNull(resultAbsent);
    }
}
