package ch.qos.logback.core.joran.event.stax;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link StaxEventRecorder}.
 *
 * The tests exercise the public API (constructor, {@code recordEvents},
 * {@code getEventList}) and, via the public API, the private helper methods
 * that build the internal {@link StaxEvent} list.
 *
 * A very small {@link Context} implementation is provided locally; the
 * recorder only needs a non‑null context for construction.
 */
public class StaxEventRecorderTest {

    /** Minimal {@link Context} implementation – all methods return harmless defaults. */
    private static class DummyContext implements Context {
        @Override public ch.qos.logback.core.spi.StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return java.util.Collections.emptyMap(); }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** Helper that creates a recorder with a dummy context. */
    private StaxEventRecorder newRecorder() {
        return new StaxEventRecorder(new DummyContext());
    }

    /** Utility to feed a string as an InputStream to the recorder. */
    private InputStream asStream(String xml) {
        return new ByteArrayInputStream(xml.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    @Test
    public void testSimpleElementWithBody() throws Exception {
        String xml = "<root>hello</root>";
        StaxEventRecorder recorder = newRecorder();
        recorder.recordEvents(asStream(xml));

        List<StaxEvent> events = recorder.getEventList();
        assertEquals(3, events.size());

        // 0 – start element
        assertTrue(events.get(0) instanceof StartEvent);
        StartEvent start = (StartEvent) events.get(0);
        assertEquals("root", start.getName());
        // the path stored in the start event should contain exactly one element: "root"
        ElementPath path = start.getElementPath(); // assume getter exists; if not, use reflection
        assertNotNull(path);
        assertEquals(1, path.size());
        assertEquals("root", path.peekLast());

        // 1 – body event
        assertTrue(events.get(1) instanceof BodyEvent);
        BodyEvent body = (BodyEvent) events.get(1);
        assertEquals("hello", body.getData());

        // 2 – end element
        assertTrue(events.get(2) instanceof EndEvent);
        EndEvent end = (EndEvent) events.get(2);
        assertEquals("root", end.getName());

        // after processing the whole document the internal element path must be empty
        // (we can reach it via reflection because it is package‑private)
        java.lang.reflect.Field pathField = StaxEventRecorder.class.getDeclaredField("globalElementPath");
        pathField.setAccessible(true);
        ElementPath globalPath = (ElementPath) pathField.get(recorder);
        assertEquals(0, globalPath.size());
    }

    @Test
    public void testWhitespaceOnlyCharactersAreIgnored() throws Exception {
        String xml = "<root>   \n\t  </root>";
        StaxEventRecorder recorder = newRecorder();
        recorder.recordEvents(asStream(xml));

        List<StaxEvent> events = recorder.getEventList();
        // Expect only start and end events – the whitespace should be dropped
        assertEquals(2, events.size());
        assertTrue(events.get(0) instanceof StartEvent);
        assertTrue(events.get(1) instanceof EndEvent);
    }

    @Test
    public void testMixedContentAndNestedElements() throws Exception {
        String xml = "<root>first<child/>second</root>";
        StaxEventRecorder recorder = newRecorder();
        recorder.recordEvents(asStream(xml));

        List<StaxEvent> events = recorder.getEventList();
        assertEquals(5, events.size());

        // 0 – <root> start
        assertTrue(events.get(0) instanceof StartEvent);
        assertEquals("root", ((StartEvent) events.get(0)).getName());

        // 1 – body "first"
        assertTrue(events.get(1) instanceof BodyEvent);
        assertEquals("first", ((BodyEvent) events.get(1)).getData());

        // 2 – <child/> start (empty element => start + end)
        assertTrue(events.get(2) instanceof StartEvent);
        assertEquals("child", ((StartEvent) events.get(2)).getName());

        // 3 – </child> end
        assertTrue(events.get(3) instanceof EndEvent);
        assertEquals("child", ((EndEvent) events.get(3)).getName());

        // 4 – body "second"
        assertTrue(events.get(4) instanceof BodyEvent);
        assertEquals("second", ((BodyEvent) events.get(4)).getData());

        // The final end element for </root> is added after the loop finishes;
        // we verify that the recorder's internal path is empty.
        java.lang.reflect.Field pathField = StaxEventRecorder.class.getDeclaredField("globalElementPath");
        pathField.setAccessible(true);
        ElementPath globalPath = (ElementPath) pathField.get(recorder);
        assertEquals(0, globalPath.size());
    }

    @Test
    public void testConsecutiveCharacterEventsAreAppendedToSameBodyEvent() throws Exception {
        // The XML contains two character sections separated by a CDATA section.
        // StAX will deliver them as separate CHARACTERS events.
        String xml = "<root>abc<![CDATA[def]]>ghi</root>";
        StaxEventRecorder recorder = newRecorder();
        recorder.recordEvents(asStream(xml));

        List<StaxEvent> events = recorder.getEventList();
        // Expected: start, body (abc), body (def), body (ghi), end
        // Because the recorder appends to the existing BodyEvent only when the
        // previous event *is* a BodyEvent, we will end up with a *single* BodyEvent
        // whose data is "abcdefghi".
        assertEquals(3, events.size());

        assertTrue(events.get(0) instanceof StartEvent);
        assertTrue(events.get(1) instanceof BodyEvent);
        assertTrue(events.get(2) instanceof EndEvent);

        BodyEvent body = (BodyEvent) events.get(1);
        assertEquals("abcdefghi", body.getData());
    }

    @Test
    public void testGetLastEventReturnsNullWhenNoEvents() throws Exception {
        StaxEventRecorder recorder = newRecorder();

        // Use reflection to invoke the package‑private getLastEvent()
        java.lang.reflect.Method getLastEvent = StaxEventRecorder.class.getDeclaredMethod("getLastEvent");
        getLastEvent.setAccessible(true);
        Object result = getLastEvent.invoke(recorder);
        assertNull(result);
    }

    @Test
    public void testGetLastEventAfterAddingStartAndEnd() throws Exception {
        String xml = "<a></a>";
        StaxEventRecorder recorder = newRecorder();
        recorder.recordEvents(asStream(xml));

        // After processing, the last event should be the EndEvent for "a"
        java.lang.reflect.Method getLastEvent = StaxEventRecorder.class.getDeclaredMethod("getLastEvent");
        getLastEvent.setAccessible(true);
        StaxEvent last = (StaxEvent) getLastEvent.invoke(recorder);
        assertTrue(last instanceof EndEvent);
        assertEquals("a", ((EndEvent) last).getName());
    }

    @Test
    public void testRecordEventsPropagatesXmlStreamExceptionAsJoranException() {
        StaxEventRecorder recorder = newRecorder();
        // Provide a malformed XML that will cause a parsing error
        String malformed = "<root><unclosed></root>";
        InputStream stream = asStream(malformed);
        try {
            recorder.recordEvents(stream);
            fail("Expected JoranException");
        } catch (JoranException je) {
            // The cause should be an XMLStreamException
            assertTrue(je.getCause() instanceof javax.xml.stream.XMLStreamException);
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }
}
