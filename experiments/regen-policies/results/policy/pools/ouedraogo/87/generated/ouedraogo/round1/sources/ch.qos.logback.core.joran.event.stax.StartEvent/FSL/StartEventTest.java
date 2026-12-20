package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;

import javax.xml.namespace.QName;
import javax.xml.stream.Location;
import javax.xml.stream.events.Attribute;
import java.util.*;

import static org.junit.Assert.*;

public class StartEventTest {

    /** Simple immutable implementation of {@link Location} for testing purposes. */
    private static final class SimpleLocation implements Location {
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
        @Override public String getStreamName() { return null; }
    }

    /** Minimal {@link Attribute} implementation that only supplies name and value. */
    private static final class SimpleAttribute implements Attribute {
        private final QName name;
        private final String value;

        SimpleAttribute(String localName, String value) {
            this.name = new QName(localName);
            this.value = value;
        }

        @Override public QName getName() { return name; }
        @Override public String getValue() { return value; }

        // The remaining methods of the Attribute interface are not used by StartEvent.
        @Override public String getDTDType() { return null; }
        @Override public boolean isSpecified() { return true; }
        @Override public String getData() { return null; }
        @Override public boolean isDefault() { return false; }
        @Override public String getId() { return null; }
        @Override public String getType() { return null; }
        @Override public String getNotationName() { return null; }
        @Override public String getEntityName() { return null; }
        @Override public boolean isEntityReference() { return false; }
        @Override public boolean isAttribute() { return true; }
        @Override public boolean isNamespace() { return false; }
        @Override public boolean isProcessingInstruction() { return false; }
        @Override public boolean isStartElement() { return false; }
        @Override public boolean isEndElement() { return false; }
        @Override public boolean isCharacters() { return false; }
        @Override public boolean isComment() { return false; }
        @Override public boolean isEntityReference() { return false; }
        @Override public boolean isStartDocument() { return false; }
        @Override public boolean isEndDocument() { return false; }
        @Override public boolean isAttribute() { return true; }
        @Override public boolean isNamespace() { return false; }
        @Override public boolean isProcessingInstruction() { return false; }
        @Override public boolean isStartElement() { return false; }
        @Override public boolean isEndElement() { return false; }
        @Override public boolean isCharacters() { return false; }
        @Override public boolean isComment() { return false; }
        @Override public boolean isEntityReference() { return false; }
        @Override public boolean isStartDocument() { return false; }
        @Override public boolean isEndDocument() { return false; }
        @Override public String getEventType() { return null; }
        @Override public Location getLocation() { return null; }
    }

    @Test
    public void testConstructorWithNoAttributes() {
        ElementPath path = new ElementPath();
        Location loc = new SimpleLocation(10, 20);
        StartEvent event = new StartEvent(path, "empty", Collections.emptyIterator(), loc);

        // ElementPath should be the same instance passed to the constructor
        assertSame("ElementPath instance must be preserved", path, event.getElementPath());

        // No attributes were supplied, therefore the internal list stays null
        assertNull("Attribute list should be null when no attributes are provided", event.getAttributeList());

        // Searching for any attribute must return null
        assertNull("getAttributeByName should return null when attribute list is absent", event.getAttributeByName("any"));

        // toString must reflect the name and location values
        assertEquals("StartEvent(empty)  [10,20]", event.toString());
    }

    @Test
    public void testAttributesAreCollectedAndRetrievable() {
        // Prepare two distinct attributes
        SimpleAttribute attr1 = new SimpleAttribute("name", "value1");
        SimpleAttribute attr2 = new SimpleAttribute("id", "12345");

        List<Attribute> attrs = Arrays.asList(attr1, attr2);
        Iterator<Attribute> iterator = attrs.iterator();

        ElementPath path = new ElementPath();
        Location loc = new SimpleLocation(1, 2);
        StartEvent event = new StartEvent(path, "elem", iterator, loc);

        // The attribute list must be non‑null and contain exactly the supplied attributes
        List<Attribute> stored = event.getAttributeList();
        assertNotNull("Attribute list should have been created", stored);
        assertEquals("Exactly two attributes expected", 2, stored.size());
        assertSame("First attribute must be attr1", attr1, stored.get(0));
        assertSame("Second attribute must be attr2", attr2, stored.get(1));

        // Retrieval by name works for both attributes
        assertSame("Lookup by name should return attr1", attr1, event.getAttributeByName("name"));
        assertSame("Lookup by name should return attr2", attr2, event.getAttributeByName("id"));

        // Non‑existent name yields null
        assertNull("Lookup for missing attribute must return null", event.getAttributeByName("missing"));
    }

    @Test
    public void testGetAttributeByNameWhenListIsEmpty() {
        // Pass an iterator that has no elements – the internal list stays null
        StartEvent event = new StartEvent(new ElementPath(), "test", Collections.emptyIterator(),
                new SimpleLocation(5, 5));

        assertNull("Attribute list should be null", event.getAttributeList());
        assertNull("getAttributeByName must return null when there are no attributes", event.getAttributeByName("whatever"));
    }

    @Test
    public void testToStringFormatting() {
        Location loc = new SimpleLocation(42, 7);
        StartEvent event = new StartEvent(new ElementPath(), "myElement", Collections.emptyIterator(), loc);

        // Verify the exact format expected by the overridden toString()
        String expected = "StartEvent(myElement)  [42,7]";
        assertEquals("toString format must match specification", expected, event.toString());
    }
}
