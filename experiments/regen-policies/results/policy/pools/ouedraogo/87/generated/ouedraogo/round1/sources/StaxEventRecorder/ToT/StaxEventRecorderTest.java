package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StaxEventRecorderTest {

    /**
     * Minimal stub implementation of {@link Context}.  Only the methods that are
     * invoked by {@link StaxEventRecorder} (i.e. {@code setContext}) need a concrete
     * implementation; the rest can return harmless defaults.
     */
    private static class SimpleContext implements Context {

        private String name;

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return 0L; }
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

    /** Helper to create a recorder with a fresh stub context. */
    private StaxEventRecorder newRecorder() {
        return new StaxEventRecorder(new SimpleContext());
    }

    /** Helper to feed a string as an InputStream to {@link StaxEventRecorder#recordEvents}. */
    private void recordXml(StaxEventRecorder recorder, String xml) throws JoranException {
        InputStream is = new ByteArrayInputStream(xml.getBytes());
        recorder.recordEvents(is);
    }

    @Test
    public void testRecordEventsCreatesStartAndEndEvents() throws Exception {
        StaxEventRecorder recorder = newRecorder();
        recordXml(recorder, "<root></root>");

        List<StaxEvent> events = recorder.getEventList();
        assertThat(events, hasSize(2));

        // first event must be a StartEvent for "root"
        StaxEvent first = events.get(0);
        assertTrue(first instanceof StartEvent);
        assertEquals("root", first.getName());

        // second event must be an EndEvent for "root"
        StaxEvent second = events.get(1);
        assertTrue(second instanceof EndEvent);
        assertEquals("root", second.getName());
    }

    @Test
    public void testRecordEventsWithBodyAndWhitespace() throws Exception {
        StaxEventRecorder recorder = newRecorder();
        // contains leading/trailing whitespace, a child element and whitespace after the child
        String xml = "<root>   text   <child>inner</child>   </root>";
        recordXml(recorder, xml);

        List<StaxEvent> ev = recorder.getEventList();
        // Expected sequence:
        // 0 Start(root)
        // 1 BodyEvent("   text   ")
        // 2 Start(child)
        // 3 BodyEvent("inner")
        // 4 End(child)
        // 5 End(root)
        assertThat(ev, hasSize(6));

        assertTrue(ev.get(0) instanceof StartEvent);
        assertEquals("root", ev.get(0).getName());

        assertTrue(ev.get(1) instanceof BodyEvent);
        assertEquals("   text   ", ((BodyEvent) ev.get(1)).getBody());

        assertTrue(ev.get(2) instanceof StartEvent);
        assertEquals("child", ev.get(2).getName());

        assertTrue(ev.get(3) instanceof BodyEvent);
        assertEquals("inner", ((BodyEvent) ev.get(3)).getBody());

        assertTrue(ev.get(4) instanceof EndEvent);
        assertEquals("child", ev.get(4).getName());

        assertTrue(ev.get(5) instanceof EndEvent);
        assertEquals("root", ev.get(5).getName());
    }

    @Test
    public void testAddCharactersMergesConsecutiveCharacterEvents() throws Exception {
        StaxEventRecorder recorder = newRecorder();
        // CDATA and normal text produce two separate character events
        String xml = "<root><![CDATA[a]]>b</root>";
        recordXml(recorder, xml);

        List<StaxEvent> ev = recorder.getEventList();
        // Expected: Start(root), BodyEvent("ab"), End(root)
        assertThat(ev, hasSize(3));
        assertTrue(ev.get(0) instanceof StartEvent);
        assertTrue(ev.get(2) instanceof EndEvent);

        assertTrue(ev.get(1) instanceof BodyEvent);
        BodyEvent body = (BodyEvent) ev.get(1);
        assertEquals("ab", body.getBody());
    }

    @Test
    public void testRecordEventsThrowsJoranExceptionOnMalformedXml() {
        StaxEventRecorder recorder = newRecorder();
        String malformed = "<root><unclosed></root"; // missing '>' for <unclosed>

        InputStream is = new ByteArrayInputStream(malformed.getBytes());
        try {
            recorder.recordEvents(is);
            fail("Expected JoranException to be thrown");
        } catch (JoranException je) {
            // verify the cause is an XMLStreamException
            assertNotNull(je.getCause());
            assertTrue(je.getCause() instanceof javax.xml.stream.XMLStreamException);
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    @Test
    public void testGetLastEventWhenEmptyReturnsNull() {
        StaxEventRecorder recorder = newRecorder();
        assertNull("getLastEvent should return null when no events recorded", recorder.getLastEvent());
    }

    @Test
    public void testGetLastEventAfterProcessing() throws Exception {
        StaxEventRecorder recorder = newRecorder();
        recordXml(recorder, "<a><b/></a>");

        // After processing, the last event must be the EndEvent for "a"
        StaxEvent last = recorder.getLastEvent();
        assertTrue(last instanceof EndEvent);
        assertEquals("a", last.getName());
    }

    @Test
    public void testGlobalElementPathIsUpdatedCorrectly() throws Exception {
        StaxEventRecorder recorder = newRecorder();
        recordXml(recorder, "<p><q/></p>");

        // The recorder keeps a globalElementPath that should be empty after full parse
        // Access via reflection because the field is package‑private.
        java.lang.reflect.Field pathField = StaxEventRecorder.class.getDeclaredField("globalElementPath");
        pathField.setAccessible(true);
        ElementPath path = (ElementPath) pathField.get(recorder);
        assertEquals(0, path.size());
    }
}
