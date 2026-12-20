package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class StartEvent_toString_4_STest {

    @Test
    public void testToString() {
        // Mock the collaborators required by StartEvent
        ElementPath mockElementPath = mock(ElementPath.class);
        Attributes mockAttributes = mock(Attributes.class);
        Locator mockLocator = mock(Locator.class);

        // Configure the mock Attributes to return a single attribute "attr"="value"
        when(mockAttributes.getLength()).thenReturn(1);
        when(mockAttributes.getLocalName(0)).thenReturn("attr");
        when(mockAttributes.getValue(0)).thenReturn("value");
        // Some implementations also query getQName; provide a safe fallback
        when(mockAttributes.getQName(0)).thenReturn("attr");

        // Create the StartEvent instance under test
        StartEvent startEvent = new StartEvent(mockElementPath, "myElement", mockAttributes, mockLocator);

        // Invoke toString()
        String result = startEvent.toString();

        // Verify that the string representation contains the element name and the attribute
        assertThat(result, allOf(
                containsString("myElement"),
                containsString("attr"),
                containsString("value")
        ));
    }
}
