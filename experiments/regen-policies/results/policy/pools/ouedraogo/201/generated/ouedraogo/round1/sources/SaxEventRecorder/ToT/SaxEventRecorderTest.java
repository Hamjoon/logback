package ch.qos.logback.core.joran.event;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.xml.sax.InputSource;
import org.xml.sax.SAXParseException;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorderTest {

    /**
     * A very small concrete {@link Context} implementation that satisfies the
     * compiler. All methods return harmless defaults. No real status handling
     * is required because the test overrides the logging methods in the
     * {@link TestableSaxEventRecorder} subclass.
     */
    static class DummyContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return null; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return 0L; }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    /**
     * Subclass of {@link SaxEventRecorder} that disables all logging
     * (addInfo / addWarn / addError) so that a {@code null} {@link Context}
     * does not cause NPEs.
     */
    static class TestableSaxEventRecorder extends SaxEventRecorder {
        TestableSaxEventRecorder() {
            super(new DummyContext());
        }

        @Override public void addError(String msg) { /* no‑op */ }
        @Override public void addError(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addInfo(String msg) { /* no‑op */ }
        @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addWarn(String msg) { /* no‑op */ }
        @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }
    }

    /** -------------------------------------------------------------------- **/
    /** 1. resolveEntity must return an InputSource that contains a single   **/
    /**    space character regardless of the supplied identifiers.          **/
    /** -------------------------------------------------------------------- **/
    @Test
    public void testResolveEntityReturnsWhiteSpace() throws Exception {
        TestableSaxEventRecorder recorder = new TestableSaxEventRecorder();

        InputSource src = recorder.resolveEntity("publicId", "systemId");
        assertNotNull("InputSource must not be null", src);
        ByteArrayInputStream bis = (ByteArrayInputStream) src.getByteStream();
        byte[] buf = new byte[2];
        int read = bis.read(buf);
        assertEquals("Exactly one byte must be read", 1, read);
        assertEquals("The byte must be a space character", (byte) ' ', buf[0]);
    }

    /** -------------------------------------------------------------------- **/
    /** 2. isSpaceOnly must correctly recognise strings that contain only   **/
    /**    whitespace.                                                       **/
    /** -------------------------------------------------------------------- **/
    @Test
    public void testIsSpaceOnly() {
        TestableSaxEventRecorder recorder = new TestableSaxEventRecorder();

        assertTrue(recorder.isSpaceOnly("   \t\n"));
        assertFalse(recorder.isSpaceOnly("  a  "));
        assertFalse(recorder.isSpaceOnly(""));
    }

    /** -------------------------------------------------------------------- **/
    /** 3. getTagName must fallback to qName when localName is empty or null.**/
    /** -------------------------------------------------------------------- **/
    @Test
    public void testGetTagNameFallback() {
        TestableSaxEventRecorder recorder = new TestableSaxEventRecorder();

        assertEquals("fallback-to-qName", recorder.getTagName("", "fallback-to-qName"));
        assertEquals("fallback-to-qName", recorder.getTagName(null, "fallback-to-qName"));
        assertEquals("local", recorder.getTagName("local", "qName"));
    }

    /** -------------------------------------------------------------------- **/
    /** 4. getLastEvent must return null when no events have been recorded. **/
    /** -------------------------------------------------------------------- **/
    @Test
    public void testGetLastEventWhenEmpty() {
        TestableSaxEventRecorder recorder = new TestableSaxEventRecorder();
        assertNull("Last event should be null before any event", recorder.getLastEvent());
    }

    /** -------------------------------------------------------------------- **/
    /** 5. characters must concatenate consecutive body text into a single **/
    /**    BodyEvent and must ignore pure‑space text when there is no       **/
    /**    preceding BodyEvent.                                             **/
    /** -------------------------------------------------------------------- **/
    @Test
    public void testCharactersMergesAndIgnoresSpaces() {
        TestableSaxEventRecorder recorder = new TestableSaxEventRecorder();

        // simulate a start element so that characters are recorded
        recorder.startElement("", "root", "root", new org.xml.sax.helpers.AttributesImpl());

        recorder.characters("hello".toCharArray(), 0, 5);
        recorder.characters(" world".toCharArray(), 0, 6);
        // pure‑space – should be ignored because the previous event is a BodyEvent
        recorder.characters("   ".toCharArray(), 0, 3);

        List<SaxEvent> list = recorder.getSaxEventList();
        assertEquals("Exactly two events expected (Start + Body)", 2, list.size());
        assertTrue("Second event must be a BodyEvent", list.get(1) instanceof BodyEvent);
        BodyEvent body = (BodyEvent) list.get(1);
        assertEquals("Merged body text must be 'hello world'", "hello world", body.getBody());
    }

    /** -------------------------------------------------------------------- **/
    /** 6. recordEvents(InputStream) must correctly parse a simple XML       **/
    /**    document and produce the expected sequence of events.            **/
    /** -------------------------------------------------------------------- **/
    @Test
    public void testRecordEventsParsesSimpleXml() throws Exception {
        String xml = "<root>text</root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        TestableSaxEventRecorder recorder = new TestableSaxEventRecorder();

        recorder.recordEvents(is);

        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals("Three events expected (Start, Body, End)", 3, events.size());

        assertTrue(events.get(0) instanceof StartEvent);
        StartEvent start = (StartEvent) events.get(0);
        assertEquals("root", start.getLocalName());

        assertTrue(events.get(1) instanceof BodyEvent);
        BodyEvent body = (BodyEvent) events.get(1);
        assertEquals("text", body.getBody());

        assertTrue(events.get(2) instanceof EndEvent);
        EndEvent end = (EndEvent) events.get(2);
        assertEquals("root", end.getLocalName());
    }

    /** -------------------------------------------------------------------- **/
    /** 7. recordEvents must wrap an IOException into a JoranException.      **/
    /** -------------------------------------------------------------------- **/
    @Test(expected = JoranException.class)
    public void testRecordEventsIOExceptionIsWrapped() throws Exception {
        InputStream failing = new InputStream() {
            @Override public int read() throws IOException { throw new IOException("forced"); }
        };
        TestableSaxEventRecorder recorder = new TestableSaxEventRecorder();
        recorder.recordEvents(failing);
    }

    /** -------------------------------------------------------------------- **/
    /** 8. elementPath must be correctly updated by startElement / endElement**/
    /** -------------------------------------------------------------------- **/
    @Test
    public void testElementPathPushPop() throws Exception {
        TestableSaxEventRecorder recorder = new TestableSaxEventRecorder();

        recorder.startElement("", "a", "a", new org.xml.sax.helpers.AttributesImpl());
        assertEquals("Path size after first startElement", 1, recorder.elementPath.size());
        assertEquals("Top of path must be 'a'", "a", recorder.elementPath.peekLast());

        recorder.startElement("", "b", "b", new org.xml.sax.helpers.AttributesImpl());
        assertEquals("Path size after second startElement", 2, recorder.elementPath.size());
        assertEquals("Top of path must be 'b'", "b", recorder.elementPath.peekLast());

        recorder.endElement("", "b", "b");
        assertEquals("Path size after popping 'b'", 1, recorder.elementPath.size());
        assertEquals("Top of path must be back to 'a'", "a", recorder.elementPath.peekLast());

        recorder.endElement("", "a", "a");
        assertEquals("Path must be empty after final pop", 0, recorder.elementPath.size());
    }

    /** -------------------------------------------------------------------- **/
    /** 9. error / fatalError / warning must forward the message to the      **/
    /**    underlying ContextAwareImpl (which we have overridden to no‑op). **/
    /**    The purpose of the test is simply to ensure that the methods do  **/
    /**    not throw unexpected exceptions.                                 **/
    /** -------------------------------------------------------------------- **/
    @Test
    public void testSaxErrorHandlingMethodsDoNotThrow() throws Exception {
        TestableSaxEventRecorder recorder = new TestableSaxEventRecorder();
        SAXParseException spe = new SAXParseException("test", null, null, 1, 2);
        // The following calls should complete without throwing.
        recorder.error(spe);
        recorder.fatalError(spe);
        recorder.warning(spe);
    }
}
