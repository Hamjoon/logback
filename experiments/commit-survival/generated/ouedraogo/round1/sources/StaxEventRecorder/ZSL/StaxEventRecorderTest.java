package ch.qos.logback.core.joran.event.stax;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

/**
 * Unit tests for {@link StaxEventRecorder}.
 *
 * The tests use a very small {@link Context} implementation (SimpleContext) because
 * {@link StaxEventRecorder} only needs a non‑null context to be set.  All tests
 * exercise the public API of the recorder (constructor, {@code recordEvents},
 * {@code getEventList}) and also use package‑private {@code getLastEvent}
 * to verify internal state.
 *
 * The XML strings are deliberately simple so that the expected sequence of
 * {@link StaxEvent} objects (StartEvent, BodyEvent, EndEvent) can be asserted
 * without needing to depend on the internal implementation of the StAX parser.
 */
public class StaxEventRecorderTest {

    private SimpleContext context;
    private StaxEventRecorder recorder;

    @Before
    public void setUp() {
        context = new SimpleContext();
        recorder = new StaxEventRecorder(context);
    }

    /**
     * Verify that a well‑formed XML document produces the expected sequence of
     * events: start‑element, body (if any), end‑element.
     */
    @Test
    public void testRecordEventsSimpleXml() throws Exception {
        String xml = "<root><child>text</child></root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        recorder.recordEvents(is);

        List<StaxEvent> events = recorder.getEventList();
        assertEquals("Exactly five events expected", 5, events.size());

        // 0 – Start root
        assertTrue(events.get(0) instanceof StartEvent);
        StartEvent startRoot = (StartEvent) events.get(0);
        assertEquals("root", startRoot.getName());
        ElementPath rootPath = startRoot.getPath();
        assertEquals(1, rootPath.size());
        assertEquals("root", rootPath.peekLast());

        // 1 – Start child
        assertTrue(events.get(1) instanceof StartEvent);
        StartEvent startChild = (StartEvent) events.get(1);
        assertEquals("child", startChild.getName());
        ElementPath childPath = startChild.getPath();
        assertEquals(2, childPath.size());
        assertEquals("root", childPath.get(0));
        assertEquals("child", childPath.peekLast());

        // 2 – Body ("text")
        assertTrue(events.get(2) instanceof BodyEvent);
        BodyEvent body = (BodyEvent) events.get(2);
        assertEquals("text", body.getBody());

        // 3 – End child
        assertTrue(events.get(3) instanceof EndEvent);
        EndEvent endChild = (EndEvent) events.get(3);
        assertEquals("child", endChild.getName());

        // 4 – End root
        assertTrue(events.get(4) instanceof EndEvent);
        EndEvent endRoot = (EndEvent) events.get(4);
        assertEquals("root", endRoot.getName());

        // Verify that getLastEvent (package‑private) returns the final EndEvent
        StaxEvent last = recorder.getLastEvent();
        assertSame(endRoot, last);
    }

    /**
     * Whitespace‑only character events that appear between elements must be
     * ignored unless they are part of a body (i.e. preceded by a BodyEvent).
     */
    @Test
    public void testWhitespaceIsIgnoredBetweenElements() throws Exception {
        // The spaces and newlines between tags are whitespace‑only.
        String xml = "<root>   <child></child>   </root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        recorder.recordEvents(is);

        List<StaxEvent> events = recorder.getEventList();
        // Expected: start root, start child, end child, end root (no BodyEvent)
        assertEquals(4, events.size());

        assertTrue(events.get(0) instanceof StartEvent);
        assertEquals("root", ((StartEvent) events.get(0)).getName());

        assertTrue(events.get(1) instanceof StartEvent);
        assertEquals("child", ((StartEvent) events.get(1)).getName());

        assertTrue(events.get(2) instanceof EndEvent);
        assertEquals("child", ((EndEvent) events.get(2)).getName());

        assertTrue(events.get(3) instanceof EndEvent);
        assertEquals("root", ((EndEvent) events.get(3)).getName());
    }

    /**
     * When the XML is malformed the recorder must wrap the underlying
     * {@link XMLStreamException} in a {@link JoranException}.
     */
    @Test(expected = JoranException.class)
    public void testMalformedXmlThrowsJoranException() throws Exception {
        // Missing closing tag for <root>
        String malformed = "<root><child></root>";
        InputStream is = new ByteArrayInputStream(malformed.getBytes("UTF-8"));
        recorder.recordEvents(is);
    }

    /**
     * Verify that a newly created recorder (no events recorded) returns {@code null}
     * from {@code getLastEvent()}.
     */
    @Test
    public void testGetLastEventWhenEmpty() {
        assertNull("No events recorded yet – last event should be null", recorder.getLastEvent());
    }

    /**
     * Simple stub implementation of {@link Context}.  Only the methods required
     * by {@link ContextAwareBase} are implemented; the rest return harmless defaults.
     */
    private static class SimpleContext implements Context {

        @Override
        public StatusManager getStatusManager() {
            return null;
        }

        @Override
        public Object getObject(String key) {
            return null;
        }

        @Override
        public void putObject(String key, Object value) {
            // no‑op
        }

        @Override
        public String getProperty(String key) {
            return null;
        }

        @Override
        public void putProperty(String key, String value) {
            // no‑op
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return Collections.emptyMap();
        }

        @Override
        public String getName() {
            return "SimpleContext";
        }

        @Override
        public void setName(String name) {
            // no‑op
        }

        @Override
        public long getBirthTime() {
            return System.currentTimeMillis();
        }

        @Override
        public Object getConfigurationLock() {
            return new Object();
        }

        @Override
        public ScheduledExecutorService getScheduledExecutorService() {
            return null;
        }

        @Override
        public ExecutorService getExecutorService() {
            return null;
        }

        @Override
        public ExecutorService getAlternateExecutorService() {
            return null;
        }

        @Override
        public void register(LifeCycle component) {
            // no‑op
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
            // no‑op
        }

        @Override
        public SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op
        }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            // no‑op
        }

        @Override
        public void addStatus(Status status) {
            // no‑op
        }

        @Override
        public void addInfo(String msg) {
            // no‑op
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addWarn(String msg) {
            // no‑op
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addError(String msg) {
            // no‑op
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op
        }
    }
}
