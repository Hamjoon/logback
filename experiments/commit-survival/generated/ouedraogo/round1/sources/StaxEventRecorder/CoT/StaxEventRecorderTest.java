package ch.qos.logback.core.joran.event.stax;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.Status;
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
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

/**
 * Unit tests for {@link StaxEventRecorder}.
 *
 * The tests cover:
 * <ul>
 *   <li>public API extraction</li>
 *   <li>basic successful parsing</li>
 *   <li>whitespace handling</li>
 *   <li>concatenation of consecutive character events</li>
 *   <li>exception handling for malformed XML and null streams</li>
 *   <li>behaviour of {@code getEventList()} and the package‑private {@code getLastEvent()}</li>
 * </ul>
 */
public class StaxEventRecorderTest {

    /**
     * Minimal {@link Context} implementation required for the recorder.
     */
    private static class SimpleContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return null; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** -------------------------------------------------------------
     *  1. PUBLIC METHOD LISTING (for documentation purpose)
     * --------------------------------------------------------------
     *
     *  public StaxEventRecorder(Context context)
     *  public void recordEvents(InputStream inputStream) throws JoranException
     *  public List<StaxEvent> getEventList()
     *
     * ------------------------------------------------------------- */

    /**
     * Helper that creates a recorder with a fresh {@link SimpleContext}.
     */
    private StaxEventRecorder createRecorder() {
        return new StaxEventRecorder(new SimpleContext());
    }

    /**
     * Basic test that a well‑formed XML document produces the expected
     * sequence of events: StartEvent → BodyEvent → EndEvent.
     */
    @Test
    public void testRecordEvents_SimpleElement() throws Exception {
        String xml = "<root>Hello</root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));

        StaxEventRecorder recorder = createRecorder();
        recorder.recordEvents(is);

        List<StaxEvent> events = recorder.getEventList();
        assertThat(events, hasSize(3));

        // 1️⃣ StartEvent
        StaxEvent ev0 = events.get(0);
        assertThat(ev0, instanceOf(StartEvent.class));
        assertEquals("root", ev0.getName());

        // 2️⃣ BodyEvent containing the text "Hello"
        StaxEvent ev1 = events.get(1);
        assertThat(ev1, instanceOf(BodyEvent.class));
        assertEquals("Hello", ev1.getName()); // BodyEvent#getName returns the collected text

        // 3️⃣ EndEvent
        StaxEvent ev2 = events.get(2);
        assertThat(ev2, instanceOf(EndEvent.class));
        assertEquals("root", ev2.getName());
    }

    /**
     * Verify that whitespace‑only character data is ignored when it does not
     * follow a {@link BodyEvent}.
     */
    @Test
    public void testRecordEvents_WhitespaceOnlyIgnored() throws Exception {
        String xml = "<root>   </root>"; // three spaces – should be ignored
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));

        StaxEventRecorder recorder = createRecorder();
        recorder.recordEvents(is);

        List<StaxEvent> events = recorder.getEventList();
        // Expected: only StartEvent and EndEvent (no BodyEvent)
        assertThat(events, hasSize(2));
        assertThat(events.get(0), instanceOf(StartEvent.class));
        assertThat(events.get(1), instanceOf(EndEvent.class));
    }

    /**
     * XML parsers may split character data into several {@code Characters}
     * events. The recorder must concatenate them into a single {@link BodyEvent}.
     */
    @Test
    public void testRecordEvents_ConsecutiveCharactersAreMerged() throws Exception {
        // The CDATA sections force the parser to emit two character events.
        String xml = "<root>ab<![CDATA[cd]]>ef</root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));

        StaxEventRecorder recorder = createRecorder();
        recorder.recordEvents(is);

        List<StaxEvent> events = recorder.getEventList();
        assertThat(events, hasSize(3));
        assertThat(events.get(1), instanceOf(BodyEvent.class));
        assertEquals("abcdef", events.get(1).getName());
    }

    /**
     * Passing a {@code null} {@link InputStream} must result in a
     * {@link JoranException} (the underlying {@link XMLInputFactory}
     * throws a {@link NullPointerException} which we wrap).
     */
    @Test(expected = JoranException.class)
    public void testRecordEvents_NullInputStream() throws Exception {
        StaxEventRecorder recorder = createRecorder();
        recorder.recordEvents(null); // should throw JoranException
    }

    /**
     * Malformed XML must be wrapped into a {@link JoranException}.
     */
    @Test
    public void testRecordEvents_MalformedXmlThrowsJoranException() {
        String malformed = "<root><unclosed></root>";
        InputStream is = new ByteArrayInputStream(malformed.getBytes());

        StaxEventRecorder recorder = createRecorder();
        try {
            recorder.recordEvents(is);
            fail("Expected JoranException due to malformed XML");
        } catch (JoranException e) {
            // expected – verify that the cause is an XMLStreamException
            assertThat(e.getCause(), instanceOf(javax.xml.stream.XMLStreamException.class));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    /**
     * {@code getEventList()} must return the internal list instance.
     * Mutating the returned list should affect the recorder (it is not a copy).
     */
    @Test
    public void testGetEventList_ReturnsLiveList() throws Exception {
        StaxEventRecorder recorder = createRecorder();

        // initially empty
        List<StaxEvent> list = recorder.getEventList();
        assertTrue(list.isEmpty());

        // add a dummy event via parsing
        String xml = "<a></a>";
        recorder.recordEvents(new ByteArrayInputStream(xml.getBytes()));
        assertThat(list, hasSize(2)); // Start + End

        // remove the first event directly through the returned list
        list.remove(0);
        assertThat(recorder.getEventList(), hasSize(1));
    }

    /**
     * The package‑private {@code getLastEvent()} should return {@code null}
     * when no events have been recorded and the last recorded event otherwise.
     */
    @Test
    public void testGetLastEvent_Behaviour() throws Exception {
        StaxEventRecorder recorder = createRecorder();

        // No events yet
        assertNull(recorder.getLastEvent());

        // Record a simple element
        recorder.recordEvents(new ByteArrayInputStream("<x>y</x>".getBytes()));
        StaxEvent last = recorder.getLastEvent();
        assertNotNull(last);
        // The last event for "<x>y</x>" is the EndEvent for "x"
        assertThat(last, instanceOf(EndEvent.class));
        assertEquals("x", last.getName());
    }

    /**
     * Verify that the {@link ElementPath} maintained by the recorder
     * reflects the nesting depth correctly. We inspect the {@link StartEvent}
     * that stores a duplicate of the current path.
     */
    @Test
    public void testElementPathDuringParsing() throws Exception {
        String xml = "<a><b>text</b></a>";
        InputStream is = new ByteArrayInputStream(xml.getBytes());

        StaxEventRecorder recorder = createRecorder();
        recorder.recordEvents(is);

        List<StaxEvent> events = recorder.getEventList();
        assertThat(events, hasSize(5));

        // Event 0: Start a
        StartEvent startA = (StartEvent) events.get(0);
        ElementPath pathA = startA.getElementPath(); // we need a getter – not present in API.
        // Since the API of StartEvent is not part of the supplied list, we use reflection.
        ElementPath pathARef = (ElementPath) getPrivateField(startA, "elementPath");
        assertThat(pathARef.getCopyOfPartList(), contains("a"));

        // Event 2: Start b
        StartEvent startB = (StartEvent) events.get(2);
        ElementPath pathBRef = (ElementPath) getPrivateField(startB, "elementPath");
        assertThat(pathBRef.getCopyOfPartList(), contains("a", "b"));
    }

    /**
     * Utility method to extract a private field via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
