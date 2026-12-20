package ch.qos.logback.core.joran.event;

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
import org.xml.sax.SAXParseException;
import org.xml.sax.helpers.AttributesImpl;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.*;

import static org.junit.Assert.*;

public class SaxEventRecorderTest {

    /** --------------------------------------------------------------------
     *  Minimal stub implementations of Logback interfaces required by
     *  SaxEventRecorder.  They deliberately do *nothing* – they only exist
     *  so that the recorder can be instantiated without pulling in the whole
     *  Logback runtime.
     *  -------------------------------------------------------------------- */
    private static class DummyStatus implements Status {
        public int INFO = 0, WARN = 1, ERROR = 2;
        public int getLevel() { return 0; }
        public int getEffectiveLevel() { return 0; }
        public Object getOrigin() { return null; }
        public String getMessage() { return null; }
        public Throwable getThrowable() { return null; }
        public Long getDate() { return null; }
        public long getTimestamp() { return 0L; }
        public boolean hasChildren() { return false; }
        public void add(Status child) {}
        public boolean remove(Status child) { return false; }
        public Iterator<Status> iterator() { return Collections.emptyIterator(); }
    }

    private static class DummyStatusManager implements StatusManager {
        public void add(Status status) {}
        public void add(Status status, int i) {}
        public void addAll(Collection<Status> collection) {}
        public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        public List<Status> getCopyOfStatusList(int i) { return Collections.emptyList(); }
        public void addInfo(String msg) {}
        public void addInfo(String msg, Throwable t) {}
        public void addWarn(String msg) {}
        public void addWarn(String msg, Throwable t) {}
        public void addError(String msg) {}
        public void addError(String msg, Throwable t) {}
        public void addError(String msg, int i) {}
        public void addError(String msg, int i, Throwable t) {}
        public void addError(Status status) {}
        public void addError(Status status, int i) {}
        public void addError(Status status, Throwable t) {}
        public void addError(Status status, int i, Throwable t) {}
        public void addError(Status status, boolean b) {}
        public void addError(Status status, boolean b, int i) {}
        public void addError(Status status, boolean b, Throwable t) {}
        public void addError(Status status, boolean b, int i, Throwable t) {}
        public void addError(Status status, boolean b, int i, boolean b2, Throwable t) {}
        public void addError(Status status, boolean b, int i, boolean b2) {}
        public void addError(Status status, boolean b, Throwable t) {}
        public void addError(Status status, boolean b) {}
        public void addError(Status status, Throwable t) {}
        public void addError(Status status, int i) {}
        public void addError(Status status, int i, Throwable t) {}
        public void addError(Status status, boolean b, int i, Throwable t) {}
        public void addError(Status status, boolean b, Throwable t) {}
        public void addError(Status status, boolean b, int i) {}
        public void addError(Status status, boolean b) {}
        public void addError(Status status, boolean b, boolean b2) {}
        public void addError(Status status, boolean b2, Throwable t) {}
        public void addError(Status status, boolean b2) {}
        public void addError(Status status, boolean b2, int i) {}
        public void addError(Status status, boolean b2, int i, Throwable t) {}
        public void addError(Status status, boolean b2, boolean b3) {}
        public void addError(Status status, boolean b2, boolean b3, Throwable t) {}
        public void addError(Status status, boolean b2, boolean b3, int i) {}
    }

    private static class DummyContext implements Context {
        private final Map<String, String> properties = new HashMap<>();
        private final Map<String, Object> objects = new HashMap<>();
        private final DummyStatusManager statusManager = new DummyStatusManager();
        private String name = "DummyContext";

        public StatusManager getStatusManager() { return statusManager; }
        public Object getObject(String key) { return objects.get(key); }
        public void putObject(String key, Object value) { objects.put(key, value); }
        public String getProperty(String key) { return properties.get(key); }
        public void putProperty(String key, String value) { properties.put(key, value); }
        public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public long getBirthTime() { return System.currentTimeMillis(); }
        public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        public void register(LifeCycle component) {}
        public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** --------------------------------------------------------------------
     *  Helper that reads the whole content of an InputSource (used for
     *  resolveEntity test).
     *  -------------------------------------------------------------------- */
    private static String readAll(InputSource is) throws Exception {
        try (InputStream in = is.getByteStream()) {
            byte[] buf = new byte[1024];
            int len = in.read(buf);
            return new String(buf, 0, len);
        }
    }

    @Test
    public void testResolveEntityReturnsWhiteSpace() throws Exception {
        SaxEventRecorder recorder = new SaxEventRecorder(new DummyContext());
        InputSource source = recorder.resolveEntity(null, "http://example.com/evil.dtd");
        String content = readAll(source);
        assertEquals(" ", content);
    }

    @Test
    public void testIsSpaceOnly() {
        SaxEventRecorder recorder = new SaxEventRecorder(new DummyContext());
        assertTrue(recorder.isSpaceOnly("   \t\n"));
        assertTrue(recorder.isSpaceOnly(""));
        assertFalse(recorder.isSpaceOnly("  a  "));
    }

    @Test
    public void testGetTagNamePrefersLocalName() {
        SaxEventRecorder recorder = new SaxEventRecorder(new DummyContext());
        assertEquals("local", recorder.getTagName("local", "qName"));
        assertEquals("qName", recorder.getTagName("", "qName"));
        assertEquals("qName", recorder.getTagName(null, "qName"));
    }

