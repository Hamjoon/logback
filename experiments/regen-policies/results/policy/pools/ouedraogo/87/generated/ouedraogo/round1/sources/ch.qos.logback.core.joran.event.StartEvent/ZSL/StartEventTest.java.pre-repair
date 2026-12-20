package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Locator;

import static org.junit.Assert.*;

public class StartEventTest {

    /** Simple mutable Locator implementation used only for testing. */
    private static class SimpleLocator implements Locator {
        private int lineNumber;
        private int columnNumber;

        SimpleLocator(int lineNumber, int columnNumber) {
            this.lineNumber = lineNumber;
            this.columnNumber = columnNumber;
        }

        void setLineNumber(int lineNumber) {
            this.lineNumber = lineNumber;
        }

        void setColumnNumber(int columnNumber) {
            this.columnNumber = columnNumber;
        }

        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
        @Override public int getLineNumber() { return lineNumber; }
        @Override public int getColumnNumber() { return columnNumber; }
        @Override public int getCharacterOffset() { return -1; }
        @Override public String getEncoding() { return null; }
        @Override public String getXMLVersion() { return null; }
    }

    @Test
    public void constructorStoresElementPathAndAttributesSnapshot() {
        // ----- arrange -----
        ElementPath path = new ElementPath();
        path.push("root");
        path.push("child");

        AttributesImpl originalAttrs = new AttributesImpl();
        originalAttrs.addAttribute("", "id", "id", "CDATA", "123");
        originalAttrs.addAttribute("", "type", "type", "CDATA", "example");

        SimpleLocator locator = new SimpleLocator(10, 20);

        // ----- act -----
        StartEvent event = new StartEvent(path, "http://ns", "local", "qName", originalAttrs, locator);

        // ----- assert -----
        // elementPath reference should be the same object passed (no copy)
        assertSame("ElementPath reference should be stored as‑is", path, event.elementPath);

        // attributes snapshot must be independent of the original object
        Attributes attrsFromEvent = event.getAttributes();
        assertNotSame("Attributes snapshot must be a new instance", originalAttrs, attrsFromEvent);
        assertEquals("Number of attributes must match", originalAttrs.getLength(), attrsFromEvent.getLength());
        assertEquals("First attribute value must be preserved", "123",
                attrsFromEvent.getValue("id"));
        assertEquals("Second attribute value must be preserved", "example",
                attrsFromEvent.getValue("type"));

        // mutate originalAttrs after construction – snapshot must stay unchanged
        originalAttrs.addAttribute("", "new", "new", "CDATA", "value");
        assertEquals("Snapshot should not see newly added attribute", 2, attrsFromEvent.getLength());
    }

    @Test
    public void getAttributesReturnsAttributesImplWithCorrectContent() {
        // ----- arrange -----
        ElementPath path = new ElementPath();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "name", "name", "CDATA", "testName");
        SimpleLocator locator = new SimpleLocator(1, 1);

        // ----- act -----
        StartEvent event = new StartEvent(path, "", "", "testQName", attrs, locator);
        Attributes result = event.getAttributes();

        // ----- assert -----
        assertTrue("Result should be an instance of AttributesImpl", result instanceof AttributesImpl);
        assertEquals("Attribute name should be present", "testName", result.getValue("name"));
    }

    @Test
    public void toStringProducesExpectedFormat() {
        // ----- arrange -----
        ElementPath path = new ElementPath();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "a", "a", "CDATA", "1");
        attrs.addAttribute("", "b", "b", "CDATA", "2");
        SimpleLocator locator = new SimpleLocator(42, 7);

        StartEvent event = new StartEvent(path, "ns", "local", "myElement", attrs, locator);

        // ----- act -----
        String str = event.toString();

        // ----- assert -----
        // Expected pattern: StartEvent(myElement a="1" b="2")  [42,7]
        assertTrue("String should start with class name and opening parenthesis",
                str.startsWith("StartEvent(myElement"));
        assertTrue("String should contain first attribute formatted as a=\"1\"",
                str.contains("a=\"1\""));
        assertTrue("String should contain second attribute formatted as b=\"2\"",
                str.contains("b=\"2\""));
        assertTrue("String should end with line and column numbers in brackets",
                str.matches(".*\\[42,7\\]$"));
    }

    @Test
    public void toStringHandlesNoAttributesGracefully() {
        // ----- arrange -----
        ElementPath path = new ElementPath();
        AttributesImpl emptyAttrs = new AttributesImpl(); // no attributes
        SimpleLocator locator = new SimpleLocator(5, 15);

        StartEvent event = new StartEvent(path, "", "", "emptyTag", emptyAttrs, locator);

        // ----- act -----
        String result = event.toString();

        // ----- assert -----
        // Should contain just the qName and then the location info, no extra spaces for attributes
        assertEquals("StartEvent(emptyTag)  [5,15]", result);
    }

    @Test
    public void locatorChangesAreReflectedInToString() {
        // ----- arrange -----
        ElementPath path = new ElementPath();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "x", "x", "CDATA", "y");
        SimpleLocator locator = new SimpleLocator(3, 8);
        StartEvent event = new StartEvent(path, "", "", "tag", attrs, locator);

        // verify initial string
        String initial = event.toString();
        assertTrue(initial.endsWith("[3,8]"));

        // change locator values
        locator.setLineNumber(99);
        locator.setColumnNumber(100);

        // ----- act -----
        String afterChange = event.toString();

        // ----- assert -----
        assertTrue("toString should reflect updated locator values", afterChange.endsWith("[99,100]"));
    }
}
