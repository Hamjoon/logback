package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StartEvent_toString_4_STest {

    @Test
    public void testToString() {
        // Arrange: create a StartEvent with known values
        String elementName = "testElement";

        Attributes attributes = Mockito.mock(Attributes.class);
        Mockito.when(attributes.toString()).thenReturn("MockAttributes");

        ElementPath elementPath = Mockito.mock(ElementPath.class);
        Mockito.when(elementPath.toString()).thenReturn("MockElementPath");

        StartEvent startEvent = new StartEvent(elementName, attributes, elementPath);

        // Act: obtain the string representation
        String result = startEvent.toString();

        // Assert: the result should contain the supplied name and the mocked toString values
        assertNotNull("toString() must not return null", result);
        assertThat("toString() should contain the element name, attributes and elementPath",
                result, allOf(
                        containsString(elementName),
                        containsString("MockAttributes"),
                        containsString("MockElementPath")
                ));
    }
}
