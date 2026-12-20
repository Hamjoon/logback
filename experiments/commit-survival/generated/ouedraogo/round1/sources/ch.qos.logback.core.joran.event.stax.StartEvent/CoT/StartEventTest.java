package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;

import javax.xml.namespace.QName;
import javax.xml.stream.Location;
import javax.xml.stream.events.Attribute;
import javax.xml.stream.XMLStreamConstants;
import java.util.*;

import static org.junit.Assert.*;

public class StartEventTest {

    /** --------------------------------------------------------------------
     *  Public methods of {@link StartEvent}
     *  --------------------------------------------------------------------
     *
     *  1. {@code public ElementPath getElementPath()}
     *  2. {@code public List<Attribute> getAttributeList()}
     *  3. {@code public String toString()}
     *
     *  (The constructor is package‑private, therefore the test class, being in the
     *   same package, can instantiate it directly.)
     */

    /** --------------------------------------------------------------------
     *  Helper implementations used by the tests
     *  --------------------------------------------------------------------
     */

    /** Simple {@link Location} implementation used for testing. */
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

    /** Minimal {@link Attribute} implementation – only the methods required by
     *  {@code StartEvent#getAttributeByName} are given meaningful behaviour;
     *  the rest return default values.
     */
    private static class SimpleAttribute implements Attribute {
        private final QName name;
        private final String value;
        private final Location location;

        SimpleAttribute(String localName, String value) {
            this.name = new QName(localName);
            this.value = value;
            this.location = new SimpleLocation(-1, -1);
        }

        @Override public QName getName() { return name; }
        @Override public String getValue() { return value; }
        @Override public Location getLocation() { return location; }

        // ---- XMLStreamConstants related ----
        @Override public int getEventType() { return XMLStreamConstants.ATTRIBUTE; }

        // ---- All other XMLEvent methods return “no‑op” defaults ----
        @Override public boolean isStartElement() { return false; }
        @Override public boolean isEndElement() { return false; }
        @Override public boolean isCharacters() { return false; }
        @Override public boolean isStartDocument() { return false; }
        @Override public boolean isEndDocument() { return false; }
        @Override public boolean isEntityReference() { return false; }
        @Override public boolean isProcessingInstruction() { return false; }
        @Override public boolean isComment() { return false; }
        @Override public boolean isDTD() { return false; }
        @Override public boolean isEntityDeclaration() { return false; }
        @Override public boolean isNotationDeclaration() { return false; }
        @Override public String getSchemaType() { return null; }
        @Override public javax.xml.stream.events.StartElement asStartElement() { return null; }
        @Override public javax.xml.stream.events.EndElement asEndElement() { return null; }
        @Override public javax.xml.stream.events.Characters asCharacters() { return null; }
        @Override public javax.xml.stream.events.StartDocument asStartDocument() { return null; }
        @Override public javax.xml.stream.events.EndDocument asEndDocument() { return null; }
        @Override public javax.xml.stream.events.EntityReference asEntityReference() { return null; }
        @Override public javax.xml.stream.events.ProcessingInstruction asProcessingInstruction() { return null; }
        @Override public javax.xml.stream.events.Comment asComment() { return null; }
        @Override public javax.xml.stream.events.DTD asDTD() { return null; }
        @Override public javax.xml.stream.events.EntityDeclaration asEntityDeclaration() { return null; }
        @Override public javax.xml.stream.events.NotationDeclaration asNotationDeclaration() { return null; }
    }

    /** --------------------------------------------------------------------
     *  Basic functionality tests
     *  --------------------------------------------------------------------
     */

    @Test
    public void testGetElementPath_returnsProvidedPath() {
        ElementPath path = new ElementPath();
        path.push("root");
        StartEvent event = new StartEvent(path, "elem", Collections.emptyIterator(),
                new SimpleLocation(10, 20));

        assertSame("ElementPath should be the same instance supplied to the constructor",
                path, event.getElementPath());
    }

    @Test
    public void testGetAttributeList_whenNoAttributes_returnsNull() {
        StartEvent event = new StartEvent(new ElementPath(), "elem", Collections.emptyIterator(),
                new SimpleLocation(1, 1));

        assertNull("Attribute list should be null when iterator is empty", event.getAttributeList());
    }

    @Test
    public void testGetAttributeList_withAttributes_returnsCorrectList() {
        SimpleAttribute a1 = new SimpleAttribute("id", "123");
        SimpleAttribute a2 = new SimpleAttribute("name", "test");
        List<Attribute> attrs = Arrays.asList(a1, a2);
        Iterator<Attribute> iterator = attrs.iterator();

        StartEvent event = new StartEvent(new ElementPath(), "elem", iterator,
                new SimpleLocation(2, 5));

        List<Attribute> result = event.getAttributeList();
        assertNotNull("Attribute list should not be null when attributes are supplied", result);
        assertEquals("Attribute list size should match supplied attributes", 2, result.size());
        assertSame("First attribute should be the first supplied", a1, result.get(0));
        assertSame("Second attribute should be the second supplied", a2, result.get(1));
    }

    @Test
    public void testGetAttributeByName_found() {
        SimpleAttribute a1 = new SimpleAttribute("type", "primary");
        SimpleAttribute a2 = new SimpleAttribute("mode", "auto");
        List<Attribute> attrs = Arrays.asList(a1, a2);
        Iterator<Attribute> iterator = attrs.iterator();

        StartEvent event = new StartEvent(new ElementPath(), "elem", iterator,
                new SimpleLocation(3, 7));

        Attribute found = event.getAttributeByName("mode");
        assertNotNull("Attribute should be found when name matches", found);
        assertSame("Returned attribute must be the one with matching name", a2, found);
    }

    @Test
    public void testGetAttributeByName_notFound_returnsNull() {
        SimpleAttribute a1 = new SimpleAttribute("color", "red");
        List<Attribute> attrs = Collections.singletonList(a1);
        Iterator<Attribute> iterator = attrs.iterator();

        StartEvent event = new StartEvent(new ElementPath(), "elem", iterator,
                new SimpleLocation(4, 9));

        Attribute result = event.getAttributeByName("size");
        assertNull("Should return null when attribute name does not exist", result);
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_nullIterator_throwsNPE() {
        // The constructor does not guard against a null iterator; it should throw NPE.
        new StartEvent(new ElementPath(), "elem", null, new SimpleLocation(0, 0));
    }

    @Test
    public void testToString_containsNameAndLocation() {
        String name = "sample";
        SimpleLocation loc = new SimpleLocation(12, 34);
        StartEvent event = new StartEvent(new ElementPath(), name, Collections.emptyIterator(), loc);

        String expected = "StartEvent(" + name + ")  [" + loc.getLineNumber() + "," + loc.getColumnNumber() + "]";
        assertEquals("toString() should follow the documented format", expected, event.toString());
    }
}
