package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class StartEventTest {

    /** Helper to create a simple Locator implementation. */
    private static Locator locator(final int line, final int column) {
        return new Locator() {
            @Override public String getPublicId() { return null; }
            @Override public String getSystemId() { return null; }
            @Override public int getLineNumber() { return line; }
            @Override public int getColumnNumber() { return column; }
            @Override public int getCharacterOffset() { return -1; }
            @Override public void setPublicId(String publicId) {}
            @Override public void setSystemId(String systemId) {}
            @Override public void setLineNumber(int lineNumber) {}
            @Override public void setColumnNumber(int columnNumber) {}
        };
    }

    /** 
     * Expert‑1: typical use case – non‑empty attribute list, verify that 
     * {@link StartEvent#getAttributes()} returns an immutable snapshot and that 
     * {@link StartEvent#toString()} formats the event correctly.
     */
    @Test
    public void typicalUseCase_snapshotAndToString() {
        // build attribute list
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "id", "id", "CDATA", "123");
        attrs.addAttribute("", "name", "name", "CDATA", "test");

        // original ElementPath (could be empty – not used in toString)
        ElementPath path = new ElementPath();

        Locator loc = locator(10, 20);
        StartEvent event = new StartEvent(path, "http://example.com", "local", "qName", attrs, loc);

        // Verify that the stored attributes are a snapshot (modifying original does not affect event)
        attrs.addAttribute("", "extra", "extra", "CDATA", "shouldNotAppear");
        Attributes stored = event.getAttributes();
        assertEquals("Number of attributes should be 2", 2, stored.getLength());
        assertEquals("id", stored.getLocalName(0));
        assertEquals("123", stored.getValue(0));
        assertEquals("name", stored.getLocalName(1));
        assertEquals("test", stored.getValue(1));

        // Verify toString format
        String expected = "StartEvent(qName id=\"123\" name=\"test\")  [10,20]";
        assertEquals(expected, event.toString());
    }

    /** 
     * Expert‑2: edge case – empty attribute list and null ElementPath; 
     * ensure toString still works and does not throw.
     */
    @Test
    public void emptyAttributes_andEmptyElementPath() {
        AttributesImpl emptyAttrs = new AttributesImpl(); // no attributes
        ElementPath emptyPath = new ElementPath(); // empty path

        Locator loc = locator(1, 1);
        StartEvent event = new StartEvent(emptyPath, "", "", "emptyEvent", emptyAttrs, loc);

        // getAttributes should return an empty Attributes implementation
        Attributes stored = event.getAttributes();
        assertNotNull(stored);
        assertEquals(0, stored.getLength());

        // toString should contain only the qName and locator info
        String expected = "StartEvent(emptyEvent)  [1,1]";
        assertEquals(expected, event.toString());
    }

    /** 
     * Expert‑3: error scenario – passing a {@code null} Attributes reference. 
     * The constructor copies the supplied Attributes via {@code new AttributesImpl(attributes)} 
     * which should throw a {@link NullPointerException}. The test asserts that the exception is thrown.
     */
    @Test(expected = NullPointerException.class)
    public void constructorNullAttributes_throwsNPE() {
        ElementPath path = new ElementPath();
        Locator loc = locator(5, 5);
        // This should raise NPE because AttributesImpl cannot be constructed with null
        new StartEvent(path, "ns", "local", "qName", null, loc);
    }

    /** 
     * Additional sanity check – ensure the elementPath reference stored in the event 
     * is exactly the one supplied (no defensive copy is made). This is useful for callers 
     * that rely on object identity.
     */
    @Test
    public void elementPathReferenceIsPreserved() {
        ElementPath path = new ElementPath();
        path.push("root");
        Locator loc = locator(2, 3);
        StartEvent event = new StartEvent(path, "", "", "evt", new AttributesImpl(), loc);

        // The event should expose the same instance (reference equality)
        assertSame("ElementPath reference should be preserved", path, event.elementPath);
    }
}
