package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StartEvent_getAttributes_1_STest {

    @Test
    public void testGetAttributes() {
        // Arrange – create a mock Attributes instance with predictable behaviour
        Attributes mockAttrs = Mockito.mock(Attributes.class);
        Mockito.when(mockAttrs.getLength()).thenReturn(2);
        Mockito.when(mockAttrs.getQName(0)).thenReturn("first");
        Mockito.when(mockAttrs.getValue(0)).thenReturn("one");
        Mockito.when(mockAttrs.getQName(1)).thenReturn("second");
        Mockito.when(mockAttrs.getValue(1)).thenReturn("two");

        // Mock a Locator – the implementation does not use it for this test
        Locator mockLocator = Mockito.mock(Locator.class);

        // ElementPath can be instantiated directly – an empty path is sufficient for this test
        ElementPath elementPath = new ElementPath();

        // Create the StartEvent under test.
        // The constructor signature is:
        // StartEvent(ElementPath, String elementName, String namespaceURI,
        //            String localName, Attributes attributes, Locator locator)
        // For the purpose of this test the namespaceURI, localName and locator can be dummy values.
        StartEvent event = new StartEvent(
                elementPath,
                "sampleElement",   // element name
                "",                // namespace URI (empty string)
                "",                // local name (empty string)
                mockAttrs,
                mockLocator
        );

        // Act – retrieve the attributes from the event
        Attributes attrsFromEvent = event.getAttributes();

        // Assert – the returned object should be the same instance we supplied
        assertSame(
                "StartEvent should return the exact Attributes instance supplied at construction",
                mockAttrs,
                attrsFromEvent
        );

        // Additional sanity checks on the mock to ensure the test is meaningful
        assertThat(attrsFromEvent.getLength(), is(2));
        assertThat(attrsFromEvent.getQName(0), is("first"));
        assertThat(attrsFromEvent.getValue(0), is("one"));
        assertThat(attrsFromEvent.getQName(1), is("second"));
        assertThat(attrsFromEvent.getValue(1), is("two"));
    }
}
