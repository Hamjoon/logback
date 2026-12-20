package ch.qos.logback.core.joran.event;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.InputSource;
import org.xml.sax.SAXParseException;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.helpers.LocatorImpl;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SaxEventRecorder}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods – basic “happy path” usage.</li>
 *   <li>Edge cases such as empty/space‑only character data, null inputs and malformed XML.</li>
 *   <li>Exception handling – ensuring that parsing errors are wrapped in {@link JoranException}.</li>
 * </ul>
 *
 * No external mocking frameworks are used for Logback‑specific interfaces; a very small
 * concrete {@link SimpleContext} implementation supplies the required {@link StatusManager}
 * contract.
 */
public class SaxEventRecorderTest {

    /* ------------------------------------------------------------
     *  Minimal Context / StatusManager implementations required
     *  for the recorder to operate without throwing NPEs.
     * ------------------------------------------------------------ */
    private static class SimpleStatusManager implements StatusManager {
        @Override public void add(Status status) { /* no‑op */ }
        @Override public void addInfo(String msg) { /* no‑op */ }
        @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addWarn(String msg) { /* no‑op */ }
        @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addError(String msg) { /* no‑op */ }
        @Override public void addError(String msg, Throwable ex) { /* no‑op */ }
        // The rest of the StatusManager API (iteration, etc.) is not needed for the tests.
    }

    private static class SimpleContext implements Context {
        private final SimpleStatusManager sm = new SimpleStatusManager();

