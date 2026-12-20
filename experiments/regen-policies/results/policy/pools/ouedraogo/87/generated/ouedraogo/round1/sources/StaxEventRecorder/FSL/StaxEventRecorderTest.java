package ch.qos.logback.core.joran.event.stax;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StaxEventRecorderTest {

    /** -----------------------------------------------------------------
     *  A very small {@link Context} implementation used only for the tests.
     *  ----------------------------------------------------------------- */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private String name = "simple";

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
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

    /** -----------------------------------------------------------------
     *  Helper that creates a recorder with a fresh {@link SimpleContext}.
     *  ----------------------------------------------------------------- */
    private StaxEventRecorder newRecorder() {
        return new StaxEventRecorder(new SimpleContext());
    }

    /** -----------------------------------------------------------------
     *  Verify that a well‑formed XML document is recorded as a proper sequence
     *  of start, body and end events and that the element path is correctly
     *  maintained (it must be empty after parsing).
     *  ----------------------------------------------------------------- */
    @Test
    public void testRecordEventsSimpleXml() throws Exception {
        String xml = "<root><child>hello</child></root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        StaxEventRecorder recorder = newRecorder();

        recorder.recordEvents(is);

        List<StaxEvent> events = recorder.getEventList();
        assertThat(events, hasSize(5));

        // 0 – start root
        assertThat(events.get(0), instanceOf(StartEvent.class));
        StartEvent rootStart = (StartEvent) events.get(0);
        assertEquals("root", rootStart.getName());
        // the path for the root start event should contain only "root"
        ElementPath rootPath = rootStart.getElementPath();
        assertThat(rootPath.getCopyOfPartList(), contains("root"));

        // 1 – start child
        assertThat(events.get(1), instanceOf(StartEvent.class));
        StartEvent childStart = (StartEvent) events.get(1);
        assertEquals("child", childStart.getName());
        ElementPath childPath = childStart.getElementPath();
        assertThat(childPath.getCopyOfPartList(), contains("root", "child"));

        // 2 – body event with text "hello"
        assertThat(events.get(2), instanceOf(BodyEvent.class));
        BodyEvent body = (BodyEvent) events.get(2);
        assertEquals("hello", body.getBody());

        // 3 – end child
        assertThat(events.get(3), instanceOf(EndEvent.class));
        EndEvent childEnd = (EndEvent) events.get(3);
        assertEquals("child", childEnd.getName());

        // 4 – end root
        assertThat(events.get(4), instanceOf(EndEvent.class));
        EndEvent rootEnd = (EndEvent) events.get(4);
        assertEquals("root", rootEnd.getName());

        // after parsing the global element path must be empty
        assertEquals(0, recorder.globalElementPath.size());
    }

    /** -----------------------------------------------------------------
     *  The parser may emit several consecutive {@code Characters} events.
     *  The recorder must concatenate them into a single {@link BodyEvent}.
     *  ----------------------------------------------------------------- */
    @Test
    public void testConsecutiveCharacterEventsAreMerged() throws Exception {
        // The CDATA section forces the StAX parser to emit two character events:
        //   1. the whitespace before CDATA,
        //   2. the CDATA content.
        String xml = "<root>first<![CDATA[second]]>third</root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        StaxEventRecorder recorder = newRecorder();

        recorder.recordEvents(is);
        List<StaxEvent> events = recorder.getEventList();

        // Expected event sequence:
        // start root, body "firstsecondthird", end root
        assertThat(events, hasSize(3));
        assertThat(events.get(0), instanceOf(StartEvent.class));
        assertThat(events.get(2), instanceOf(EndEvent.class));

        BodyEvent body = (BodyEvent) events.get(1);
        assertEquals("firstsecondthird", body.getBody());
    }

    /** -----------------------------------------------------------------
     *  Whitespace‑only character data must be ignored unless it follows a
     *  {@link BodyEvent}.  The XML below contains whitespace between the
     *  start and the nested element – no {@code BodyEvent} should be produced
     *  for that whitespace.
     *  ----------------------------------------------------------------- */
    @Test
    public void testWhiteSpaceIsIgnoredWhenNoPreviousBodyEvent() throws Exception {
        String xml = "<root>   <child/>   </root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        StaxEventRecorder recorder = newRecorder();

        recorder.recordEvents(is);
        List<StaxEvent> events = recorder.getEventList();

        // Expected: start root, start child, end child, end root (4 events)
        assertThat(events, hasSize(4));
        assertThat(events.get(0), instanceOf(StartEvent.class));
        assertThat(events.get(1), instanceOf(StartEvent.class));
        assertThat(events.get(2), instanceOf(EndEvent.class));
        assertThat(events.get(3), instanceOf(EndEvent.class));
    }

    /** -----------------------------------------------------------------
     *  Verify that {@code getLastEvent()} returns the correct element and
     *  returns {@code null} when the list is empty.  The method is package‑
     *  private, therefore the test resides in the same package.
     *  ----------------------------------------------------------------- */
    @Test
    public void testGetLastEventBehaviour() throws Exception {
        StaxEventRecorder recorder = newRecorder();

        // initially empty
        assertNull(recorder.getLastEvent());

        // after one start element
        String xml = "<a></a>";
        recorder.recordEvents(new ByteArrayInputStream(xml.getBytes("UTF-8")));

        // last event should be the EndEvent for "a"
        StaxEvent last = recorder.getLastEvent();
        assertThat(last, instanceOf(EndEvent.class));
        assertEquals("a", ((EndEvent) last).getName());
    }

    /** -----------------------------------------------------------------
     *  A malformed XML document must be wrapped into a {@link JoranException}
     *  by {@code recordEvents}.  The test supplies an XML with a missing
     *  closing tag.
     *  ----------------------------------------------------------------- */
    @Test
    public void testRecordEventsWithMalformedXmlThrowsJoranException() throws Exception {
        String malformed = "<root><unclosed></root>"; // <unclosed> is never closed
        InputStream is = new ByteArrayInputStream(malformed.getBytes("UTF-8"));
        StaxEventRecorder recorder = newRecorder();

        try {
            recorder.recordEvents(is);
            fail("Expected JoranException to be thrown");
        } catch (JoranException je) {
            assertThat(je.getMessage(), containsString("Problem parsing XML document"));
            assertThat(je.getCause(), instanceOf(javax.xml.stream.XMLStreamException.class));
        }
    }

    /** -----------------------------------------------------------------
     *  Directly exercising the private {@code addCharacters} method via
     *  reflection allows us to test the branch where a {@link BodyEvent}
     *  already exists and is extended.
     *  ----------------------------------------------------------------- */
    @Test
    public void testAddCharactersAppendsToExistingBodyEvent() throws Exception {
        StaxEventRecorder recorder = newRecorder();

        // Simulate a start element so that a BodyEvent can be added later
        String xmlStart = "<root></root>";
        recorder.recordEvents(new ByteArrayInputStream(xmlStart.getBytes("UTF-8")));

        // At this point the event list ends with an EndEvent; we need a BodyEvent.
        // We'll invoke the private method twice with non‑whitespace data.
        java.lang.reflect.Method addChars = StaxEventRecorder.class
                .getDeclaredMethod("addCharacters", XMLEvent.class);
        addChars.setAccessible(true);

        // Build two character events using the StAX factory
        javax.xml.stream.XMLInputFactory factory = javax.xml.stream.XMLInputFactory.newInstance();
        XMLEvent charEvent1 = factory.createXMLEventReader(
                new ByteArrayInputStream("<root>abc".getBytes("UTF-8"))).nextEvent(); // START_ELEMENT
        // advance to the characters event
        XMLEvent charEvent = factory.createXMLEventReader(
                new ByteArrayInputStream("<root>abc</root>".getBytes("UTF-8"))).nextEvent(); // START_ELEMENT
        charEvent = factory.createXMLEventReader(
                new ByteArrayInputStream("<root>abc</root>".getBytes("UTF-8"))).nextEvent(); // START_ELEMENT
        // Move to characters
        XMLEvent characters = factory.createXMLEventReader(
                new ByteArrayInputStream("<root>abc</root>".getBytes("UTF-8"))).nextEvent(); // START_ELEMENT
        characters = factory.createXMLEventReader(
                new ByteArrayInputStream("<root>abc</root>".getBytes("UTF-8"))).nextEvent(); // START_ELEMENT
        // Simpler: use factory to create a Characters event directly
        javax.xml.stream.events.Characters chars1 =
                factory.createCharacters("first");
        javax.xml.stream.events.Characters chars2 =
                factory.createCharacters("second");

        // Wrap them in a generic XMLEvent (Characters already implements XMLEvent)
        addChars.invoke(recorder, chars1);
        addChars.invoke(recorder, chars2);

        // The last event must be a BodyEvent with concatenated data
        StaxEvent last = recorder.getLastEvent();
        assertThat(last, instanceOf(BodyEvent.class));
        BodyEvent body = (BodyEvent) last;
        assertEquals("firstsecond", body.getBody());
    }
}
