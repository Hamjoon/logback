package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.InputSource;
import org.xml.sax.SAXParseException;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.helpers.LocatorImpl;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link SaxEventRecorder}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public constructors and basic getters.</li>
 *   <li>Successful XML parsing and the creation of {@link StartEvent},
 *       {@link BodyEvent} and {@link EndEvent} objects.</li>
 *   <li>Behaviour of {@code characters()} when whitespace‑only text is
 *       encountered.</li>
 *   <li>Appending of character data to an existing {@link BodyEvent}.</li>
 *   <li>Utility methods {@code getTagName}, {@code getLastEvent},
 *       {@code isSpaceOnly} and element‑path handling.</li>
 *   <li>Edge cases such as empty event list and null/empty tag names.</li>
 * </ul>
 *
 * A minimal {@link Context} implementation is **not** required because the
 * {@code SaxEventRecorder} is exercised only through the successful parsing
 * path where no error handling (and therefore no use of the context) occurs.
 * The recorder is therefore instantiated with a {@code null} context.
 */
public class SaxEventRecorderTest {

    /** Helper to create a recorder with a {@code null} context. */
    private SaxEventRecorder newRecorder() {
        return new SaxEventRecorder(null);
    }

    /** Helper to create a recorder with a custom {@link ElementPath}. */
    private SaxEventRecorder newRecorderWithPath(ElementPath path) {
        return new SaxEventRecorder(null, path);
    }

    /** -------------------------------------------------------------------- */
    /** 1.  Public constructors and basic getters                               */
    /** -------------------------------------------------------------------- */

    @Test
    public void constructorWithoutElementPath_initialisesFields() {
        SaxEventRecorder rec = new SaxEventRecorder(null);
        assertNotNull("elementPath must be created", rec.elementPath);
        assertEquals("initial event list must be empty", 0, rec.getSaxEventList().size());
    }

    @Test
    public void constructorWithElementPath_usesProvidedPath() {
        ElementPath path = new ElementPath();
        path.push("pre");
        SaxEventRecorder rec = new SaxEventRecorder(null, path);
        // the recorder should keep the same instance (no copy)
        assertSame("elementPath should be the same instance passed in", path, rec.elementPath);
    }

    @Test
    public void locatorGetterSetterWork() {
        SaxEventRecorder rec = newRecorder();
        LocatorImpl loc = new LocatorImpl();
        loc.setLineNumber(10);
        rec.setDocumentLocator(loc);
        assertSame("Locator getter must return the same instance set earlier", loc, rec.getLocator());
    }

    /** -------------------------------------------------------------------- */
    /** 2.  Simple XML parsing – start, body, end events                        */
    /** -------------------------------------------------------------------- */

    @Test
    public void recordEvents_parsesSimpleXml_createsCorrectEvents() throws Exception {
        String xml = "<root>Hello World</root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        SaxEventRecorder rec = newRecorder();

        rec.recordEvents(is);

        List<SaxEvent> events = rec.getSaxEventList();
        assertEquals("Three events expected (start, body, end)", 3, events.size());

        assertTrue("First event must be a StartEvent", events.get(0) instanceof StartEvent);
        assertTrue("Second event must be a BodyEvent", events.get(1) instanceof BodyEvent);
        assertTrue("Third event must be an EndEvent", events.get(2) instanceof EndEvent);

        StartEvent start = (StartEvent) events.get(0);
        assertEquals("Tag name must be 'root'", "root", start.getLocalName());

        BodyEvent body = (BodyEvent) events.get(1);
        assertEquals("Body text must match XML content", "Hello World", body.getBody());

        EndEvent end = (EndEvent) events.get(2);
        assertEquals("Tag name must be 'root'", "root", end.getLocalName());
    }

    /** -------------------------------------------------------------------- */
    /** 3.  Whitespace‑only character data is ignored                           */
    /** -------------------------------------------------------------------- */

    @Test
    public void characters_whitespaceOnly_isIgnored() throws Exception {
        String xml = "<root>   \n\t  </root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        SaxEventRecorder rec = newRecorder();

        rec.recordEvents(is);

        List<SaxEvent> events = rec.getSaxEventList();
        // only start and end events – no BodyEvent
        assertEquals("Only start and end events expected", 2, events.size());
        assertTrue(events.get(0) instanceof StartEvent);
        assertTrue(events.get(1) instanceof EndEvent);
    }

    /** -------------------------------------------------------------------- */
    /** 4.  Consecutive character callbacks are concatenated into a single BodyEvent */
    /** -------------------------------------------------------------------- */

