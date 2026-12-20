package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;

import javax.xml.namespace.QName;
import javax.xml.stream.Location;
import javax.xml.stream.events.Attribute;
import javax.xml.stream.events.XMLEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;

public class StartEventTest {

    /** Simple concrete implementation of {@link Location} used only for testing. */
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
        @Override public String getStreamName() { return null; }
    }

    /** Simple concrete implementation of {@link Attribute} used only for testing. */
    private static class SimpleAttribute implements Attribute {
        private final String localName;
        private final String value;

        SimpleAttribute(String localName, String value) {
            this.localName = localName;
            this.value = value;
        }

        @Override public QName getName() {
            return new QName(localName);
        }

        @Override public String getValue() {
            return value;
        }

        // -----------------------------------------------------------------
        // The remaining methods are not used by the code under test.
        // They are implemented with harmless defaults so the class can be
        // instantiated without a mocking framework.
        // -----------------------------------------------------------------
        @Override public int getEventType() { return XMLEvent.ATTRIBUTE; }
        @Override public boolean isStartElement() { return false; }
        @Override public boolean isAttribute() { return true; }
        @Override public boolean isNamespace() { return false; }
        @Override public boolean isEndElement() { return false; }
        @Override public boolean isEntityReference() { return false; }
        @Override public boolean isProcessingInstruction() { return false; }
        @Override public boolean isCharacters() { return false; }
        @Override public boolean isStartDocument() { return false; }
        @Override public boolean isEndDocument() { return false; }
        @Override public boolean isEntityReference() { return false; }
        @Override public boolean isNotationDeclaration() { return false; }
        @Override public boolean isComment() { return false; }
        @Override public boolean isDTD() { return false; }
        @Override public boolean isCDATA() { return false; }
        @Override public boolean isSpace() { return false; }
        @Override public boolean isStartElement() { return false; }
        @Override public boolean isEndElement() { return false; }
        @Override public boolean isAttribute() { return true; }
        @Override public boolean isNamespace() { return false; }
        @Override public boolean isEndDocument() { return false; }
        @Override public boolean isStartDocument() { return false; }
        @Override public boolean isEntityReference() { return false; }
        @Override public boolean isProcessingInstruction() { return false; }
        @Override public boolean isCharacters() { return false; }
        @Override public boolean isComment() { return false; }
        @Override public boolean isDTD() { return false; }
        @Override public boolean isCDATA() { return false; }
        @Override public boolean isSpace() { return false; }

        @Override public String getDTDType() { return null; }
        @Override public boolean isSpecified() { return true; }
        @Override public String getSchemaType() { return null; }
        @Override public String getPrefix() { return null; }
        @Override public String getNamespaceURI() { return null; }
        @Override public String getLocalName() { return localName; }
        @Override public String getQualifiedName() { return localName; }
        @Override public String getAttributeType() { return null; }
        @Override public String getData() { return value; }
        @Override public String getText() { return value; }
        @Override public char[] getTextCharacters() { return value.toCharArray(); }
        @Override public int getTextStart() { return 0; }
        @Override public int getTextLength() { return value.length(); }
        @Override public String getSystemId() { return null; }
        @Override public String getPublicId() { return null; }
        @Override public String getBaseURI() { return null; }
        @Override public boolean hasNext() { return false; }
        @Override public XMLEvent nextEvent() { return null; }
        @Override public XMLEvent nextTag() { return null; }
        @Override public void require(int type, String namespaceURI, String localName) {}
        @Override public String getCharacterEncodingScheme() { return null; }
        @Override public String getVersion() { return null; }
        @Override public boolean isStandalone() { return false; }
        @Override public boolean standaloneSet() { return false; }
        @Override public String getEncoding() { return null; }
    }

    @Test
    public void constructorInitialisesFieldsCorrectly() {
        ElementPath path = new ElementPath();
        path.push("root");
        SimpleLocation loc = new SimpleLocation(5, 10);
        List<Attribute> attrs = Collections.singletonList(new SimpleAttribute("id", "123"));
        Iterator<Attribute> iterator = attrs.iterator();

        StartEvent event = new StartEvent(path, "myElement", iterator, loc);

        assertEquals("myElement", event.getName());
        assertSame(path, event.getElementPath());
        assertNotNull(event.getAttributeList());
        assertEquals(1, event.getAttributeList().size());
        assertEquals("id", event.getAttributeList().get(0).getName().getLocalPart());
    }

    @Test
    public void getAttributeListReturnsNullWhenNoAttributes() {
        ElementPath path = new ElementPath();
        SimpleLocation loc = new SimpleLocation(1, 1);
        // Empty iterator – populateAttributes will never create the list.
        Iterator<Attribute> emptyIter = Collections.emptyIterator();

        StartEvent event = new StartEvent(path, "empty", emptyIter, loc);

        assertNull(event.getAttributeList());
    }

    @Test
    public void getAttributeByNameFindsExistingAttribute() {
        ElementPath path = new ElementPath();
        SimpleLocation loc = new SimpleLocation(2, 3);
        List<Attribute> attrs = new ArrayList<>();
        attrs.add(new SimpleAttribute("first", "1"));
        attrs.add(new SimpleAttribute("second", "2"));
        StartEvent event = new StartEvent(path, "elem", attrs.iterator(), loc);

        Attribute found = event.getAttributeByName("second");
        assertNotNull(found);
        assertEquals("second", found.getName().getLocalPart());
        assertEquals("2", found.getValue());
    }

    @Test
    public void getAttributeByNameReturnsNullWhenNotPresent() {
        ElementPath path = new ElementPath();
        SimpleLocation loc = new SimpleLocation(2, 3);
        List<Attribute> attrs = Collections.singletonList(new SimpleAttribute("only", "value"));
        StartEvent event = new StartEvent(path, "elem", attrs.iterator(), loc);

        assertNull(event.getAttributeByName("missing"));
    }

    @Test
    public void getAttributeByNameReturnsNullWhenAttributeListIsNull() {
        ElementPath path = new ElementPath();
        SimpleLocation loc = new SimpleLocation(1, 1);
        Iterator<Attribute> emptyIter = Collections.emptyIterator();

        StartEvent event = new StartEvent(path, "elem", emptyIter, loc);

        assertNull(event.getAttributeByName("any"));
    }

    @Test
    public void toStringFormatsCorrectly() {
        ElementPath path = new ElementPath();
        SimpleLocation loc = new SimpleLocation(42, 7);
        StartEvent event = new StartEvent(path, "sampleTag", Collections.emptyIterator(), loc);

        String expected = "StartEvent(sampleTag)  [42,7]";
        assertEquals(expected, event.toString());
    }

    @Test
    public void elementPathIsReturnedUnmodified() {
        List<String> parts = new ArrayList<>();
        parts.add("a");
        parts.add("b");
        ElementPath original = new ElementPath(parts);
        SimpleLocation loc = new SimpleLocation(3, 4);
        StartEvent event = new StartEvent(original, "node", Collections.emptyIterator(), loc);

        // The same instance should be returned (no copying inside the constructor)
        assertSame(original, event.getElementPath());

        // Mutating the original after construction should be reflected in the event
        original.push("c");
        assertEquals("c", event.getElementPath().peekLast());
    }
}
