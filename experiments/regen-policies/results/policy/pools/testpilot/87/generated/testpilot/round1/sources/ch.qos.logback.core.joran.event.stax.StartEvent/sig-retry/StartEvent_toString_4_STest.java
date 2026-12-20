package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.Location;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Iterator;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StartEvent_toString_4_STest {

    @Test
    public void testToString() {
        // Arrange: create a StartEvent with known values
        String elementName = "testElement";

        // Mock the ElementPath – its toString() will be used in the output
        ElementPath elementPath = Mockito.mock(ElementPath.class);
        Mockito.when(elementPath.toString()).thenReturn("MockElementPath");

        // Mock an empty iterator of Attribute – we do not need any real attributes for this test
        @SuppressWarnings("unchecked")
        Iterator<Attribute> attributeIterator = (Iterator<Attribute>) Mockito.mock(Iterator.class);
        Mockito.when(attributeIterator.hasNext()).thenReturn(false);

        // Mock a Location – its toString() may be part of the output
        Location location = Mockito.mock(Location.class);
        Mockito.when(location.toString()).thenReturn("MockLocation");

        // Build the StartEvent using the constructor signature required by the class
        StartEvent startEvent = new StartEvent(elementPath, elementName, attributeIterator, location);

        // Act: obtain the string representation
        String result = startEvent.toString();

        // Assert: the result should contain the supplied name and the mocked elementPath
        assertNotNull("toString() must not return null", result);
        assertThat("toString() should contain the element name and elementPath",
                result, allOf(
                        containsString(elementName),
                        containsString("MockElementPath")
                ));
    }
}
