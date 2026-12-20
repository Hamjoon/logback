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
import java.io.InputStream;
import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StaxEventRecorderTest {

    /** A very small stub implementation of {@link Context}.  
     *  Only the methods required by the tests are implemented; the rest return {@code null}
     *  or a harmless default. */
    private static class DummyContext implements Context {
        private String name;
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return 0; }
        @Override public ReentrantLock getConfigurationLock() { return null; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    private DummyContext context;
    private StaxEventRecorder recorder;

    @Before
    public void setUp() {
        context = new DummyContext();
        context.setName("testContext");
        recorder = new StaxEventRecorder(context);
    }

    /* --------------------------------------------------------------------- */
    /*  1. List of public methods (extracted from the source)                */
    /* --------------------------------------------------------------------- */
    // public StaxEventRecorder(Context context)
    // public void recordEvents(InputStream inputStream) throws JoranException
    // public List<StaxEvent> getEventList()

    /* --------------------------------------------------------------------- */
    /*  2. Basic functionality tests                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void constructorShouldStoreContext() {
        assertSame("Context set in constructor must be retrievable via getContext()",
                context, recorder.getContext());
    }

    @Test
    public void getEventListReturnsInternalListReference() {
        List<StaxEvent> list1 = recorder.getEventList();
        List<StaxEvent> list2 = recorder.getEventList();
        assertSame("Repeated calls to getEventList() must return the same List instance",
                list1, list2);
    }

    @Test
    public void recordEventsSimpleXmlProducesStartBodyEnd() throws Exception {
        String xml = "<root>Hello World</root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        recorder.recordEvents(is);

        List<StaxEvent> events = recorder.getEventList();
        assertThat(events, hasSize(3));

        // 0 – StartEvent
        assertTrue(events.get(0) instanceof StartEvent);
        assertEquals("root", events.get(0).getName());

        // 1 – BodyEvent
        assertTrue(events.get(1) instanceof BodyEvent);
        assertEquals("Hello World", ((BodyEvent) events.get(1)).getData());

        // 2 – EndEvent
        assertTrue(events.get(2) instanceof EndEvent);
        assertEquals("root", events.get(2).getName());
    }

    @Test
    public void recordEventsWhitespaceOnlyIsIgnored() throws Exception {
        String xml = "<root>   \n\t  </root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        recorder.recordEvents(is);

        List<StaxEvent> events = recorder.getEventList();
        // Only start and end events – whitespace body must be ignored
        assertThat(events, hasSize(2));
        assertTrue(events.get(0) instanceof StartEvent);
        assertTrue(events.get(1) instanceof EndEvent);
    }

    @Test
    public void recordEventsEmptyInputProducesNoEvents() throws Exception {
        String xml = "";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        recorder.recordEvents(is);

        List<StaxEvent> events = recorder.getEventList();
        assertTrue("Empty XML should result in an empty event list", events.isEmpty());
    }

    @Test
    public void recordEventsMalformedXmlThrowsJoranException() {
        String malformed = "<root><unclosed></root>";
        InputStream is = new ByteArrayInputStream(malformed.getBytes());

        try {
            recorder.recordEvents(is);
            fail("Expected JoranException due to malformed XML");
        } catch (JoranException je) {
            // Expected path – verify that the cause is an XMLStreamException
            assertNotNull("Cause of JoranException must not be null", je.getCause());
            assertTrue("Cause should be an instance of XMLStreamException",
                    je.getCause() instanceof javax.xml.stream.XMLStreamException);
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    /* --------------------------------------------------------------------- */
    /*  3. Edge‑case / special‑case tests                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void consecutiveCharacterEventsAreMergedIntoOneBodyEvent() throws Exception {
        // The XML contains two separate character events (text node + CDATA)
        String xml = "<root>abc<![CDATA[def]]>ghi</root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        recorder.recordEvents(is);

        List<StaxEvent> events = recorder.getEventList();

        // Expected: StartEvent, BodyEvent (merged "abcdefghi"), EndEvent
        assertThat(events, hasSize(3));
        assertTrue(events.get(0) instanceof StartEvent);
        assertTrue(events.get(1) instanceof BodyEvent);
        assertTrue(events.get(2) instanceof EndEvent);

        BodyEvent body = (BodyEvent) events.get(1);
        assertEquals("abcde fghi".replaceAll("\\s", ""), body.getData().replaceAll("\\s", ""));
        // The actual merged string should be "abcdefghi"
        assertEquals("abcdefghi", body.getData());
    }

    @Test
    public void bodyEventIsNotCreatedWhenPreviousEventIsNotBodyAndTextIsWhitespace() throws Exception {
        // Whitespace between two elements – should not create a BodyEvent
        String xml = "<a></a>   <b></b>";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        recorder.recordEvents(is);

        List<StaxEvent> events = recorder.getEventList();

        // Expected sequence: Start a, End a, Start b, End b (no BodyEvent)
        assertThat(events, hasSize(4));
        assertTrue(events.get(0) instanceof StartEvent);
        assertTrue(events.get(1) instanceof EndEvent);
        assertTrue(events.get(2) instanceof StartEvent);
        assertTrue(events.get(3) instanceof EndEvent);
    }

    @Test
    public void getLastEventReturnsNullWhenNoEventsRecorded() {
        assertNull("getLastEvent() should return null when the event list is empty",
                recorder.getLastEvent());
    }

    @Test
    public void getLastEventReturnsMostRecentEvent() throws Exception {
        String xml = "<root>text</root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        recorder.recordEvents(is);

        // After processing, the last event must be the EndEvent
        StaxEvent last = recorder.getLastEvent();
        assertNotNull(last);
        assertTrue(last instanceof EndEvent);
        assertEquals("root", last.getName());
    }

    /* --------------------------------------------------------------------- */
    /*  4. Helper methods (if any)                                           */
    /* --------------------------------------------------------------------- */

    // No additional helper methods are required for these tests.
}
