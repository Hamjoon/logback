package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.helpers.LocatorImpl;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StartEventTest {

    /** Helper to create a simple LocatorImpl with given line/column */
    private LocatorImpl makeLocator(int line, int column) {
        LocatorImpl loc = new LocatorImpl();
        loc.setLineNumber(line);
        loc.setColumnNumber(column);
        return loc;
    }

    /** Helper to create an AttributesImpl with a single attribute */
    private AttributesImpl makeAttributes(String uri, String localName, String qName,
                                          String type, String value) {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute(uri, localName, qName, type, value);
        return attrs;
    }

    // ----------------------------------------------------------------------
    // Public method list (extracted from StartEvent)
    // ----------------------------------------------------------------------
    // public Attributes getAttributes()
    // public String toString()
    // ----------------------------------------------------------------------

    @Test
    public void testGetAttributes_returnsSameAttributesInstanceWithCorrectValues() {
        // arrange
        AttributesImpl originalAttrs = new AttributesImpl();
        originalAttrs.addAttribute("", "id", "id", "CDATA", "123");
        originalAttrs.addAttribute("", "name", "name", "CDATA", "test");

        ElementPath path = new ElementPath();
        LocatorImpl locator = makeLocator(10, 20);
        StartEvent event = new StartEvent(path, "http://example.com", "local", "qName", originalAttrs, locator);

        // act
        Attributes returnedAttrs = event.getAttributes();

        // assert
        assertNotNull(returnedAttrs);
        assertThat(returnedAttrs.getLength(), is(2));
        assertThat(returnedAttrs.getLocalName(0), is("id"));
        assertThat(returnedAttrs.getValue(0), is("123"));
        assertThat(returnedAttrs.getLocalName(1), is("name"));
        assertThat(returnedAttrs.getValue(1), is("test"));
    }

    @Test
    public void testToString_withoutAttributes_formatsCorrectly() {
        // arrange
        AttributesImpl emptyAttrs = new AttributesImpl(); // no attributes
        ElementPath path = new ElementPath();
        LocatorImpl locator = makeLocator(5, 15);
        StartEvent event = new StartEvent(path, "", "", "myElement", emptyAttrs, locator);

        // act
        String result = event.toString();

        // assert
        // Expected format: StartEvent(myElement)  [5,15]
        assertThat(result, startsWith("StartEvent(myElement)"));
        assertThat(result, containsString("]"));
        assertThat(result, containsString("[5,15]"));
        // No attribute representations should be present
        assertThat(result, not(containsString("=")));
    }

    @Test
    public void testToString_withMultipleAttributes_formatsAllAttributes() {
        // arrange
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "attr1", "attr1", "CDATA", "value1");
        attrs.addAttribute("", "attr2", "attr2", "CDATA", "value2");
        attrs.addAttribute("", "empty", "empty", "CDATA", "");

        ElementPath path = new ElementPath();
        LocatorImpl locator = makeLocator(42, 7);
        StartEvent event = new StartEvent(path, "ns", "local", "elem", attrs, locator);

        // act
        String result = event.toString();

        // assert
        // Expected start
        assertThat(result, startsWith("StartEvent(elem)"));
        // All attributes should appear in order
        assertThat(result, containsString(" attr1=\"value1\""));
        assertThat(result, containsString(" attr2=\"value2\""));
        assertThat(result, containsString(" empty=\"\""));
        // Locator part
        assertThat(result, endsWith("[42,7]"));
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_nullAttributes_throwsNullPointerException() {
        // arrange
        ElementPath path = new ElementPath();
        LocatorImpl locator = makeLocator(1, 1);

        // act
        new StartEvent(path, "", "", "qName", null, locator);

        // assert is handled by expected exception
    }

    @Test
    public void testElementPath_isStoredCorrectly_andDuplicateIsIndependent() {
        // arrange
        ElementPath originalPath = new ElementPath();
        originalPath.push("root");
        originalPath.push("child");

        LocatorImpl locator = makeLocator(3, 8);
        StartEvent event = new StartEvent(originalPath, "", "", "elem", new AttributesImpl(), locator);

        // act
        ElementPath storedPath = event.elementPath; // package‑private field, accessible in same package
        ElementPath duplicate = storedPath.duplicate();

        // mutate duplicate
        duplicate.pop();
        duplicate.push("sibling");

        // assert original path unchanged
        assertThat(storedPath.size(), is(2));
        assertThat(storedPath.get(0), is("root"));
        assertThat(storedPath.get(1), is("child"));
        // duplicate reflects its own changes
        assertThat(duplicate.size(), is(2));
        assertThat(duplicate.get(0), is("root"));
        assertThat(duplicate.get(1), is("sibling"));
    }

    @Test
    public void testToString_handlesAttributesWithSpecialCharacters() {
        // arrange
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "attr", "attr", "CDATA", "value with spaces");
        attrs.addAttribute("", "quote", "quote", "CDATA", "\"double\" & 'single'");

        ElementPath path = new ElementPath();
        LocatorImpl locator = makeLocator(9, 99);
        StartEvent event = new StartEvent(path, "", "", "special", attrs, locator);

        // act
        String result = event.toString();

        // assert that the raw values appear unchanged (the class does not escape them)
        assertThat(result, containsString(" attr=\"value with spaces\""));
        assertThat(result, containsString(" quote=\"\\\"double\\\" & 'single'\""));
        // Verify locator part
        assertThat(result, endsWith("[9,99]"));
    }
}
