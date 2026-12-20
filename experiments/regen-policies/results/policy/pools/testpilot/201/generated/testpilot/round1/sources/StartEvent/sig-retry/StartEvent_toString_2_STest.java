package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

/**
 * Test for {@link StartEvent#toString()}.
 */
public class StartEvent_toString_2_STest {

    @Test
    public void testToString() {
        // Arrange: mock an ElementPath and define its toString representation
        ElementPath mockPath = Mockito.mock(ElementPath.class);
        Mockito.when(mockPath.toString()).thenReturn("myElementPath");

        // Mock the Locator to provide line/column numbers
        int lineNumber = 42;
        int columnNumber = 7;
        Locator mockLocator = Mockito.mock(Locator.class);
        Mockito.when(mockLocator.getLineNumber()).thenReturn(lineNumber);
        Mockito.when(mockLocator.getColumnNumber()).thenReturn(columnNumber);

        // Mock Attributes (no specific behaviour needed for this test)
        Attributes mockAttributes = Mockito.mock(Attributes.class);

        // Act: create the event and obtain its string representation
        StartEvent event = new StartEvent(
                mockPath,
                "elemName",          // element name
                "namespaceURI",      // namespace URI
                "prefix",            // prefix
                mockAttributes,
                mockLocator
        );
        String result = event.toString();

        // Assert: the result is non‑null and contains the expected fragments
        assertNotNull("toString() must not return null", result);
        assertThat(result, Matchers.allOf(
                Matchers.containsString("StartEvent"),
                Matchers.containsString("myElementPath"),
                Matchers.containsString(String.valueOf(lineNumber)),
                Matchers.containsString(String.valueOf(columnNumber))
        ));
    }
}
