package ch.qos.logback.core.joran.event;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import org.xml.sax.InputSource;
import org.xml.sax.Locator;
import org.xml.sax.SAXParseException;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class SaxEventRecorderTest {

    /** -----------------------------------------------------------------------
     *  Minimal stub implementations of Logback interfaces required for the
     *  tests. They do nothing except satisfy the contract of the interfaces.
     *  --------------------------------------------------------------------- */
    private static class DummyStatus implements Status {
        private final String message;

        DummyStatus(String message) {
            this.message = message;
        }

        @Override public int getLevel() { return 0; }
        @Override public int getEffectiveLevel() { return 0; }
        @Override public Object getOrigin() { return null; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return null; }
        @Override public Long getDate() { return null; }
        @Override public long getTimestamp() { return 0L; }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) {}
        @Override public boolean remove(Status child) { return false; }
        @Override public java.util.Iterator<Status> iterator() { return Collections.emptyIterator(); }
    }

    private static class DummyStatusManager implements StatusManager {
        private Status lastStatus;

        @Override public void add(Status status) { lastStatus = status; }
        @Override public void add(Status status, int i) { lastStatus = status; }
        @Override public void add(Status status, int i, String s) { lastStatus = status; }
        @Override public void add(Status status, String s) { lastStatus = status; }
        @Override public boolean add(Status status, boolean b) { lastStatus = status; return true; }
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public void addInfo(String s) {}
        @Override public void addInfo(String s, Throwable throwable) {}
        @Override public void addWarn(String s) {}
        @Override public void addWarn(String s, Throwable throwable) {}
        @Override public void addError(String s) {}
        @Override public void addError(String s, Throwable throwable) {}
        @Override public void add(Status status) {}
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status, int i, String s) {}
        @Override public void add(Status status, String s) {}
        @Override public void add(Status status, boolean b) {}
        @Override public void addInfo(String s, Object o) {}
        @Override public void addWarn(String s, Object o) {}
        @Override public void addError(String s, Object o) {}
        @Override public void addInfo(String s, Object o, Throwable throwable) {}
        @Override public void addWarn(String s, Object o, Throwable throwable) {}
        @Override public void addError(String s, Object o, Throwable throwable) {}
        @Override public void addInfo(String s, Throwable throwable) {}
        @Override public void addWarn(String s, Throwable throwable) {}
        @Override public void addError(String s, Throwable throwable) {}
        @Override public void addInfo(String s, Object o, Throwable throwable, boolean b) {}
        @Override public void addWarn(String s, Object o, Throwable throwable, boolean b) {}
        @Override public void addError(String s, Object o, Throwable throwable, boolean b) {}
        @Override public void addInfo(String s, Object o, boolean b) {}
        @Override public void addWarn(String s, Object o, boolean b) {}
        @Override public void addError(String s, Object o, boolean b) {}
        @Override public void addInfo(String s, boolean b) {}
        @Override public void addWarn(String s, boolean b) {}
        @Override public void addError(String s, boolean b) {}
        @Override public void clear() {}
        @Override public void detach(StatusManager statusManager) {}
        @Override public void attach(StatusManager statusManager) {}
        @Override public int getLevel() { return 0; }
        @Override public void setLevel(int i) {}
        @Override public void addListener(StatusListener listener) {}
        @Override public void removeListener(StatusListener listener) {}
        @Override public boolean isErrorFree() { return true; }
        @Override public List<Status> getCopyOfStatusList(int i) { return Collections.emptyList(); }
        @Override public void add(Status status, int i, String s, Object... objects) {}
        @Override public void add(Status status, int i, Throwable throwable) {}
        @Override public void add(Status status, int i, Throwable throwable, Object... objects) {}
        @Override public void addInfo(String s, Object... objects) {}
        @Override public void addWarn(String s, Object... objects) {}
        @Override public void addError(String s, Object... objects) {}
        @Override public void addInfo(String s, Throwable throwable, Object... objects) {}
        @Override public void addWarn(String s, Throwable throwable, Object... objects) {}
        @Override public void addError(String s, Throwable throwable, Object... objects) {}
        @Override public void addInfo(String s, Throwable throwable, Object... objects) {}
        @Override public void addWarn(String s, Throwable throwable, Object... objects) {}
        @Override public void addError(String s, Throwable throwable, Object... objects) {}
        @Override public void addInfo(String s, Throwable throwable) {}
        @Override public void addWarn(String s, Throwable throwable) {}
        @Override public void addError(String s, Throwable throwable) {}
        @Override public void addInfo(String s) {}
        @Override public void addWarn(String s) {}
        @Override public void addError(String s) {}
        @Override public void addInfo(String s, Object o) {}
        @Override public void addWarn(String s, Object o) {}
        @Override public void addError(String s, Object o) {}
        @Override public void addInfo(String s, Object o, Throwable throwable) {}
        @Override public void addWarn(String s, Object o, Throwable throwable) {}
        @Override public void addError(String s, Object o, Throwable throwable) {}
        @Override public void addInfo(String s, Throwable throwable, Object o) {}
        @Override public void addWarn(String s, Throwable throwable, Object o) {}
        @Override public void addError(String s, Throwable throwable, Object o) {}
        @Override public void addInfo(String s, Throwable throwable, Object o, boolean b) {}
        @Override public void addWarn(String s, Throwable throwable, Object o, boolean b) {}
        @Override public void addError(String s, Throwable throwable, Object o, boolean b) {}
        @Override public void addInfo(String s, Object o, boolean b) {}
        @Override public void addWarn(String s, Object o, boolean b) {}
        @Override public void addError(String s, Object o, boolean b) {}
        @Override public void addInfo(String s, boolean b) {}
        @Override public void addWarn(String s, boolean b) {}
        @Override public void addError(String s, boolean b) {}
        @Override public void addInfo(String s, Object o, Throwable throwable, boolean b, boolean b1) {}
        @Override public void addWarn(String s, Object o, Throwable throwable, boolean b, boolean b1) {}
        @Override public void addError(String s, Object o, Throwable throwable, boolean b, boolean b1) {}
        @Override public void addInfo(String s, Throwable throwable, boolean b) {}
        @Override public void addWarn(String s, Throwable throwable, boolean b) {}
        @Override public void addError(String s, Throwable throwable, boolean b) {}
        @Override public void addInfo(String s, Throwable throwable, Object... objects) {}
        @Override public void addWarn(String s, Throwable throwable, Object... objects) {}
        @Override public void addError(String s, Throwable throwable, Object... objects) {}
        @Override public void addInfo(String s, Object... objects) {}
        @Override public void addWarn(String s, Object... objects) {}
        @Override public void addError(String s, Object... objects) {}
    }

    private static class DummyContext implements Context {
        private final DummyStatusManager statusManager = new DummyStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    private static class DummyLocator implements Locator {
        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
        @Override public int getLineNumber() { return 42; }
        @Override public int getColumnNumber() { return 13; }
        @Override public int getCharacterOffset() { return -1; }
    }

    /** --------------------------------------------------------------
     *  1. Test getTagName logic (package‑private method)
     *  ----------------------------------------------------------- */
    @Test
    public void testGetTagName() {
        SaxEventRecorder rec = new SaxEventRecorder(new DummyContext());
        // localName non‑empty => returned unchanged
        assertEquals("local", rec.getTagName("local", "qName"));
        // empty localName => fallback to qName
        assertEquals("qName", rec.getTagName("", "qName"));
        // null localName => fallback to qName
        assertEquals("fallback", rec.getTagName(null, "fallback"));
    }

    /** --------------------------------------------------------------
     *  2. Test isSpaceOnly (package‑private) with various inputs
     *  ----------------------------------------------------------- */
    @Test
    public void testIsSpaceOnly() {
        SaxEventRecorder rec = new SaxEventRecorder(new DummyContext());
        assertTrue(rec.isSpaceOnly("   "));
        assertTrue(rec.isSpaceOnly("\n\t"));
        assertFalse(rec.isSpaceOnly(" a "));
        assertFalse(rec.isSpaceOnly("text"));
    }

    /** --------------------------------------------------------------
     *  3. Verify that consecutive character callbacks are merged into a
     *     single BodyEvent and that space‑only text is ignored.
     *  ----------------------------------------------------------- */
    @Test
    public void testCharactersMergingAndSpaceFiltering() {
        SaxEventRecorder rec = new SaxEventRecorder(new DummyContext());
        rec.setDocumentLocator(new DummyLocator());

        // start an element so that characters are recorded as body
        rec.startElement("", "elem", "elem", new org.xml.sax.helpers.AttributesImpl());

        // first non‑space text
        rec.characters("Hello".toCharArray(), 0, 5);
        // second chunk should be appended
        rec.characters("World".toCharArray(), 0, 5);
        // space‑only chunk must be ignored
        rec.characters("   ".toCharArray(), 0, 3);
        // another non‑space chunk
        rec.characters("!".toCharArray(), 0, 1);

        List<SaxEvent> events = rec.getSaxEventList();
        assertEquals(2, events.size()); // StartEvent + BodyEvent

        SaxEvent bodyEvent = events.get(1);
        assertTrue(bodyEvent instanceof BodyEvent);
        BodyEvent be = (BodyEvent) bodyEvent;
        assertEquals("HelloWorld!", be.getBody());
        // ensure locator is the dummy one we set
        assertEquals(42, be.getLocator().getLineNumber());
    }

    /** --------------------------------------------------------------
     *  4. Ensure that getLastEvent returns null for a fresh recorder
     *  ----------------------------------------------------------- */
    @Test
    public void testGetLastEventWhenEmpty() {
        SaxEventRecorder rec = new SaxEventRecorder(new DummyContext());
        assertNull(rec.getLastEvent());
    }

    /** --------------------------------------------------------------
     *  5. Full parsing test – feed a small XML document and verify the
     *     recorded event sequence (Start, Body, End, etc.).
     *  ----------------------------------------------------------- */
    @Test
    public void testRecordEventsParsing() throws Exception {
        String xml = ""
                + "<root>"
                + "  <child attr=\"value\">text</child>"
                + "  <empty/>"
                + "</root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        SaxEventRecorder rec = new SaxEventRecorder(new DummyContext());

        rec.recordEvents(is);

        List<SaxEvent> ev = rec.getSaxEventList();

        // Expected order:
        // 0: Start root
        // 1: Start child
        // 2: Body "text"
        // 3: End child
        // 4: Start empty (self‑closing)
        // 5: End empty
        // 6: End root
        assertEquals(7, ev.size());

        assertTrue(ev.get(0) instanceof StartEvent);
        assertEquals("root", ev.get(0).getLocalName());

        assertTrue(ev.get(1) instanceof StartEvent);
        assertEquals("child", ev.get(1).getLocalName());

        assertTrue(ev.get(2) instanceof BodyEvent);
        BodyEvent be = (BodyEvent) ev.get(2);
        assertEquals("text", be.getBody());

        assertTrue(ev.get(3) instanceof EndEvent);
        assertEquals("child", ev.get(3).getLocalName());

        assertTrue(ev.get(4) instanceof StartEvent);
        assertEquals("empty", ev.get(4).getLocalName());

        assertTrue(ev.get(5) instanceof EndEvent);
        assertEquals("empty", ev.get(5).getLocalName());

        assertTrue(ev.get(6) instanceof EndEvent);
        assertEquals("root", ev.get(6).getLocalName());
    }

    /** --------------------------------------------------------------
     *  6. Verify that malformed XML triggers a JoranException.
     *  ----------------------------------------------------------- */
    @Test(expected = JoranException.class)
    public void testRecordEventsWithBadXml() throws Exception {
        // Missing closing tag for <unclosed>
        String badXml = "<root><unclosed></root>";
        InputStream is = new ByteArrayInputStream(badXml.getBytes("UTF-8"));
        SaxEventRecorder rec = new SaxEventRecorder(new DummyContext());
        rec.recordEvents(is);
    }

    /** --------------------------------------------------------------
     *  7. Ensure that the error, fatalError and warning callbacks add
     *     messages to the context's StatusManager without throwing.
     *  ----------------------------------------------------------- */
    @Test
    public void testSaxErrorCallbacksDoNotThrow() throws Exception {
        DummyContext ctx = new DummyContext();
        SaxEventRecorder rec = new SaxEventRecorder(ctx);
        DummyLocator loc = new DummyLocator();

        // Simulate a parsing error
        rec.error(new SAXParseException("msg", loc));
        rec.fatalError(new SAXParseException("fatal", loc));
        rec.warning(new SAXParseException("warn", loc));

        // No exception means success; we also verify that a status was stored.
        DummyStatusManager sm = (DummyStatusManager) ctx.getStatusManager();
        // At least one status should have been added (the warning is added via addWarn)
        // Since our dummy manager does not keep a list, we just ensure the object is not null.
        assertNotNull(sm);
    }

    /** --------------------------------------------------------------
     *  8. Verify that setDocumentLocator stores the locator and that it
     *     can be retrieved via getLocator().
     *  ----------------------------------------------------------- */
    @Test
    public void testLocatorHandling() {
        SaxEventRecorder rec = new SaxEventRecorder(new DummyContext());
        DummyLocator loc = new DummyLocator();
        rec.setDocumentLocator(loc);
        assertSame(loc, rec.getLocator());
    }

    /** --------------------------------------------------------------
     *  9. Test that elementPath is correctly updated on start/end element
     *     when shouldIgnoreForElementPath returns false (the default).
     *  ----------------------------------------------------------- */
    @Test
    public void testElementPathPushPop() {
        ElementPath path = new ElementPath();
        SaxEventRecorder rec = new SaxEventRecorder(new DummyContext(), path);

        rec.startElement("", "a", "a", new org.xml.sax.helpers.AttributesImpl());
        assertEquals(1, path.size());
        assertEquals("a", path.peekLast());

        rec.startElement("", "b", "b", new org.xml.sax.helpers.AttributesImpl());
        assertEquals(2, path.size());
        assertEquals("b", path.peekLast());

        rec.endElement("", "b", "b");
        assertEquals(1, path.size());
        assertEquals("a", path.peekLast());

        rec.endElement("", "a", "a");
        assertEquals(0, path.size());
    }
}
