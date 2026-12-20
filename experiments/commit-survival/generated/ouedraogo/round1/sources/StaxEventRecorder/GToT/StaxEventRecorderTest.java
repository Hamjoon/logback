package ch.qos.logback.core.joran.event.stax;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link StaxEventRecorder}.
 *
 * The suite covers:
 * <ul>
 *   <li>Public API contract (constructor, {@code recordEvents} and {@code getEventList})</li>
 *   <li>Typical XML parsing scenarios</li>
 *   <li>Edge cases such as whitespace‑only text, empty streams and malformed XML</li>
 *   <li>Exception handling – {@link JoranException} is thrown when the underlying StAX parser fails</li>
 * </ul>
 *
 * No external mocking frameworks are used; a tiny in‑process {@link Context}
 * implementation is provided so that the recorder can be instantiated without
 * pulling in the full Logback runtime.
 */
public class StaxEventRecorderTest {

    /** A very small {@link Context} implementation sufficient for the tests. */
    private static class SimpleContext implements Context {
        private final Map<String, String> properties = new java.util.HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { /* no‑op */ }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.unmodifiableMap(properties); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    private StaxEventRecorder recorder;
    private SimpleContext context;

    @Before
    public void setUp() {
        context = new SimpleContext();
        recorder = new StaxEventRecorder(context);
    }

    /** --------------------------------------------------------------------
     *  1. Public API extraction (for documentation purposes)
     *  --------------------------------------------------------------------
     *
     *  public StaxEventRecorder(Context context)
     *  public void recordEvents(InputStream inputStream) throws JoranException
     *  public List<StaxEvent> getEventList()
     */
    // The above comment lists the public methods and signatures.

    /** --------------------------------------------------------------------
     *  2. Basic functionality tests
     *  --------------------------------------------------------------------
     */

    @Test
    public void constructor_setsContext() {
        assertSame("Recorder must retain the supplied context", context, recorder.getContext());
    }

    @Test
    public void recordEvents_parsesSimpleXml_correctEventSequence() throws Exception {
        String xml = "<root>Hello</root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));

        recorder.recordEvents(is);

        // Expect three events: Start(root), Body("Hello"), End(root)
        assertEquals(3, recorder.getEventList().size());

        StaxEvent e0 = recorder.getEventList().get(0);
        StaxEvent e1 = recorder.getEventList().get(1);
        StaxEvent e2 = recorder.getEventList().get(2);

        assertTrue(e0 instanceof StartEvent);
        assertEquals("root", ((StartEvent) e0).getName());

        assertTrue(e1 instanceof BodyEvent);
        assertEquals("Hello", ((BodyEvent) e1).getData());

        assertTrue(e2 instanceof EndEvent);
        assertEquals("root", ((EndEvent) e2).getName());
    }

    @Test
    public void recordEvents_ignoresWhitespaceWhenNoBodyEvent() throws Exception {
        String xml = "<root>   \n\t   </root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));

        recorder.recordEvents(is);

        // Only start and end events should be present – no BodyEvent
        assertEquals(2, recorder.getEventList().size());
        assertTrue(recorder.getEventList().get(0) instanceof StartEvent);
        assertTrue(recorder.getEventList().get(1) instanceof EndEvent);
    }

    @Test
    public void recordEvents_multipleCharactersEvents_areAggregatedCorrectly() throws Exception {
        // The text before and after the child element must be recorded as two distinct BodyEvents.
        String xml = "<root>ab<child/>cd</root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));

        recorder.recordEvents(is);

        // Expected sequence:
        // 0 Start(root)
        // 1 Body("ab")
        // 2 Start(child)
        // 3 End(child)
        // 4 Body("cd")
        // 5 End(root)
        assertEquals(6, recorder.getEventList().size());

        assertTrue(recorder.getEventList().get(0) instanceof StartEvent);
        assertEquals("root", ((StartEvent) recorder.getEventList().get(0)).getName());

        assertTrue(recorder.getEventList().get(1) instanceof BodyEvent);
        assertEquals("ab", ((BodyEvent) recorder.getEventList().get(1)).getData());

        assertTrue(recorder.getEventList().get(2) instanceof StartEvent);
        assertEquals("child", ((StartEvent) recorder.getEventList().get(2)).getName());

        assertTrue(recorder.getEventList().get(3) instanceof EndEvent);
        assertEquals("child", ((EndEvent) recorder.getEventList().get(3)).getName());

        assertTrue(recorder.getEventList().get(4) instanceof BodyEvent);
        assertEquals("cd", ((BodyEvent) recorder.getEventList().get(4)).getData());

        assertTrue(recorder.getEventList().get(5) instanceof EndEvent);
        assertEquals("root", ((EndEvent) recorder.getEventList().get(5)).getName());
    }

    @Test
    public void recordEvents_emptyInput_producesNoEvents() throws Exception {
        InputStream is = new ByteArrayInputStream(new byte[0]);
        recorder.recordEvents(is);
        assertTrue("Empty stream should result in an empty event list", recorder.getEventList().isEmpty());
    }

    /** --------------------------------------------------------------------
     *  3. Edge‑case & exception handling tests
     *  --------------------------------------------------------------------
     */

    @Test(expected = JoranException.class)
    public void recordEvents_malformedXml_throwsJoranException() throws Exception {
        // Missing closing tag for <unclosed>
        String malformed = "<root><unclosed></root>";
        InputStream is = new ByteArrayInputStream(malformed.getBytes(StandardCharsets.UTF_8));
        recorder.recordEvents(is);
    }

    @Test(expected = NullPointerException.class)
    public void recordEvents_nullInputStream_throwsNPE() throws Exception {
        // The implementation does not guard against null, so a NPE is expected.
        recorder.recordEvents(null);
    }

    /** --------------------------------------------------------------------
     *  4. Verify internal state consistency (globalElementPath)
     *  --------------------------------------------------------------------
     *
     *  After a successful parse the global element path must be empty.
     *  We access the package‑private field via reflection because it is not
     *  part of the public API.
     */
    @Test
    public void afterParsing_globalElementPathIsEmpty() throws Exception {
        String xml = "<a><b/></a>";
        InputStream is = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
        recorder.recordEvents(is);

        java.lang.reflect.Field pathField = StaxEventRecorder.class.getDeclaredField("globalElementPath");
        pathField.setAccessible(true);
        ElementPath path = (ElementPath) pathField.get(recorder);
        assertEquals("ElementPath should be empty after complete parsing", 0, path.size());
    }

    /** --------------------------------------------------------------------
     *  5. Direct test of package‑private getLastEvent()
     *  --------------------------------------------------------------------
     *
     *  We use reflection to invoke the method and verify its contract.
     */
    @Test
    public void getLastEvent_returnsMostRecentEventOrNull() throws Exception {
        // No events yet → null
        java.lang.reflect.Method m = StaxEventRecorder.class.getDeclaredMethod("getLastEvent");
        m.setAccessible(true);
        assertNull("No events recorded yet ⇒ getLastEvent() must return null", m.invoke(recorder));

        // Record a simple XML and verify the last event is the EndEvent for </root>
        String xml = "<root>text</root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
        recorder.recordEvents(is);

        Object last = m.invoke(recorder);
        assertTrue(last instanceof EndEvent);
        assertEquals("root", ((EndEvent) last).getName());
    }
}
