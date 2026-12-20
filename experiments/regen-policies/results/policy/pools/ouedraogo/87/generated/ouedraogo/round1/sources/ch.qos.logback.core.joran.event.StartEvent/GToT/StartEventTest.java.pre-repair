package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Locator;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StartEventTest {

    /**
     * Simple {@link Locator} implementation used only for testing.
     */
    private static class SimpleLocator implements Locator {
        private final int lineNumber;
        private final int columnNumber;

        SimpleLocator(int lineNumber, int columnNumber) {
            this.lineNumber = lineNumber;
            this.columnNumber = columnNumber;
        }

        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
        @Override public int getLineNumber() { return lineNumber; }
        @Override public int getColumnNumber() { return columnNumber; }
        @Override public int getCharacterOffset() { return -1; }
        @Override public void setPublicId(String publicId) {}
        @Override public void setSystemId(String systemId) {}
        @Override public void setLineNumber(int lineNumber) {}
        @Override public void setColumnNumber(int columnNumber) {}
        @Override public void setCharacterOffset(int offset) {}
    }

    /**
     * Helper method to create a {@link StartEvent} with the supplied attributes.
     */
    private StartEvent createStartEvent(Attributes attrs) {
        ElementPath elementPath = new ElementPath();
        return new StartEvent(
                elementPath,
                "http://example.com/ns",
                "local",
                "qName",
                attrs,
                new SimpleLocator(10, 20)
        );
    }

    // ----------------------------------------------------------------------
    //  Basic functionality tests
    // ----------------------------------------------------------------------

    @Test
    public void testGetAttributesReturnsAttributesImpl() {
        AttributesImpl original = new AttributesImpl();
        original.addAttribute("", "id", "id", "CDATA", "123");
        StartEvent ev = createStartEvent(original);

        Attributes returned = ev.getAttributes();
        assertNotNull(returned);
        assertTrue(returned instanceof AttributesImpl);
        assertEquals("123", returned.getValue("id"));
    }

    @Test
    public void testConstructorCopiesAttributes() {
        AttributesImpl original = new AttributesImpl();
        original.addAttribute("", "name", "name", "CDATA", "first");
        StartEvent ev = createStartEvent(original);

        // modify original after construction
        original.setValue(0, "second");

        // the event must still hold the original value ("first")
        assertEquals("first", ev.getAttributes().getValue("name"));
    }

    @Test
    public void testElementPathIsStored() {
        ElementPath path = new ElementPath();
        path.push("root");
        path.push("child");
        StartEvent ev = new StartEvent(
                path,
                "ns",
                "local",
                "qName",
                new AttributesImpl(),
                new SimpleLocator(1, 1)
        );

        assertSame(path, ev.elementPath);
        assertEquals(2, ev.elementPath.size());
        assertEquals("child", ev.elementPath.peekLast());
    }

    // ----------------------------------------------------------------------
    //  toString() tests
    // ----------------------------------------------------------------------

    @Test
    public void testToStringWithNoAttributes() {
        StartEvent ev = createStartEvent(new AttributesImpl());

        // Expected format: StartEvent(qName)  [line,column]
        String expected = "StartEvent(qName)  [10,20]";
        assertEquals(expected, ev.toString());
    }

    @Test
    public void testToStringWithMultipleAttributes() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "a", "a", "CDATA", "valueA");
        attrs.addAttribute("", "b", "b", "CDATA", "valueB");
        StartEvent ev = createStartEvent(attrs);

        // Order of attributes in the string follows the order in the Attributes object.
        String result = ev.toString();
        assertThat(result, startsWith("StartEvent(qName)"));
        assertThat(result, containsString(" a=\"valueA\""));
        assertThat(result, containsString(" b=\"valueB\""));
        assertThat(result, endsWith("[10,20]"));
    }

    @Test
    public void testToStringEscapesSpecialCharactersInAttributeValues() {
        // AttributesImpl does not perform XML escaping; the class simply appends the raw value.
        // This test ensures that the raw value is present (escaping is not the responsibility of StartEvent).
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "c", "c", "CDATA", "value with spaces & < > \" '");
        StartEvent ev = createStartEvent(attrs);

        String result = ev.toString();
        assertThat(result, containsString("c=\"value with spaces & < > \" '\""));
    }

    // ----------------------------------------------------------------------
    //  Edge‑case / exception tests
    // ----------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testConstructorThrowsWhenAttributesIsNull() {
        // AttributesImpl constructor expects a non‑null argument; passing null should NPE.
        createStartEvent(null);
    }

    @Test
    public void testAttributesWithEmptyLocalName() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", "", "CDATA", "emptyLocal");
        StartEvent ev = createStartEvent(attrs);

        String result = ev.toString();
        // The empty local name should still appear before the = sign.
        assertThat(result, containsString("=\"emptyLocal\""));
    }

    @Test
    public void testAttributesWithZeroLength() {
        // AttributesImpl with length zero should not cause any issues.
        AttributesImpl attrs = new AttributesImpl();
        StartEvent ev = createStartEvent(attrs);
        assertEquals(0, ev.getAttributes().getLength());
        assertEquals("StartEvent(qName)  [10,20]", ev.toString());
    }
}
