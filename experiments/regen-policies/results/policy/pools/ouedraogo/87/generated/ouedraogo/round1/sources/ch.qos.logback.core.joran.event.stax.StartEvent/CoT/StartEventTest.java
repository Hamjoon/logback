package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.junit.Before;

import javax.xml.namespace.QName;
import javax.xml.stream.Location;
import javax.xml.stream.events.Attribute;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StartEventTest {

    /** Simple concrete implementation of {@link Attribute} used only for testing. */
    private static class TestAttribute implements Attribute {
        private final QName name;
        private final String value;

        TestAttribute(String localName, String value) {
            this.name = new QName(localName);
            this.value = value;
        }

        @Override
        public QName getName() {
            return name;
        }

        @Override
        public String getValue() {
            return value;
        }

        // The remaining methods of the Attribute interface are not needed for the tests.
        @Override public String getDTDType() { return null; }
        @Override public boolean isSpecified() { return false; }
        @Override public int getEventType() { return 0; }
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
        @Override public boolean isNotationDeclaration() { return false; }
        @Override public boolean isEntityDeclaration() { return false; }
        @Override public boolean isCDATA() { return false; }
        @Override public boolean isComment() { return false; }
        @Override public boolean isSpace() { return false; }
        @Override public String getCharacterData() { return null; }
        @Override public String getSystemId() { return null; }
        @Override public String getPublicId() { return null; }
        @Override public String getBaseURI() { return null; }
        @Override public boolean isStandalone() { return false; }
        @Override public String getEncoding() { return null; }
        @Override public String getVersion() { return null; }
        @Override public String getPITarget() { return null; }
        @Override public String getPIData() { return null; }
        @Override public Object getSchemaType() { return null; }
        @Override public javax.xml.namespace.QName getSchemaTypeAsQName() { return null; }
        @Override public java.util.Iterator getAttributes() { return null; }
        @Override public java.util.Iterator getNamespaces() { return null; }
        @Override public java.util.Iterator getNamespaceContext() { return null; }
        @Override public java.io.Reader getReader() { return null; }
        @Override public java.io.InputStream getInputStream() { return null; }
        @Override public java.util.Map getProperties() { return null; }
    }

    /** Simple concrete implementation of {@link Location} used only for testing. */
    private static class TestLocation implements Location {
        private final int line;
        private final int column;

        TestLocation(int line, int column) {
            this.line = line;
            this.column = column;
        }

        @Override public int getLineNumber() { return line; }
        @Override public int getColumnNumber() { return column; }
        @Override public int getCharacterOffset() { return -1; }
        @Override public int getStreamOffset() { return -1; }
        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
    }

    private ElementPath elementPath;
    private TestLocation location;

    @Before
    public void setUp() {
        elementPath = new ElementPath();
        location = new TestLocation(10, 20);
    }

    /*** 1. List of public methods (including signatures) ***/
    // public ElementPath getElementPath()
    // public List<Attribute> getAttributeList()
    // public String toString()

    /*** 2. Basic test for getElementPath ***/
    @Test
    public void testGetElementPath_returnsSuppliedPath() {
        StartEvent event = new StartEvent(elementPath, "test", Collections.emptyIterator(), location);
        assertSame("ElementPath should be the same instance passed to constructor",
                elementPath, event.getElementPath());
    }

    /*** 3. Basic test for getAttributeList with non‑empty iterator ***/
    @Test
    public void testGetAttributeList_returnsAllAttributesInOrder() {
        List<Attribute> attrs = new ArrayList<>();
        attrs.add(new TestAttribute("first", "value1"));
        attrs.add(new TestAttribute("second", "value2"));
        Iterator<Attribute> iterator = attrs.iterator();

        StartEvent event = new StartEvent(elementPath, "elem", iterator, location);
        List<Attribute> returned = event.getAttributeList();

        assertNotNull("Attribute list should not be null when attributes are supplied", returned);
        assertEquals("Attribute list size should match supplied attributes", 2, returned.size());
        assertSame("First attribute should be preserved", attrs.get(0), returned.get(0));
        assertSame("Second attribute should be preserved", attrs.get(1), returned.get(1));
    }

    /*** 4. Basic test for getAttributeList with empty iterator ***/
    @Test
    public void testGetAttributeList_returnsNullWhenNoAttributes() {
        StartEvent event = new StartEvent(elementPath, "elem", Collections.emptyIterator(), location);
        assertNull("Attribute list should be null when iterator is empty", event.getAttributeList());
    }

    /*** 5. Test getAttributeByName – attribute exists ***/
    @Test
    public void testGetAttributeByName_findsExistingAttribute() {
        List<Attribute> attrs = new ArrayList<>();
        attrs.add(new TestAttribute("target", "found"));
        attrs.add(new TestAttribute("other", "ignored"));
        StartEvent event = new StartEvent(elementPath, "elem", attrs.iterator(), location);

        Attribute found = event.getAttributeByName("target");
        assertNotNull("Attribute should be found", found);
        assertEquals("Returned attribute must have the expected name", "target", found.getName().getLocalPart());
        assertEquals("Returned attribute must have the expected value", "found", found.getValue());
    }

    /*** 6. Test getAttributeByName – attribute does not exist ***/
    @Test
    public void testGetAttributeByName_returnsNullWhenNotFound() {
        List<Attribute> attrs = new ArrayList<>();
        attrs.add(new TestAttribute("present", "yes"));
        StartEvent event = new StartEvent(elementPath, "elem", attrs.iterator(), location);

        assertNull("Should return null for a name that is not present",
                event.getAttributeByName("absent"));
    }

    /*** 7. Test getAttributeByName when there are no attributes at all ***/
    @Test
    public void testGetAttributeByName_returnsNullWhenNoAttributes() {
        StartEvent event = new StartEvent(elementPath, "elem", Collections.emptyIterator(), location);
        assertNull("Should return null when attribute list itself is null", event.getAttributeByName("any"));
    }

    /*** 8. Test toString formatting ***/
    @Test
    public void testToString_containsNameAndLocation() {
        StartEvent event = new StartEvent(elementPath, "myElement", Collections.emptyIterator(), location);
        String str = event.toString();

        assertThat(str, startsWith("StartEvent(myElement)"));
        assertThat(str, containsString("[" + location.getLineNumber() + "," + location.getColumnNumber() + "]"));
    }

    /*** 9. Edge case – null ElementPath supplied ***/
    @Test
    public void testConstructor_allowsNullElementPath() {
        StartEvent event = new StartEvent(null, "elem", Collections.emptyIterator(), location);
        assertNull("ElementPath should be null when null is supplied to constructor", event.getElementPath());
    }

    /*** 10. Edge case – null iterator should cause NPE ***/
    @Test(expected = NullPointerException.class)
    public void testConstructor_nullIteratorThrowsNPE() {
        // The constructor directly calls populateAttributes which dereferences the iterator.
        new StartEvent(elementPath, "elem", null, location);
    }

    /*** 11. Edge case – attribute name case sensitivity ***/
    @Test
    public void testGetAttributeByName_isCaseSensitive() {
        List<Attribute> attrs = new ArrayList<>();
        attrs.add(new TestAttribute("CaseSensitive", "value"));
        StartEvent event = new StartEvent(elementPath, "elem", attrs.iterator(), location);

        assertNull("Lookup with different case should return null", event.getAttributeByName("casesensitive"));
        assertNotNull("Exact case match should succeed", event.getAttributeByName("CaseSensitive"));
    }

    /*** 12. Edge case – multiple attributes with same name, first one returned ***/
    @Test
    public void testGetAttributeByName_multipleSameName_returnsFirst() {
        List<Attribute> attrs = new ArrayList<>();
        attrs.add(new TestAttribute("dup", "first"));
        attrs.add(new TestAttribute("dup", "second"));
        StartEvent event = new StartEvent(elementPath, "elem", attrs.iterator(), location);

        Attribute result = event.getAttributeByName("dup");
        assertNotNull(result);
        assertEquals("first", result.getValue()); // first occurrence should be returned
    }
}
