package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class StartEventTest {

    /**
     * Helper creates a mock {@link Locator} that returns the supplied line/column numbers.
     */
    private Locator mockLocator(final int line, final int column) {
        Locator locator = mock(Locator.class);
        when(locator.getLineNumber()).thenReturn(line);
        when(locator.getColumnNumber()).thenReturn(column);
        return locator;
    }

    @Test
    public void constructor_ShouldCopyAttributesAndPreserveElementPath() {
        // ----- arrange -----
        ElementPath path = new ElementPath("root/child");
        AttributesImpl originalAttrs = new AttributesImpl();
        originalAttrs.addAttribute("", "attr1", "attr1", "CDATA", "value1");
        originalAttrs.addAttribute("", "attr2", "attr2", "CDATA", "value2");

        Locator locator = mockLocator(42, 7);

        // ----- act -----
        StartEvent event = new StartEvent(
                path,
                "http://example.com/ns",
                "localName",
                "qName",
                originalAttrs,
                locator
        );

        // ----- assert -----
        // elementPath must be the same reference (the class stores it directly)
        assertSame("ElementPath reference should be preserved", path, event.elementPath);

        // attributes must be a *copy* – the stored instance is not the same as the original
        assertNotSame("Attributes instance should be copied", originalAttrs, event.getAttributes());

        // but the copy must contain the same data
        Attributes stored = event.getAttributes();
        assertEquals("Attribute count must match", originalAttrs.getLength(), stored.getLength());

        for (int i = 0; i < stored.getLength(); i++) {
            assertEquals("Local name should match",
                    originalAttrs.getLocalName(i), stored.getLocalName(i));
            assertEquals("Value should match",
                    originalAttrs.getValue(i), stored.getValue(i));
        }

        // modifying the original after construction must NOT affect the event
        originalAttrs.addAttribute("", "attr3", "attr3", "CDATA", "value3");
        assertEquals("Stored attributes must remain unchanged after original is mutated",
                2, event.getAttributes().getLength());
    }

    @Test
    public void getAttributes_ShouldReturnAttributesImplementingInterface() {
        // ----- arrange -----
        ElementPath path = new ElementPath();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "name", "name", "CDATA", "john");
        Locator locator = mockLocator(1, 1);

        // ----- act -----
        StartEvent event = new StartEvent(path, "", "", "elem", attrs, locator);
        Attributes returned = event.getAttributes();

        // ----- assert -----
        assertThat(returned, instanceOf(Attributes.class));
        assertEquals("Single attribute should be present", 1, returned.getLength());
        assertEquals("Attribute name must be 'name'", "name", returned.getLocalName(0));
        assertEquals("Attribute value must be 'john'", "john", returned.getValue(0));
    }

    @Test
    public void toString_WithMultipleAttributes_ShouldFormatCorrectly() {
        // ----- arrange -----
        ElementPath path = new ElementPath();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "first", "first", "CDATA", "1");
        attrs.addAttribute("", "second", "second", "CDATA", "2");
        Locator locator = mockLocator(10, 20);

        StartEvent event = new StartEvent(path, "", "", "myElement", attrs, locator);

        // ----- act -----
        String result = event.toString();

        // ----- assert -----
        // Expected format:
        // StartEvent(myElement first="1" second="2")  [10,20]
        String expected = "StartEvent(myElement first=\"1\" second=\"2\")  [10,20]";
        assertEquals("toString should match the expected format with attributes", expected, result);
    }

    @Test
    public void toString_WithNoAttributes_ShouldOmitAttributeSection() {
        // ----- arrange -----
        ElementPath path = new ElementPath();
        AttributesImpl emptyAttrs = new AttributesImpl(); // no attributes added
        Locator locator = mockLocator(5, 15);

        StartEvent event = new StartEvent(path, "", "", "emptyElem", emptyAttrs, locator);

        // ----- act -----
        String result = event.toString();

        // ----- assert -----
        // Expected format: StartEvent(emptyElem)  [5,15]
        String expected = "StartEvent(emptyElem)  [5,15]";
        assertEquals("toString should correctly handle empty attribute list", expected, result);
    }

    @Test
    public void toString_WithNegativeLocatorValues_ShouldDisplayThemAsIs() {
        // ----- arrange -----
        ElementPath path = new ElementPath();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "a", "a", "CDATA", "val");
        Locator locator = mockLocator(-1, -1);

        StartEvent event = new StartEvent(path, "", "", "negLoc", attrs, locator);

        // ----- act -----
        String result = event.toString();

        // ----- assert -----
        String expected = "StartEvent(negLoc a=\"val\")  [-1,-1]";
        assertEquals("toString must show locator values even if they are negative", expected, result);
    }
}
