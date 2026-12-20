package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.helpers.LocatorImpl;

import static org.junit.Assert.*;

public class StartEventTest {

    /** Helper to create a simple Locator with given line/column numbers. */
    private LocatorImpl makeLocator(int line, int column) {
        LocatorImpl loc = new LocatorImpl();
        loc.setLineNumber(line);
        loc.setColumnNumber(column);
        return loc;
    }

    /** Helper to create an AttributesImpl from parallel name/value arrays. */
    private AttributesImpl makeAttributes(String[] names, String[] values) {
        AttributesImpl attrs = new AttributesImpl();
        for (int i = 0; i < names.length; i++) {
            // use empty namespace and empty qName for simplicity
            attrs.addAttribute("", names[i], names[i], "CDATA", values[i]);
        }
        return attrs;
    }

    /** -----------------------------------------------------------------
     *  1. Basic test for getAttributes()
     * ----------------------------------------------------------------- */
    @Test
    public void testGetAttributesReturnsCopy() {
        String[] names = {"attr1", "attr2"};
        String[] values = {"value1", "value2"};
        AttributesImpl original = makeAttributes(names, values);
        LocatorImpl locator = makeLocator(10, 20);
        ElementPath path = new ElementPath();

        StartEvent event = new StartEvent(path, "ns", "local", "qName", original, locator);

        Attributes attrsFromEvent = event.getAttributes();
        assertNotNull(attrsFromEvent);
        assertTrue(attrsFromEvent instanceof AttributesImpl);
        // verify length and content
        assertEquals(2, attrsFromEvent.getLength());
        for (int i = 0; i < names.length; i++) {
            assertEquals(names[i], attrsFromEvent.getLocalName(i));
            assertEquals(values[i], attrsFromEvent.getValue(i));
        }

        // modify original after construction – should NOT affect the event's attributes
        original.addAttribute("", "attr3", "attr3", "CDATA", "value3");
        assertEquals(2, attrsFromEvent.getLength());
    }

    /** -----------------------------------------------------------------
     *  2. toString() with a couple of attributes
     * ----------------------------------------------------------------- */
    @Test
    public void testToStringWithAttributes() {
        String[] names = {"id", "type"};
        String[] values = {"123", "example"};
        AttributesImpl attrs = makeAttributes(names, values);
        LocatorImpl locator = makeLocator(5, 8);
        ElementPath path = new ElementPath();

        StartEvent event = new StartEvent(path, "uri", "localName", "myElement", attrs, locator);

        String result = event.toString();

        // Expected format: StartEvent(qName attrName="value" ... )  [line,column]
        assertTrue(result.startsWith("StartEvent(myElement"));
        // each attribute appears exactly once
        for (int i = 0; i < names.length; i++) {
            String expectedFragment = names[i] + "=\"" + values[i] + "\"";
            assertTrue("Missing attribute fragment: " + expectedFragment, result.contains(expectedFragment));
        }
        // locator part
        assertTrue(result.endsWith("[5,8]"));
    }

    /** -----------------------------------------------------------------
     *  3. toString() when there are no attributes (empty AttributesImpl)
     * ----------------------------------------------------------------- */
    @Test
    public void testToStringWithoutAttributes() {
        AttributesImpl emptyAttrs = new AttributesImpl(); // length 0
        LocatorImpl locator = makeLocator(1, 1);
        ElementPath path = new ElementPath();

        StartEvent event = new StartEvent(path, "", "", "emptyElem", emptyAttrs, locator);

        String result = event.toString();

        // Should contain only the qName and locator, no extra spaces for attributes
        assertEquals("StartEvent(emptyElem)  [1,1]", result);
    }

    /** -----------------------------------------------------------------
     *  4. Constructor should throw NPE when attributes argument is null
     * ----------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testConstructorNullAttributesThrowsNPE() {
        LocatorImpl locator = makeLocator(2, 3);
        ElementPath path = new ElementPath();

        // Passing null for Attributes triggers AttributesImpl(null) → NPE
        new StartEvent(path, "ns", "local", "qName", null, locator);
    }

    /** -----------------------------------------------------------------
     *  5. Constructor should throw NPE when locator argument is null
     * ----------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testConstructorNullLocatorThrowsNPE() {
        AttributesImpl attrs = makeAttributes(new String[]{"a"}, new String[]{"b"});
        ElementPath path = new ElementPath();

        // Passing null for Locator leads to later NPE in toString, but constructor
        // stores it directly; we assert NPE occurs when accessing it (e.g., toString)
        StartEvent event = new StartEvent(path, "ns", "local", "qName", attrs, null);
        // trigger usage of locator
        event.toString();
    }
}
