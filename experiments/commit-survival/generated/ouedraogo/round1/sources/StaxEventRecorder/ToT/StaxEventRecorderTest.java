package ch.qos.logback.core.joran.event.stax;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;

import javax.xml.stream.XMLStreamException;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link StaxEventRecorder}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>normal parsing of a simple XML document (start, body, end events)</li>
 *   <li>whitespace handling – pure whitespace should be ignored, whitespace after text must be merged</li>
 *   <li>behaviour of the package‑private {@code getLastEvent()}</li>
 *   <li>exception handling – malformed XML is wrapped into {@link JoranException}</li>
 * </ul>
 *
 * <p>Only public constructors / methods that appear in the supplied source are used.
 * No mocking frameworks are employed – a tiny concrete {@link Context} implementation
 * is provided locally.
 */
public class StaxEventRecorderTest {

    /** Minimal {@link Context} implementation needed by {@link StaxEventRecorder}. */
    private static class SimpleContext implements Context {

        private final Map<String, String> properties = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }

        @Override public Object getObject(String key) { return null; }

        @Override public void putObject(String key, Object value) { /* no‑op */ }

        @Override public String getProperty(String key) { return properties.get(key); }

        @Override public void putProperty(String key, String value) { properties.put(key, value); }

        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }

        @Override public String getName() { return "simple-test-context"; }

        @Override public void setName(String name) { /* no‑op */ }

        @Override public long getBirthTime() { return System.currentTimeMillis(); }

        @Override public Object getConfigurationLock() { return new Object(); }

        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }

        @Override public ExecutorService getExecutorService() { return null; }

        @Override public ExecutorService getAlternateExecutorService() { return null; }

        @Override public void register(LifeCycle component) { /* no‑op */ }

        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }

        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }

        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }

        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** Helper to obtain an {@link InputStream} from a String. */
    private InputStream asStream(String xml) {
        return new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
    }

    /** --------------------------------------------------------------------- *
     *  1.  Normal parsing – a simple element with text content.
     *  --------------------------------------------------------------------- */
    @Test
    public void recordEvents_parsesSimpleXml_intoStartBodyEndEvents() throws Exception {
        String xml = "<root>Hello world</root>";
        StaxEventRecorder recorder = new StaxEventRecorder(new SimpleContext());

        recorder.recordEvents(asStream(xml));

        // three events expected: StartEvent, BodyEvent, EndEvent
        assertThat(recorder.getEventList(), hasSize(3));

        assertThat(recorder.getEventList().get(0), instanceOf(StartEvent.class));
        assertThat(recorder.getEventList().get(1), instanceOf(BodyEvent.class));
        assertThat(recorder.getEventList().get(2), instanceOf(EndEvent.class));

        // verify element name propagation
        StartEvent start = (StartEvent) recorder.getEventList().get(0);
        assertEquals("root", start.getName());

        EndEvent end = (EndEvent) recorder.getEventList().get(2);
        assertEquals("root", end.getName());

        // verify body text – BodyEvent stores the raw characters, we fetch it via reflection
        BodyEvent body = (BodyEvent) recorder.getEventList().get(1);
        // the private field holding text is called "data" in the reference implementation
        java.lang.reflect.Field dataField = BodyEvent.class.getDeclaredField("data");
        dataField.setAccessible(true);
        String bodyData = (String) dataField.get(body);
        assertEquals("Hello world", bodyData);
    }

    /** --------------------------------------------------------------------- *
     *  2.  Whitespace handling.
     *      a) pure whitespace inside an element must be ignored.
     *      b) whitespace after real text must be merged into the same BodyEvent.
     *  --------------------------------------------------------------------- */
    @Test
    public void addCharacters_ignoresPureWhitespace() throws Exception {
        String xml = "<root>   </root>";          // only spaces between the tags
        StaxEventRecorder recorder = new StaxEventRecorder(new SimpleContext());

        recorder.recordEvents(asStream(xml));

        // only start and end events – no BodyEvent
        assertThat(recorder.getEventList(), hasSize(2));
        assertThat(recorder.getEventList().get(0), instanceOf(StartEvent.class));
        assertThat(recorder.getEventList().get(1), instanceOf(EndEvent.class));
    }

    @Test
    public void addCharacters_mergesWhitespaceWithPreviousText() throws Exception {
        // text followed by spaces – StAX will usually deliver this as a single Characters event,
        // but the implementation must also work when they are split.
        String xml = "<root>text   </root>";
        StaxEventRecorder recorder = new StaxEventRecorder(new SimpleContext());

        recorder.recordEvents(asStream(xml));

        assertThat(recorder.getEventList(), hasSize(3));
        assertThat(recorder.getEventList().get(1), instanceOf(BodyEvent.class));

        BodyEvent body = (BodyEvent) recorder.getEventList().get(1);
        java.lang.reflect.Field dataField = BodyEvent.class.getDeclaredField("data");
        dataField.setAccessible(true);
        String bodyData = (String) dataField.get(body);
        assertEquals("text   ", bodyData);
    }

    /** --------------------------------------------------------------------- *
     *  3.  getLastEvent() behaviour.
     *  --------------------------------------------------------------------- */
    @Test
    public void getLastEvent_returnsNullWhenNoEventsRecorded() {
        StaxEventRecorder recorder = new StaxEventRecorder(new SimpleContext());
        assertNull(recorder.getLastEvent());
    }

    @Test
    public void getLastEvent_returnsMostRecentEvent() throws Exception {
        String xml = "<a>one</a><b>two</b>";
        StaxEventRecorder recorder = new StaxEventRecorder(new SimpleContext());

        recorder.recordEvents(asStream(xml));

        // after parsing the last event must be the EndEvent for element "b"
        StaxEvent last = recorder.getLastEvent();
        assertThat(last, instanceOf(EndEvent.class));
        assertEquals("b", ((EndEvent) last).getName());
    }

    /** --------------------------------------------------------------------- *
     *  4.  Exception handling – malformed XML must be wrapped in JoranException.
     *  --------------------------------------------------------------------- */
    @Test
    public void recordEvents_malformedXml_throwsJoranException() {
        // missing closing tag for <root>
        String malformed = "<root><child></root>";
        StaxEventRecorder recorder = new StaxEventRecorder(new SimpleContext());

        try {
            recorder.recordEvents(asStream(malformed));
            fail("Expected JoranException to be thrown");
        } catch (JoranException je) {
            // the cause should be an XMLStreamException
            assertThat(je.getCause(), instanceOf(XMLStreamException.class));
            assertTrue(je.getMessage().contains("Problem parsing XML document"));
        } catch (Exception e) {
            fail("Expected JoranException, got: " + e);
        }
    }

    /** --------------------------------------------------------------------- *
     *  5.  Verify that the internal ElementPath is correctly updated for nested elements.
     *  --------------------------------------------------------------------- */
    @Test
    public void startAndEndElements_updateElementPathCorrectly() throws Exception {
        String xml = "<parent><child>c</child></parent>";
        StaxEventRecorder recorder = new StaxEventRecorder(new SimpleContext());

        recorder.recordEvents(asStream(xml));

        // the first start event corresponds to <parent>
        StartEvent parentStart = (StartEvent) recorder.getEventList().get(0);
        // the second start event corresponds to <child>
        StartEvent childStart = (StartEvent) recorder.getEventList().get(2); // 0:start,parent 1:body,c 2:start,child

        // Both StartEvent objects keep a snapshot of the ElementPath at the moment they were created.
        // Using reflection we can extract that snapshot and verify its content.
        java.lang.reflect.Field pathField = StartEvent.class.getDeclaredField("elementPath");
        pathField.setAccessible(true);

        ElementPath parentPath = (ElementPath) pathField.get(parentStart);
        ElementPath childPath = (ElementPath) pathField.get(childStart);

        // parentPath should contain only "parent"
        assertThat(parentPath.getCopyOfPartList(), contains("parent"));
        // childPath should contain "parent" then "child"
        assertThat(childPath.getCopyOfPartList(), contains("parent", "child"));
    }
}
