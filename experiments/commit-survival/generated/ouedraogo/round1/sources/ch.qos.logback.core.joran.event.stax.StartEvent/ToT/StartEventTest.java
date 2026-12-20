package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;

import javax.xml.stream.Location;
import javax.xml.stream.events.Attribute;
import javax.xml.stream.events.XMLEventFactory;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;

public class StartEventTest {

    /**
     * Simple concrete implementation of {@link Location} for testing purposes.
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
        @Override public int getByteOffset() { return -1; }
        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
    }

    /**
     * Helper to create a real {@link Attribute} instance using the JDK's
     * {@link XMLEventFactory}. This avoids the need for mocks or custom subclasses.
     */
    private static Attribute createAttribute(String localName, String value) {
        XMLEventFactory factory = XMLEventFactory.newInstance();
        return factory.createAttribute(localName, value);
    }

    @Test
    public void constructor_populatesAttributes_andStoresElementPath() {
        // Arrange: two attributes
        Attribute a1 = createAttribute("attr1", "value1");
        Attribute a2 = createAttribute("attr2", "value2");
        List<Attribute> attrList = java.util.Arrays.asList(a1, a2);
        Iterator<Attribute> iterator = attrList.iterator();

        ElementPath path = new ElementPath();
        path.push("root");
        path.push("child");

        Location loc = new SimpleLocation(5, 12);

        // Act
        StartEvent event = new StartEvent(path, "myElement", iterator, loc);

        // Assert
        // elementPath should be the same instance passed in
        assertSame(path, event.getElementPath());

        // attributes list should contain both attributes in order
        List<Attribute> retrieved = event.getAttributeList();
        assertNotNull(retrieved);
        assertEquals(2, retrieved.size());
        assertEquals(a1, retrieved.get(0));
        assertEquals(a2, retrieved.get(1));
    }

    @Test
    public void getAttributeByName_returnsCorrectAttribute_whenPresent() {
        // Arrange
        Attribute target = createAttribute("target", "found");
        Attribute other = createAttribute("other", "ignore");
        Iterator<Attribute> iterator = java.util.Arrays.asList(other, target).iterator();
        StartEvent event = new StartEvent(new ElementPath(), "elem", iterator, new SimpleLocation(1, 1));

        // Act
        Attribute result = event.getAttributeByName("target");

        // Assert
        assertNotNull(result);
        assertEquals("target", result.getName().getLocalPart());
        assertEquals("found", result.getValue());
    }

    @Test
    public void getAttributeByName_returnsNull_whenAbsent() {
        // Arrange
        Attribute a = createAttribute("present", "yes");
        Iterator<Attribute> iterator = Collections.singletonList(a).iterator();
        StartEvent event = new StartEvent(new ElementPath(), "elem", iterator, new SimpleLocation(1, 1));

        // Act
        Attribute result = event.getAttributeByName("missing");

        // Assert
        assertNull(result);
    }

    @Test
    public void getAttributeByName_returnsNull_whenNoAttributes() {
        // Arrange: empty iterator
        Iterator<Attribute> emptyIter = Collections.emptyIterator();
        StartEvent event = new StartEvent(new ElementPath(), "elem", emptyIter, new SimpleLocation(1, 1));

        // Act
        Attribute result = event.getAttributeByName("any");

        // Assert
        assertNull(result);
        assertNull(event.getAttributeList()); // internal list stays null when no attributes
    }

    @Test
    public void toString_includesNameAndLocation() {
        // Arrange
        Location loc = new SimpleLocation(10, 20);
        StartEvent event = new StartEvent(new ElementPath(), "testElement", Collections.emptyIterator(), loc);

        // Act
        String str = event.toString();

        // Assert
        assertEquals("StartEvent(testElement)  [10,20]", str);
    }
}
