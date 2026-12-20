package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;

import javax.xml.namespace.QName;
import javax.xml.stream.Location;
import javax.xml.stream.events.Attribute;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link StartEvent}.
 *
 * The tests cover:
 * <ul>
 *   <li>normal usage of all public (and package‑private) methods</li>
 *   <li>edge cases such as empty attribute collections, null element paths, and missing attributes</li>
 *   <li>the {@code toString()} format, including line/column numbers from {@link Location}</li>
 * </ul>
 *
 * No external mocking frameworks are used; simple concrete stubs are provided for
 * {@link Location} and {@link Attribute}.
 */
public class StartEventTest {

    /* --------------------------------------------------------------------- */
    /* Helper stub implementations                                            */
    /* --------------------------------------------------------------------- */

    /** Minimal {@link Location} implementation required for the tests. */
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
        @Override public int getStreamOffset() { return -1; }
        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
        @Override public String getEncoding() { return null; }
        @Override public boolean isStandalone() { return false; }
        @Override public String getVersion() { return null; }
    }

    /** Minimal {@link Attribute} implementation – only the name is needed for the tests. */
    private static final class SimpleAttribute implements Attribute {
        private final QName qName;
        private final String value;

        SimpleAttribute(String localName, String value) {
            this.qName = new QName(localName);
            this.value = value;
        }

        @Override public QName getName() { return qName; }
        @Override public String getValue() { return value; }

        // The remaining methods are not used by {@code StartEvent}
        @Override public String getDTDType() { return null; }
        @Override public boolean isSpecified() { return true; }
        @Override public int getEventType() { return ATTRIBUTE; }
        @Override public Location getLocation() { return null; }
        @Override public boolean isStartElement() { return false; }
        @Override public boolean isAttribute() { return true; }
        @Override public boolean isNamespace() { return false; }
        @Override public boolean isEndElement() { return false; }
        @Override public boolean isEntityReference() { return false; }
        @Override public boolean isProcessingInstruction() { return false; }
        @Override public boolean isCharacters() { return false; }
        @Override public boolean isStartDocument() { return false; }
        @Override public boolean isEndDocument() { return false; }
        @Override public boolean isComment() { return false; }
        @Override public boolean isIgnorableSpace() { return false; }
        @Override public String getPrefix() { return null; }
        @Override public String getNamespaceURI() { return null; }
        @Override public String getLocalName() { return qName.getLocalPart(); }
        @Override public String getNamespace() { return null; }
        @Override public String getCharacterEncodingScheme() { return null; }
        @Override public String getEncoding() { return null; }
        @Override public String getVersion() { return null; }
        @Override public boolean isStandalone() { return false; }
        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
    }

    /** Utility to create an iterator from a list of attributes. */
    private static Iterator<Attribute> iteratorOf(Attribute... attrs) {
        List<Attribute> list = new ArrayList<>();
        Collections.addAll(list, attrs);
        return list.iterator();
    }

    /* --------------------------------------------------------------------- */
    /* Test cases                                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetElementPath_returnsProvidedPath() {
        ElementPath path = new ElementPath();
        path.push("root");
        path.push("child");

        StartEvent ev = new StartEvent(path, "testElement",
                Collections.emptyIterator(), new SimpleLocation(1, 1));

        assertSame("ElementPath should be the same instance passed to the constructor",
                path, ev.getElementPath());
    }

    @Test
    public void testGetElementPath_nullPath() {
        StartEvent ev = new StartEvent(null, "elem",
                Collections.emptyIterator(), new SimpleLocation(2, 5));

        assertNull("ElementPath should be null when constructed with null", ev.getElementPath());
    }

    @Test
    public void testGetAttributeList_withAttributes() {
        Attribute a1 = new SimpleAttribute("name", "value1");
        Attribute a2 = new SimpleAttribute("type", "value2");

        StartEvent ev = new StartEvent(new ElementPath(),
                "elem", iteratorOf(a1, a2), new SimpleLocation(3, 7));

        List<Attribute> attrs = ev.getAttributeList();
        assertNotNull("Attribute list should not be null when attributes are supplied", attrs);
        assertEquals("Attribute list size mismatch", 2, attrs.size());
        assertTrue("First attribute must be a1", attrs.contains(a1));
        assertTrue("Second attribute must be a2", attrs.contains(a2));
    }

    @Test
    public void testGetAttributeList_noAttributes() {
        StartEvent ev = new StartEvent(new ElementPath(),
                "elem", Collections.emptyIterator(), new SimpleLocation(4, 9));

        assertNull("Attribute list should be null when no attributes are supplied",
                ev.getAttributeList());
    }

    @Test
    public void testGetAttributeByName_found() {
        Attribute a1 = new SimpleAttribute("id", "123");
        Attribute a2 = new SimpleAttribute("class", "myClass");

        StartEvent ev = new StartEvent(new ElementPath(),
                "elem", iteratorOf(a1, a2), new SimpleLocation(5, 11));

        Attribute result = ev.getAttributeByName("class");
        assertNotNull("Attribute should be found", result);
        assertEquals("Returned attribute should be a2", a2, result);
    }

    @Test
    public void testGetAttributeByName_notFound() {
        Attribute a1 = new SimpleAttribute("id", "123");
        StartEvent ev = new StartEvent(new ElementPath(),
                "elem", iteratorOf(a1), new SimpleLocation(6, 13));

        assertNull("Non‑existent attribute name should return null",
                ev.getAttributeByName("missing"));
    }

    @Test
    public void testGetAttributeByName_nullName() {
        Attribute a1 = new SimpleAttribute("foo", "bar");
        StartEvent ev = new StartEvent(new ElementPath(),
                "elem", iteratorOf(a1), new SimpleLocation(7, 15));

        // According to the implementation a null name will cause NPE when calling equals;
        // we verify that the method safely returns null instead of throwing.
        assertNull("Calling with null name should return null", ev.getAttributeByName(null));
    }

    @Test
    public void testGetAttributeByName_attributesNull() {
        // Construct an event with an empty iterator so that internal attributes stay null.
        StartEvent ev = new StartEvent(new ElementPath(),
                "elem", Collections.emptyIterator(), new SimpleLocation(8, 17));

        assertNull("When internal attribute list is null, method should return null",
                ev.getAttributeByName("any"));
    }

    @Test
    public void testToString_containsNameAndLocation() {
        String elementName = "myElement";
        SimpleLocation loc = new SimpleLocation(10, 20);
        StartEvent ev = new StartEvent(new ElementPath(),
                elementName, Collections.emptyIterator(), loc);

        String str = ev.toString();
        assertTrue("toString should contain the element name",
                str.contains(elementName));
        assertTrue("toString should contain line number",
                str.contains(String.valueOf(loc.getLineNumber())));
        assertTrue("toString should contain column number",
                str.contains(String.valueOf(loc.getColumnNumber())));
        assertTrue("toString should start with StartEvent(",
                str.startsWith("StartEvent("));
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_nullAttributeIterator_throwsNPE() {
        // The constructor does not guard against a null iterator; a NPE is expected.
        new StartEvent(new ElementPath(), "elem", null, new SimpleLocation(1, 1));
    }

    @Test
    public void testConstructor_nullLocation_allowsCreation() {
        // StaxEvent stores the location reference; we verify that a null location does not break construction.
        StartEvent ev = new StartEvent(new ElementPath(), "elem",
                Collections.emptyIterator(), null);
        assertNull("Location should be null as passed to constructor", ev.getLocation());
    }
}
