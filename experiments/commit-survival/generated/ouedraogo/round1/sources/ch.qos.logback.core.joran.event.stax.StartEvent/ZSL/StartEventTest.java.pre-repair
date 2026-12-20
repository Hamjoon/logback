package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;

import javax.xml.stream.Location;
import javax.xml.stream.events.Attribute;
import javax.xml.stream.XMLEventFactory;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StartEventTest {

    /**
     * Simple {@link Location} implementation used only for testing.
     */
    private static class SimpleLocation implements Location {
        private final int line;
        private final int column;

        SimpleLocation(int line, int column) {
            this.line = line;
            this.column = column;
        }

        @Override public int getLineNumber() { return line; }
        @Override public int getColumnNumber() { return column; }
        @Override public int getCharacterOffset() { return -1; }
        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
    }

    /**
     * Helper method to create a {@link StartEvent} with the given
     * attributes (may be empty) and a deterministic location.
     */
    private StartEvent createStartEvent(List<Attribute> attrs) {
        Iterator<Attribute> it = attrs.iterator();
        ElementPath path = new ElementPath();
        path.push("root");
        path.push("child");
        SimpleLocation loc = new SimpleLocation(42, 7);
        return new StartEvent(path, "testElement", it, loc);
    }

    @Test
    public void testElementPathIsReturnedUnchanged() {
        ElementPath expectedPath = new ElementPath();
        expectedPath.push("a");
        expectedPath.push("b");

        SimpleLocation loc = new SimpleLocation(1, 1);
        StartEvent se = new StartEvent(expectedPath, "elem", Arrays.<Attribute>asList().iterator(), loc);

        assertSame("getElementPath should return the same instance supplied to the constructor",
                expectedPath, se.getElementPath());
    }

    @Test
    public void testAttributesArePopulatedCorrectly() {
        XMLEventFactory factory = XMLEventFactory.newInstance();

        Attribute attr1 = factory.createAttribute("id", "123");
        Attribute attr2 = factory.createAttribute("type", "example");

        List<Attribute> attrList = Arrays.asList(attr1, attr2);
        StartEvent se = createStartEvent(attrList);

        List<Attribute> returned = se.getAttributeList();
        assertNotNull("Attribute list should not be null when attributes are supplied", returned);
        assertEquals("Exactly two attributes should have been stored", 2, returned.size());
        assertThat(returned, contains(attr1, attr2));

        // verify lookup by name
        Attribute found = se.getAttributeByName("type");
        assertSame("Lookup should return the exact attribute instance", attr2, found);

        // non‑existing attribute
        assertNull("Lookup for an unknown attribute name should return null", se.getAttributeByName("missing"));
    }

    @Test
    public void testNoAttributesResultsInNullListAndLookup() {
        StartEvent se = createStartEvent(Arrays.<Attribute>asList());

        assertNull("When no attributes are supplied, getAttributeList should return null", se.getAttributeList());
        assertNull("Lookup on an empty attribute list must return null", se.getAttributeByName("any"));
    }

    @Test
    public void testToStringContainsNameAndLocation() {
        XMLEventFactory factory = XMLEventFactory.newInstance();
        Attribute dummy = factory.createAttribute("x", "y");
        SimpleLocation loc = new SimpleLocation(10, 20);

        StartEvent se = new StartEvent(new ElementPath(), "myElement", Arrays.asList(dummy).iterator(), loc);

        String expected = "StartEvent(myElement)  [10,20]";
        assertEquals("toString should format name and location as specified", expected, se.toString());
    }

    @Test
    public void testGetNameAndLocationDelegateToSuperClass() {
        // The super class StaxEvent only exposes getName() and getLocation().
        // We verify that the values passed to the constructor are accessible.
        SimpleLocation loc = new SimpleLocation(5, 15);
        StartEvent se = new StartEvent(new ElementPath(), "elementName", Arrays.<Attribute>asList().iterator(), loc);

        assertEquals("elementName", se.getName());
        assertSame("Location object should be the one supplied to the constructor", loc, se.getLocation());
    }
}
