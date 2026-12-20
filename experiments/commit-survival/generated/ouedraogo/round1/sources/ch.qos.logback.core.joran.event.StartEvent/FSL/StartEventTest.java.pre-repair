package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.helpers.LocatorImpl;

import static org.junit.Assert.*;

public class StartEventTest {

    /**
     * Verify that the constructor creates a defensive copy of the supplied {@link Attributes}.
     * Modifying the original {@link AttributesImpl} after construction must not affect the
     * {@link StartEvent#getAttributes()} view.
     */
    @Test
    public void constructorCopiesAttributes() {
        // original attribute set with a single attribute
        AttributesImpl originalAttrs = new AttributesImpl();
        originalAttrs.addAttribute("", "id", "id", "CDATA", "123");

        // simple locator
        LocatorImpl locator = new LocatorImpl();
        locator.setLineNumber(10);
        locator.setColumnNumber(20);

        // element path (not used by the class under test but required by the ctor)
        ElementPath elementPath = new ElementPath();

        StartEvent ev = new StartEvent(elementPath, "uri", "local", "qName", originalAttrs, locator);

        // The event must hold a copy – the length should be 1 now
        assertEquals(1, ev.getAttributes().getLength());
        assertEquals("123", ev.getAttributes().getValue("id"));

        // Mutate the original attribute set after the event has been created
        originalAttrs.addAttribute("", "name", "name", "CDATA", "bob");

        // The event's attribute view must stay unchanged (still length 1, no "name" attribute)
        assertEquals(1, ev.getAttributes().getLength());
        assertNull(ev.getAttributes().getValue("name"));
    }

    /**
     * The {@code elementPath} argument is stored verbatim; the test ensures the reference
     * is preserved (no copy is made by the constructor).
     */
    @Test
    public void elementPathReferenceIsPreserved() {
        ElementPath path = new ElementPath();
        path.push("root");
        path.push("child");

        LocatorImpl locator = new LocatorImpl();
        locator.setLineNumber(1);
        locator.setColumnNumber(1);

        AttributesImpl attrs = new AttributesImpl();

        StartEvent ev = new StartEvent(path, "ns", "local", "qName", attrs, locator);

        // The field should be the exact same object we passed in
        assertSame(path, ev.elementPath);
    }

    /**
     * {@code toString()} must render the qualified name, all attributes (in order),
     * and the locator line/column numbers in the documented format.
     */
    @Test
    public void toStringFormatsCorrectly() {
        // Build a multi‑attribute set
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "first", "first", "CDATA", "alpha");
        attrs.addAttribute("", "second", "second", "CDATA", "beta");

        // Locator with known line/column numbers
        LocatorImpl locator = new LocatorImpl();
        locator.setLineNumber(42);
        locator.setColumnNumber(7);

        ElementPath path = new ElementPath();

        StartEvent ev = new StartEvent(path, "uri", "local", "myElement", attrs, locator);

        String s = ev.toString();

        // Expected prefix
        assertTrue(s.startsWith("StartEvent(myElement"));
        // Both attributes must appear exactly as:  first="alpha" second="beta"
        assertTrue(s.contains(" first=\"alpha\""));
        assertTrue(s.contains(" second=\"beta\""));
        // Locator part must be at the end:  [42,7]
        assertTrue(s.endsWith("]"));
        assertTrue(s.matches(".*\\[42,7\\]$"));
    }

    /**
     * Passing a {@code null} {@link Attributes} argument should result in a
     * {@link NullPointerException} because {@link AttributesImpl} does not accept null.
     */
    @Test(expected = NullPointerException.class)
    public void constructorRejectsNullAttributes() {
        LocatorImpl locator = new LocatorImpl();
        locator.setLineNumber(1);
        locator.setColumnNumber(1);
        ElementPath path = new ElementPath();

        // This must throw NPE
        new StartEvent(path, "uri", "local", "qName", null, locator);
    }

    /**
     * Verify that {@link #getAttributes()} returns the same instance that was created
     * inside the constructor (the defensive copy) and not the original argument.
     */
    @Test
    public void getAttributesReturnsInternalCopy() {
        AttributesImpl original = new AttributesImpl();
        original.addAttribute("", "a", "a", "CDATA", "1");

        LocatorImpl locator = new LocatorImpl();
        locator.setLineNumber(5);
        locator.setColumnNumber(5);
        ElementPath path = new ElementPath();

        StartEvent ev = new StartEvent(path, "", "", "elem", original, locator);

        Attributes internal = ev.getAttributes();

        // The returned object must be the same as the internal field (no further copying)
        assertSame(ev.attributes, internal);
        // It must contain the attribute that was present at construction time
        assertEquals("1", internal.getValue("a"));
    }
}
