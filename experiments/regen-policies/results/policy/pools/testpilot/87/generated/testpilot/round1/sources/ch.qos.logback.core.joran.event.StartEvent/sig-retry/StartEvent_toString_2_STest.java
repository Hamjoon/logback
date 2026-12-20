package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import java.util.HashMap;
import java.util.Map;

public class StartEvent_toString_2_STest {

    @Test
    public void testToString() {
        // Arrange: mock an ElementPath whose toString() returns a known value
        ElementPath mockPath = Mockito.mock(ElementPath.class);
        Mockito.when(mockPath.toString()).thenReturn("mockPath");

        // Mock Attributes to contain a single entry foo=bar
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        Mockito.when(mockAttributes.getLength()).thenReturn(1);
        Mockito.when(mockAttributes.getLocalName(0)).thenReturn("foo");
        Mockito.when(mockAttributes.getValue(0)).thenReturn("bar");

        // Mock Locator (not used in toString, but required by the constructor)
        Locator mockLocator = Mockito.mock(Locator.class);

        // Act: create the StartEvent and obtain its string representation
        // The constructor signature is:
        // StartEvent(ElementPath elementPath,
        //            String name,
        //            String namespaceURI,
        //            String prefix,
        //            Attributes attributes,
        //            Locator locator)
        StartEvent event = new StartEvent(
                mockPath,
                "element",          // name
                "",                 // namespaceURI
                "",                 // prefix
                mockAttributes,
                mockLocator
        );
        String result = event.toString();

        // Assert: the result should contain the class name, the mocked path and the attribute entry
        assertThat(result, Matchers.allOf(
                Matchers.containsString("StartEvent"),
                Matchers.containsString("mockPath"),
                Matchers.containsString("foo=bar")
        ));
    }
}