        @Override public StatusManager getStatusManager()               { return sm; }
        @Override public Object getObject(String key)                  { return null; }
        @Override public void putObject(String key, Object value)      { /* no‑op */ }
        @Override public String getProperty(String key)                { return null; }
        @Override public void putProperty(String key, String value)    { /* no‑op */ }
        @Override public Map<String, String> getCopyOfPropertyMap()    { return Collections.emptyMap(); }
        @Override public String getName()                              { return "simple-context"; }
        @Override public void setName(String name)                     { /* no‑op */ }
        @Override public long getBirthTime()                           { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock()          { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService()          { return Executors.newSingleThreadExecutor(); }
        @Override public void register(LifeCycle component)           { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> f) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator g) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener l) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent e) { /* no‑op */ }
        // Default methods from the interface are inherited unchanged.
    }

    /* ------------------------------------------------------------
     *  Helper to create a recorder with the simple context.
     * ------------------------------------------------------------ */
    private SaxEventRecorder newRecorder() {
        return new SaxEventRecorder(new SimpleContext());
    }

    /* ------------------------------------------------------------
     *  1. Basic startElement / endElement handling
     * ------------------------------------------------------------ */
    @Test
    public void testStartAndEndElementCreatesCorrectEvents() {
        SaxEventRecorder recorder = newRecorder();

        // simulate <test/>
        recorder.startElement("", "test", "test", new AttributesImpl());
        recorder.endElement("", "test", "test");

        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals(2, events.size());

        // first event must be a StartEvent (subclass of SaxEvent)
        SaxEvent start = events.get(0);
        assertEquals("test", start.getLocalName());
        assertEquals("", start.getNamespaceURI());
        assertEquals("test", start.getQName());

        // second event must be an EndEvent
        SaxEvent end = events.get(1);
        assertEquals("test", end.getLocalName());
        assertEquals("", end.getNamespaceURI());
        assertEquals("test", end.getQName());
    }

    /* ------------------------------------------------------------
     *  2. characters() – normal text creates a BodyEvent
     * ------------------------------------------------------------ */
    @Test
    public void testCharactersCreatesBodyEvent() {
        SaxEventRecorder recorder = newRecorder();

        recorder.startElement("", "root", "root", new AttributesImpl());
        recorder.characters("hello".toCharArray(), 0, 5);
        recorder.endElement("", "root", "root");

        List<SaxEvent> events = recorder.getSaxEventList();
        // Expect: StartEvent, BodyEvent, EndEvent
        assertEquals(3, events.size());

        SaxEvent body = events.get(1);
        // BodyEvent extends SaxEvent – the stored text is not directly exposed,
        // but we can check that the event is *not* a StartEvent/EndEvent by
        // confirming the class name contains "Body".
        assertTrue(body.getClass().getSimpleName().contains("Body"));
    }

    /* ------------------------------------------------------------
     *  3. characters() – space‑only text must be ignored
     * ------------------------------------------------------------ */
    @Test
    public void testSpaceOnlyCharactersAreIgnored() {
        SaxEventRecorder recorder = newRecorder();

        recorder.startElement("", "root", "root", new AttributesImpl());
        recorder.characters("   ".toCharArray(), 0, 3); // only spaces
        recorder.endElement("", "root", "root");

        List<SaxEvent> events = recorder.getSaxEventList();
        // Expect only StartEvent and EndEvent – no BodyEvent.
        assertEquals(2, events.size());
        assertTrue(events.get(0).getClass().getSimpleName().contains("Start"));
        assertTrue(events.get(1).getClass().getSimpleName().contains("End"));
    }

    /* ------------------------------------------------------------
     *  4. getTagName fallback when localName is empty
     * ------------------------------------------------------------ */
    @Test
    public void testGetTagNameFallsBackToQName() {
        SaxEventRecorder recorder = newRecorder();

        // localName empty, qName supplied – this is the situation when the parser
        // reports a qualified name but no local name (e.g., no namespace support).
        recorder.startElement("", "", "fallbackTag", new AttributesImpl());
        recorder.endElement("", "", "fallbackTag");

        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals(2, events.size());

        SaxEvent start = events.get(0);
        assertEquals("fallbackTag", start.getLocalName()); // tag name derived from qName
        SaxEvent end = events.get(1);
        assertEquals("fallbackTag", end.getLocalName());
    }

    /* ------------------------------------------------------------
     *  5. recordEvents(InputStream) – successful parsing
     * ------------------------------------------------------------ */
    @Test
    public void testRecordEventsParsesSimpleXml() throws Exception {
        String xml = "<root><child>data</child></root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));

        SaxEventRecorder recorder = newRecorder();
        recorder.recordEvents(is);

        List<SaxEvent> events = recorder.getSaxEventList();
        // Expected sequence: Start(root), Start(child), Body(data), End(child), End(root)
        assertEquals(5, events.size());

        assertTrue(events.get(0).getClass().getSimpleName().contains("Start"));
        assertTrue(events.get(1).getClass().getSimpleName().contains("Start"));
        assertTrue(events.get(2).getClass().getSimpleName().contains("Body"));
        assertTrue(events.get(3).getClass().getSimpleName().contains("End"));
        assertTrue(events.get(4).getClass().getSimpleName().contains("End"));
    }

    /* ------------------------------------------------------------
     *  6. recordEvents(InputStream) – malformed XML leads to JoranException
     * ------------------------------------------------------------ */
    @Test(expected = JoranException.class)
    public void testRecordEventsWithMalformedXmlThrowsJoranException() throws Exception {
        // Missing closing tag for <child>
        String malformed = "<root><child>oops</root>";
        InputStream is = new ByteArrayInputStream(malformed.getBytes("UTF-8"));

        SaxEventRecorder recorder = newRecorder();
        recorder.recordEvents(is);
    }

    /* ------------------------------------------------------------
     *  7. recordEvents(InputStream) – null InputStream causes NPE
     * ------------------------------------------------------------ */
    @Test(expected = NullPointerException.class)
    public void testRecordEventsWithNullInputStream() throws Exception {
        SaxEventRecorder recorder = newRecorder();
        recorder.recordEvents((InputStream) null);
    }

    /* ------------------------------------------------------------
     *  8. Locator handling – setDocumentLocator / getLocator
     * ------------------------------------------------------------ */
    @Test
    public void testLocatorSetAndGet() {
        SaxEventRecorder recorder = newRecorder();
        LocatorImpl loc = new LocatorImpl();
        loc.setLineNumber(42);
        loc.setColumnNumber(7);

        recorder.setDocumentLocator(loc);
        assertSame(loc, recorder.getLocator());
    }

    /* ------------------------------------------------------------
     *  9. Context getter / setter delegation
     * ------------------------------------------------------------ */
    @Test
    public void testContextGetSetDelegatesToImpl() {
        SimpleContext ctx1 = new SimpleContext();
        SimpleContext ctx2 = new SimpleContext();

        SaxEventRecorder recorder = new SaxEventRecorder(ctx1);
        assertSame(ctx1, recorder.getContext());

        recorder.setContext(ctx2);
        assertSame(ctx2, recorder.getContext());
    }

    /* ------------------------------------------------------------
     *  10. error / fatalError / warning – they must not throw
     *      (they simply delegate to the ContextAwareImpl).
     * ------------------------------------------------------------ */
    @Test
    public void testErrorHandlingMethodsDoNotThrow() throws Exception {
        SaxEventRecorder recorder = newRecorder();

        SAXParseException spe = new SAXParseException("msg", "publicId", "systemId", 1, 2);
        // The methods declare SAXException but the default implementation does not re‑throw
        recorder.error(spe);
        recorder.fatalError(spe);
        recorder.warning(spe);
        // If no exception propagates the test passes.
    }
}
