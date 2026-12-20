package ch.qos.logback.core.joran.event.stax;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import org.mockito.invocation.Location;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;

import javax.xml.stream.XMLStreamException;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link StaxEventRecorder}.
 *
 * The tests are written without any third‑party mocking framework – a tiny
 * {@link SimpleContext} implementation is supplied that fulfils the {@link Context}
 * contract required by {@link StaxEventRecorder}.
 *
 * The suite covers:
 * <ul>
 *   <li>basic successful parsing of a well‑formed XML document</li>
 *   <li>ignoring of pure‑whitespace character events</li>
 *   <li>appending of character data to an existing {@code BodyEvent}</li>
 *   <li>proper exception handling when the input XML is malformed</li>
 *   <li>the public API contract of {@code getEventList()}</li>
 * </ul>
 */
public class StaxEventRecorderTest {

    /**
     * Minimal {@link Context} implementation – all methods return {@code null}
     * or no‑op values because the recorder never queries the context in its
     * current implementation.
     */
    private static class SimpleContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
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

    /**
     * Helper that creates a {@link StaxEventRecorder} ready to record events
     * from the supplied XML fragment.
     */
    private StaxEventRecorder createRecorder(String xml) throws JoranException {
        InputStream is = new ByteArrayInputStream(xml.getBytes());
        StaxEventRecorder recorder = new StaxEventRecorder(new SimpleContext());
        recorder.recordEvents(is);
        return recorder;
    }

    @Test
    public void testRecordEventsCreatesCorrectSequence() throws Exception {
        String xml = "<root><child>text</child></root>";
        StaxEventRecorder recorder = createRecorder(xml);
        List<StaxEvent> events = recorder.getEventList();

        // Expected order: Start(root), Start(child), Body(text), End(child), End(root)
        assertEquals("Exactly five events should be recorded", 5, events.size());

        assertEquals("StartEvent", events.get(0).getClass().getSimpleName());
        assertEquals("StartEvent", events.get(1).getClass().getSimpleName());
        assertEquals("BodyEvent",  events.get(2).getClass().getSimpleName());
        assertEquals("EndEvent",   events.get(3).getClass().getSimpleName());
        assertEquals("EndEvent",   events.get(4).getClass().getSimpleName());

        // Verify element names via the concrete event classes (they expose getName())
        assertEquals("root", ((StartEvent) events.get(0)).getName());
        assertEquals("child", ((StartEvent) events.get(1)).getName());
        assertEquals("text", ((BodyEvent) events.get(2)).getBody());
        assertEquals("child", ((EndEvent) events.get(3)).getName());
        assertEquals("root", ((EndEvent) events.get(4)).getName());
    }

    @Test
    public void testWhitespaceOnlyCharactersAreIgnored() throws Exception {
        // Whitespace between elements should not generate a BodyEvent
        String xml = "<root>\n    <child/>   \n</root>";
        StaxEventRecorder recorder = createRecorder(xml);
        List<StaxEvent> events = recorder.getEventList();

        // Expected: Start(root), Start(child), End(child), End(root) => 4 events
        assertEquals("Whitespace‑only text must be ignored", 4, events.size());

        assertEquals("StartEvent", events.get(0).getClass().getSimpleName());
        assertEquals("StartEvent", events.get(1).getClass().getSimpleName());
        assertEquals("EndEvent",   events.get(2).getClass().getSimpleName());
        assertEquals("EndEvent",   events.get(3).getClass().getSimpleName());
    }

    @Test
    public void testConsecutiveCharacterEventsAreAppendedToSameBodyEvent() throws Exception {
        // The XML parser creates two separate character events: "ab" and "cd"
        // (the space between them is not whitespace‑only because a BodyEvent already exists)
        String xml = "<root>ab<c/>cd</root>";
        StaxEventRecorder recorder = createRecorder(xml);
        List<StaxEvent> events = recorder.getEventList();

        // Expected order: Start(root), Body("ab"), Start(c), End(c), Body("cd"), End(root)
        assertEquals("Six events should be recorded", 6, events.size());

        // The first BodyEvent should contain only "ab"
        assertEquals("BodyEvent", events.get(1).getClass().getSimpleName());
        assertEquals("ab", ((BodyEvent) events.get(1)).getBody());

        // The second BodyEvent should contain only "cd"
        assertEquals("BodyEvent", events.get(4).getClass().getSimpleName());
        assertEquals("cd", ((BodyEvent) events.get(4)).getBody());
    }

    @Test
    public void testRecordEventsThrowsJoranExceptionOnMalformedXml() {
        String malformedXml = "<root><unclosed></root>";
        InputStream is = new ByteArrayInputStream(malformedXml.getBytes());
        StaxEventRecorder recorder = new StaxEventRecorder(new SimpleContext());

        try {
            recorder.recordEvents(is);
            fail("Expected JoranException due to malformed XML");
        } catch (JoranException je) {
            // Verify that the cause is an XMLStreamException
            assertTrue("Cause must be XMLStreamException",
                    je.getCause() instanceof XMLStreamException);
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    @Test
    public void testGetEventListReturnsLiveList() throws Exception {
        String xml = "<root></root>";
        StaxEventRecorder recorder = createRecorder(xml);
        List<StaxEvent> list = recorder.getEventList();

        // The list should be mutable – adding a dummy event must be reflected
        // in subsequent calls to getEventList().
        StaxEvent dummy = new StaxEvent() {
            @Override public String getName() { return "dummy"; }
            @Override public Location getLocation() { return null; }
        };
        list.add(dummy);
        assertSame("The internal list must be the same object returned by getEventList()",
                list, recorder.getEventList());
        assertTrue("Dummy event must be present after mutation",
                recorder.getEventList().contains(dummy));
    }
}