    @Test
    public void characters_multipleCalls_appendToSameBodyEvent() {
        SaxEventRecorder rec = newRecorder();

        // Simulate SAX callbacks manually
        rec.startElement("", "root", "root", new AttributesImpl());

        char[] part1 = "Hello".toCharArray();
        rec.characters(part1, 0, part1.length);

        char[] part2 = " World".toCharArray();
        rec.characters(part2, 0, part2.length);

        rec.endElement("", "root", "root");

        List<SaxEvent> events = rec.getSaxEventList();
        assertEquals("Three events expected", 3, events.size());
        assertTrue(events.get(1) instanceof BodyEvent);
        BodyEvent body = (BodyEvent) events.get(1);
        assertEquals("Body should contain concatenated text", "Hello World", body.getBody());
    }

    /** -------------------------------------------------------------------- */
    /** 5.  getTagName behaviour                                                  */
    /** -------------------------------------------------------------------- */

    @Test
    public void getTagName_localNameProvided_returnsLocalName() {
        SaxEventRecorder rec = newRecorder();
        String tag = rec.getTagName("local", "qName");
        assertEquals("Should return the local name when it is non‑empty", "local", tag);
    }

    @Test
    public void getTagName_localNameEmpty_usesQName() {
        SaxEventRecorder rec = newRecorder();
        String tag = rec.getTagName("", "qNameOnly");
        assertEquals("When local name is empty, qName must be used", "qNameOnly", tag);
    }

    @Test
    public void getTagName_localNameNull_usesQName() {
        SaxEventRecorder rec = newRecorder();
        String tag = rec.getTagName(null, "fallback");
        assertEquals("When local name is null, qName must be used", "fallback", tag);
    }

    /** -------------------------------------------------------------------- */
    /** 6.  getLastEvent returns null on empty list                               */
    /** -------------------------------------------------------------------- */

    @Test
    public void getLastEvent_emptyList_returnsNull() {
        SaxEventRecorder rec = newRecorder();
        assertNull("Empty recorder must return null for getLastEvent()", rec.getLastEvent());
    }

    /** -------------------------------------------------------------------- */
    /** 7.  isSpaceOnly correctly identifies whitespace strings                  */
    /** -------------------------------------------------------------------- */

    @Test
    public void isSpaceOnly_variousInputs() {
        SaxEventRecorder rec = newRecorder();

        assertTrue("String with only spaces should be true", rec.isSpaceOnly("   "));
        assertTrue("String with tabs and newlines should be true", rec.isSpaceOnly("\t\n  "));
        assertFalse("Non‑whitespace string should be false", rec.isSpaceOnly(" a "));
        assertFalse("Empty string is considered space‑only (trim gives length 0) – per implementation it returns true", rec.isSpaceOnly(""));
    }

    /** -------------------------------------------------------------------- */
    /** 8.  ElementPath is updated correctly on start/end elements            */
    /** -------------------------------------------------------------------- */

    @Test
    public void elementPath_pushAndPop_onStartAndEndElement() {
        ElementPath path = new ElementPath();
        SaxEventRecorder rec = newRecorderWithPath(path);

        rec.startElement("", "parent", "parent", new AttributesImpl());
        assertEquals("Path size after first startElement", 1, path.size());
        assertEquals("First element on path", "parent", path.peekLast());

        rec.startElement("", "child", "child", new AttributesImpl());
        assertEquals("Path size after nested startElement", 2, path.size());
        assertEquals("Top of path after nested start", "child", path.peekLast());

        rec.endElement("", "child", "child");
        assertEquals("Path size after endElement", 1, path.size());
        assertEquals("Top of path after popping child", "parent", path.peekLast());

        rec.endElement("", "parent", "parent");
        assertEquals("Path should be empty after final endElement", 0, path.size());
    }

    /** -------------------------------------------------------------------- */
    /** 9.  recordEvents(InputStream) delegates to InputSource correctly       */
    /** -------------------------------------------------------------------- */

    @Test
    public void recordEvents_inputStream_delegatesToInputSource() throws Exception {
        // The same XML as in test 2, but we invoke the InputStream overload
        String xml = "<root>data</root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        SaxEventRecorder rec = newRecorder();

        rec.recordEvents(is); // no exception expected

        List<SaxEvent> events = rec.getSaxEventList();
        assertEquals("Three events expected", 3, events.size());
        assertTrue(events.get(1) instanceof BodyEvent);
        assertEquals("Body text must be 'data'", "data", ((BodyEvent) events.get(1)).getBody());
    }

    /** -------------------------------------------------------------------- */
    /** 10.  error(), fatalError() and warning() simply forward to the context  */
    /**      – they must not throw unexpected exceptions.                     */
    /** -------------------------------------------------------------------- */

    @Test
    public void errorWarningFatalError_doNotThrowWhenContextIsNull() throws Exception {
        SaxEventRecorder rec = newRecorder();
        SAXParseException spe = new SAXParseException("msg", new LocatorImpl());

        // These methods declare throwing SAXException, but the implementation
        // only logs via ContextAwareImpl, which tolerates a null context.
        rec.error(spe);
        rec.fatalError(spe);
        rec.warning(spe);
        // No assertions – the test passes if no exception propagates.
    }

}