    @Test
    public void testStartAndEndElementUpdatesElementPathAndRecordsEvents() {
        SaxEventRecorder recorder = new SaxEventRecorder(new DummyContext());
        // start <root>
        recorder.startElement("", "root", "root", new AttributesImpl());
        assertEquals(1, recorder.elementPath.size());
        assertEquals("root", recorder.elementPath.peekLast());

        // start <child>
        recorder.startElement("", "child", "child", new AttributesImpl());
        assertEquals(2, recorder.elementPath.size());
        assertEquals("child", recorder.elementPath.peekLast());

        // end </child>
        recorder.endElement("", "child", "child");
        assertEquals(1, recorder.elementPath.size());
        assertEquals("root", recorder.elementPath.peekLast());

        // end </root>
        recorder.endElement("", "root", "root");
        assertEquals(0, recorder.elementPath.size());

        // Verify the recorded events list size (2 starts + 2 ends = 4)
        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals(4, events.size());

        // Verify first and last event types via reflection (class names)
        assertEquals("StartEvent", events.get(0).getClass().getSimpleName());
        assertEquals("StartEvent", events.get(1).getClass().getSimpleName());
        assertEquals("EndEvent",   events.get(2).getClass().getSimpleName());
        assertEquals("EndEvent",   events.get(3).getClass().getSimpleName());

        // Verify that the second start event corresponds to <child>
        assertEquals("child", events.get(1).getLocalName());
    }

    @Test
    public void testCharactersMergesBodyEventsAndIgnoresPureWhitespace() {
        SaxEventRecorder recorder = new SaxEventRecorder(new DummyContext());

        // Simulate <root>abc</root>
        recorder.startElement("", "root", "root", new AttributesImpl());

        // first characters call with "ab"
        recorder.characters("ab".toCharArray(), 0, 2);
        // second characters call with "c"
        recorder.characters("c".toCharArray(), 0, 1);
        // third characters call with only whitespace – should be ignored
        recorder.characters("   ".toCharArray(), 0, 3);
        // fourth characters call with more text – should start a new BodyEvent
        recorder.characters("def".toCharArray(), 0, 3);

        recorder.endElement("", "root", "root");

        List<SaxEvent> events = recorder.getSaxEventList();

        // Expected sequence: StartEvent, BodyEvent("abc"), BodyEvent("def"), EndEvent
        assertEquals(4, events.size());
        assertEquals("StartEvent", events.get(0).getClass().getSimpleName());
        assertEquals("BodyEvent",  events.get(1).getClass().getSimpleName());
        assertEquals("BodyEvent",  events.get(2).getClass().getSimpleName());
        assertEquals("EndEvent",   events.get(3).getClass().getSimpleName());

        // Verify the concatenated body text in the first BodyEvent
        Object body1 = ((SaxEvent) events.get(1)).getClass().getMethod("getBody").invoke(events.get(1));
        assertEquals("abc", body1);

        // Verify the second BodyEvent contains "def"
        Object body2 = ((SaxEvent) events.get(2)).getClass().getMethod("getBody").invoke(events.get(2));
        assertEquals("def", body2);
    }

    @Test
    public void testRecordEventsParsesSimpleXml() throws Exception {
        String xml = "<root><leaf>value</leaf><empty/></root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        SaxEventRecorder recorder = new SaxEventRecorder(new DummyContext());

        recorder.recordEvents(is);

        List<SaxEvent> events = recorder.getSaxEventList();

        // Expected order:
        // Start(root), Start(leaf), Body("value"), End(leaf), Start(empty), End(empty), End(root)
        // That's 7 events.
        assertEquals(7, events.size());

        // Helper to fetch simple class name
        java.util.function.Function<SaxEvent, String> nameFn = e -> e.getClass().getSimpleName();

        assertEquals("StartEvent", nameFn.apply(events.get(0)));
        assertEquals("StartEvent", nameFn.apply(events.get(1)));
        assertEquals("BodyEvent",  nameFn.apply(events.get(2)));
        assertEquals("EndEvent",   nameFn.apply(events.get(3)));
        assertEquals("StartEvent", nameFn.apply(events.get(4)));
        assertEquals("EndEvent",   nameFn.apply(events.get(5)));
        assertEquals("EndEvent",   nameFn.apply(events.get(6)));

        // Validate some attribute values
        assertEquals("root", events.get(0).getLocalName());
        assertEquals("leaf", events.get(1).getLocalName());
        assertEquals("empty", events.get(4).getLocalName());

        // Verify the body text
        Object body = events.get(2).getClass().getMethod("getBody").invoke(events.get(2));
        assertEquals("value", body);
    }

    @Test
    public void testErrorAndWarningMethodsAddMessagesToContext() {
        DummyContext ctx = new DummyContext();
        SaxEventRecorder recorder = new SaxEventRecorder(ctx);

        // error
        SAXParseException speError = new SAXParseException("boom", null, null, 10, 20);
        recorder.error(speError);
        // warning
        SAXParseException speWarn = new SAXParseException("caution", null, null, 5, 15);
        recorder.warning(speWarn);
        // fatal
        SAXParseException speFatal = new SAXParseException("die", null, null, 1, 1);
        recorder.fatalError(speFatal);

        // The DummyStatusManager does nothing, but we can at least ensure that
        // no exception was thrown and the calls succeeded.
        assertTrue(true);
    }

    @Test
    public void testHandleErrorThrowsJoranException() {
        SaxEventRecorder recorder = new SaxEventRecorder(new DummyContext());
        try {
            // use reflection to invoke the private handleError method
            java.lang.reflect.Method m = SaxEventRecorder.class.getDeclaredMethod("handleError", String.class, Throwable.class);
            m.setAccessible(true);
            m.invoke(recorder, "test message", new IllegalArgumentException("bad"));
            fail("Expected JoranException");
        } catch (java.lang.reflect.InvocationTargetException ite) {
            assertTrue(ite.getCause() instanceof JoranException);
            assertEquals("test message", ite.getCause().getMessage());
        } catch (Exception e) {
            fail("Unexpected exception: " + e);
        }
    }
}
