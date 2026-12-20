package ch.qos.logback.core.joran.event;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.Status;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;
import org.xml.sax.InputSource;
import org.xml.sax.SAXParseException;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class SaxEventRecorderTest {

    /* --------------------------------------------------------------
     * Minimal stub implementations required by SaxEventRecorder
     * -------------------------------------------------------------- */
    private static class DummyStatus implements Status {
        @Override public int getLevel() { return 0; }
        @Override public int getEffectiveLevel() { return 0; }
        @Override public Object getOrigin() { return null; }
        @Override public String getMessage() { return null; }
        @Override public Throwable getThrowable() { return null; }
        @Override public Long getDate() { return null; }
        @Override public long getTimestamp() { return 0L; }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) {}
        @Override public boolean remove(Status child) { return false; }
        @Override public Iterator<Status> iterator() { return Collections.emptyIterator(); }
    }

    private static class DummyStatusManager implements StatusManager {
        private final List<Status> list = new ArrayList<>();
        @Override public void add(Status status) { list.add(status); }
        // The real interface contains many more methods; we provide no‑op
        // implementations for the ones we do not need.
        @Override public void addAll(List<Status> statuses) {}
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(list); }
        @Override public void clear() { list.clear(); }
        @Override public boolean contains(Status status) { return list.contains(status); }
        @Override public int getLevel() { return 0; }
        // other methods (if any) are left with empty bodies
    }

    private static class DummyContext implements Context {
        private final DummyStatusManager statusManager = new DummyStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(); }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /**
     * A thin subclass that silences all ContextAware callbacks (addError,
     * addWarn, addInfo). This allows us to focus on the logic of the recorder
     * without having to provide a fully‑featured StatusManager.
     */
    private static class TestRecorder extends SaxEventRecorder {
        TestRecorder() {
            super(new DummyContext());
        }

        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addStatus(Status status) {}
    }

    /* --------------------------------------------------------------
     * 1. resolveEntity – basic functionality & edge cases
     * -------------------------------------------------------------- */
    @Test
    public void testResolveEntityReturnsWhitespaceInputSource() throws Exception {
        TestRecorder recorder = new TestRecorder();
        InputSource is = recorder.resolveEntity(null, "http://example.com/evil.dtd");
        assertNotNull(is);
        InputStream stream = is.getByteStream();
        assertNotNull(stream);
        byte[] buf = new byte[10];
        int read = stream.read(buf);
        assertEquals(1, read);
        assertEquals(' ', buf[0]);
    }

    /* --------------------------------------------------------------
     * 2. recordEvents – simple well‑formed XML
     * -------------------------------------------------------------- */
    @Test
    public void testRecordEventsParsesSimpleXml() throws Exception {
        TestRecorder recorder = new TestRecorder();
        String xml = "<root>Hello World</root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        recorder.recordEvents(is);

        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals(3, events.size());

        assertTrue(events.get(0) instanceof StartEvent);
        assertTrue(events.get(1) instanceof BodyEvent);
        assertTrue(events.get(2) instanceof EndEvent);

        // verify that the body text is exactly what we supplied
        BodyEvent body = (BodyEvent) events.get(1);
        // BodyEvent does not expose its text directly; we use reflection as a last resort
        java.lang.reflect.Field f = BodyEvent.class.getDeclaredField("body");
        f.setAccessible(true);
        String bodyText = (String) f.get(body);
        assertEquals("Hello World", bodyText);
    }

    /* --------------------------------------------------------------
     * 3. characters – space‑only handling and concatenation
     * -------------------------------------------------------------- */
    @Test
    public void testCharactersHandlesSpaceOnlyAndConcatenates() throws Exception {
        TestRecorder recorder = new TestRecorder();

        // space‑only – should be ignored
        recorder.characters("   ".toCharArray(), 0, 3);
        assertTrue(recorder.getSaxEventList().isEmpty());

        // first non‑space body
        recorder.characters("abc".toCharArray(), 0, 3);
        assertEquals(1, recorder.getSaxEventList().size());
        assertTrue(recorder.getSaxEventList().get(0) instanceof BodyEvent);

        // second call should append to the same BodyEvent
        recorder.characters("def".toCharArray(), 0, 3);
        assertEquals(1, recorder.getSaxEventList().size()); // still only one event

        BodyEvent body = (BodyEvent) recorder.getSaxEventList().get(0);
        java.lang.reflect.Field f = BodyEvent.class.getDeclaredField("body");
        f.setAccessible(true);
        String bodyText = (String) f.get(body);
        assertEquals("abcdef", bodyText);
    }

    /* --------------------------------------------------------------
     * 4. getTagName – localName vs qName fallback
     * -------------------------------------------------------------- */
    @Test
    public void testGetTagNameUsesLocalOrQName() {
        TestRecorder recorder = new TestRecorder();

        // localName present – should be returned
        String tag1 = recorder.getTagName("local", "qName");
        assertEquals("local", tag1);

        // localName empty – fallback to qName
        String tag2 = recorder.getTagName("", "fallback");
        assertEquals("fallback", tag2);

        // both null – qName is null, result is null (acceptable)
        String tag3 = recorder.getTagName(null, null);
        assertNull(tag3);
    }

    /* --------------------------------------------------------------
     * 5. recordEvents – malformed XML triggers JoranException
     * -------------------------------------------------------------- */
    @Test(expected = JoranException.class)
    public void testRecordEventsThrowsOnMalformedXml() throws Exception {
        TestRecorder recorder = new TestRecorder();
        String badXml = "<root><unclosed></root>";
        InputStream is = new ByteArrayInputStream(badXml.getBytes("UTF-8"));
        recorder.recordEvents(is);
    }

    /* --------------------------------------------------------------
     * 6. recordEvents – IOException from InputStream is wrapped
     * -------------------------------------------------------------- */
    @Test(expected = JoranException.class)
    public void testRecordEventsHandlesIOException() throws Exception {
        TestRecorder recorder = new TestRecorder();

        InputStream badStream = new InputStream() {
            @Override public int read() throws IOException {
                throw new IOException("forced I/O error");
            }
        };
        recorder.recordEvents(badStream);
    }

    /* --------------------------------------------------------------
     * 7. error / fatalError / warning – ensure they do not throw
     * -------------------------------------------------------------- */
    @Test
    public void testErrorHandlingMethodsDoNotThrow() throws Exception {
        TestRecorder recorder = new TestRecorder();

        SAXParseException spe = new SAXParseException("msg", null, 1, 2);
        // none of these should propagate an exception
        recorder.error(spe);
        recorder.fatalError(spe);
        recorder.warning(spe);
    }
}
