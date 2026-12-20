package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Unit tests for {@link StaxEventRecorder}.
 *
 * The tests cover:
 * <ul>
 *   <li>construction and initial state</li>
 *   <li>successful parsing of simple, nested and CDATA‑containing XML</li>
 *   <li>behaviour when whitespace‑only character data is encountered</li>
 *   <li>the {@code getLastEvent()} helper method</li>
 *   <li>exception handling for malformed XML</li>
 * </ul>
 *
 * The test class lives in the same package as {@code StaxEventRecorder}
 * so it can access package‑private members (e.g. {@code getLastEvent()}).
 */
public class StaxEventRecorderTest {

    /**
     * A minimal {@link Context} implementation sufficient for the tests.
     * All methods either return harmless defaults or throw {@link UnsupportedOperationException}
     * when they are not required by the test logic.
     */
    private static class SimpleContext implements Context {

        private final ReentrantLock lock = new ReentrantLock();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { /* no‑op */ }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { /* no‑op */ }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "SimpleContext"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return lock; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** Helper to create a recorder with a simple context. */
    private StaxEventRecorder newRecorder() {
        return new StaxEventRecorder(new SimpleContext());
    }

    /** Helper to turn a String into an InputStream for the recorder. */
    private InputStream asStream(String xml) {
        return new ByteArrayInputStream(xml.getBytes());
    }

    @Test
    public void constructorCreatesEmptyEventList() {
        StaxEventRecorder recorder = newRecorder();
        assertNotNull("event list must be non‑null", recorder.getEventList());
        assertTrue("event list must be empty after construction", recorder.getEventList().isEmpty());
        assertNull("getLastEvent() should return null when list is empty", recorder.getLastEvent());
    }

    @Test
    public void recordSimpleElementProducesStartBodyEnd() throws Exception {
        String xml = "<root>hello</root>";
        StaxEventRecorder recorder = newRecorder();

        recorder.recordEvents(asStream(xml));

        List<StaxEvent> events = recorder.getEventList();
        assertThat(events, hasSize(3));

        assertTrue(events.get(0) instanceof StartEvent);
        assertTrue(events.get(1) instanceof BodyEvent);
        assertTrue(events.get(2) instanceof EndEvent);

        StartEvent start = (StartEvent) events.get(0);
        assertEquals("root", start.getName());

        BodyEvent body = (BodyEvent) events.get(1);
        // In Logback BodyEvent#getName() returns the accumulated character data.
        assertEquals("hello", body.getName());

        EndEvent end = (EndEvent) events.get(2);
        assertEquals("root", end.getName());

        // verify getLastEvent reflects the last (EndEvent)
        assertSame(end, recorder.getLastEvent());
    }

    @Test
    public void recordCdataAndTextAreMergedIntoSingleBodyEvent() throws Exception {
        // The XML contains three separate character events (text, CDATA, text)
        String xml = "<root>first<![CDATA[second]]>third</root>";
        StaxEventRecorder recorder = newRecorder();

        recorder.recordEvents(asStream(xml));

        List<StaxEvent> events = recorder.getEventList();
        assertThat(events, hasSize(3));
        assertTrue(events.get(0) instanceof StartEvent);
        assertTrue(events.get(1) instanceof BodyEvent);
        assertTrue(events.get(2) instanceof EndEvent);

        BodyEvent body = (BodyEvent) events.get(1);
        // The three parts must be concatenated
        assertEquals("firstsecondthird", body.getName());
    }

    @Test
    public void whitespaceOnlyCharactersAreIgnored() throws Exception {
        String xml = "<root>   \n\t  </root>";
        StaxEventRecorder recorder = newRecorder();

        recorder.recordEvents(asStream(xml));

        List<StaxEvent> events = recorder.getEventList();
        // Only start and end events – whitespace should not create a BodyEvent
        assertThat(events, hasSize(2));
        assertTrue(events.get(0) instanceof StartEvent);
        assertTrue(events.get(1) instanceof EndEvent);
    }

    @Test
    public void recordNestedElementsAndMixedText() throws Exception {
        String xml = "<root>first<child>second</child>third</root>";
        StaxEventRecorder recorder = newRecorder();

        recorder.recordEvents(asStream(xml));

        List<StaxEvent> events = recorder.getEventList();
        // Expected sequence: start(root), body(first), start(child), body(second), end(child), body(third), end(root)
        assertThat(events, hasSize(7));

        assertThat(events.get(0), instanceOf(StartEvent.class));
        assertEquals("root", ((StartEvent) events.get(0)).getName());

        assertThat(events.get(1), instanceOf(BodyEvent.class));
        assertEquals("first", ((BodyEvent) events.get(1)).getName());

        assertThat(events.get(2), instanceOf(StartEvent.class));
        assertEquals("child", ((StartEvent) events.get(2)).getName());

        assertThat(events.get(3), instanceOf(BodyEvent.class));
        assertEquals("second", ((BodyEvent) events.get(3)).getName());

        assertThat(events.get(4), instanceOf(EndEvent.class));
        assertEquals("child", ((EndEvent) events.get(4)).getName());

        assertThat(events.get(5), instanceOf(BodyEvent.class));
        assertEquals("third", ((BodyEvent) events.get(5)).getName());

        assertThat(events.get(6), instanceOf(EndEvent.class));
        assertEquals("root", ((EndEvent) events.get(6)).getName());

        // verify that getLastEvent returns the final EndEvent
        assertSame(events.get(6), recorder.getLastEvent());
    }

    @Test
    public void getLastEventReturnsNullWhenNoEventsRecorded() {
        StaxEventRecorder recorder = newRecorder();
        assertNull("getLastEvent should be null on a fresh recorder", recorder.getLastEvent());
    }

    @Test(expected = JoranException.class)
    public void malformedXmlThrowsJoranException() throws Exception {
        String malformed = "<root><unclosed></root>";
        StaxEventRecorder recorder = newRecorder();
        recorder.recordEvents(asStream(malformed));
    }
}
