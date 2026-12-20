package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import org.xml.sax.SAXParseException;
import org.xml.sax.Locator;
import org.xml.sax.helpers.LocatorImpl;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SaxEventRecorderTest {

    /**
     * Minimal {@link Context} implementation used for the tests.
     */
    private static class TestContext implements Context {

        private final Map<String, Object> objects = new HashMap<>();
        private final Map<String, String> properties = new HashMap<>();
        private final TestStatusManager statusManager = new TestStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /**
     * Minimal {@link StatusManager} implementation that simply records the
     * {@link Status} objects added to it.
     */
    private static class TestStatusManager implements StatusManager {

        private final List<Status> statuses = new ArrayList<>();

        public List<Status> getStatuses() {
            return statuses;
        }

        // The real interface contains many methods. For the purpose of the
        // tests we only need a stub for the methods that are actually called
        // by {@link ContextAwareImpl}. The implementation below simply stores
        // the status objects.
        @Override public void add(Status status) { statuses.add(status); }
        @Override public void addInfo(String msg) { /* no‑op */ }
        @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addWarn(String msg) { /* no‑op */ }
        @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addError(String msg) { /* no‑op */ }
        @Override public void addError(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addStatus(Status status) { statuses.add(status); }
        // The remaining methods are not required for the tests.
        @Override public void addInfo(Status status) {}
        @Override public void addWarn(Status status) {}
        @Override public void addError(Status status) {}
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public void add(Status status, int level) {}
        @Override public void add(Status status, int level, boolean includeCallerData) {}
        @Override public void add(Status status, boolean includeCallerData) {}
        @Override public void add(Status status, long timestamp) {}
        @Override public void add(Status status, long timestamp, boolean includeCallerData) {}
        @Override public void add(Status status, int level, long timestamp) {}
        @Override public void add(Status status, int level, long timestamp, boolean includeCallerData) {}
        @Override public void add(Status status, String origin) {}
        @Override public void add(Status status, String origin, int level) {}
        @Override public void add(Status status, String origin, int level, long timestamp) {}
        @Override public void add(Status status, String origin, int level, long timestamp, boolean includeCallerData) {}
        @Override public void add(Status status, String origin, int level, long timestamp, boolean includeCallerData, boolean addCallerData) {}
        @Override public void add(Status status, String origin, int level, long timestamp, boolean includeCallerData, boolean addCallerData, boolean addException) {}
        @Override public void add(Status status, String origin, boolean includeCallerData) {}
        @Override public void add(Status status, String origin, boolean includeCallerData, boolean addCallerData) {}
        @Override public void add(Status status, String origin, boolean includeCallerData, boolean addCallerData, boolean addException) {}
        @Override public void add(Status status, String origin, boolean includeCallerData, boolean addCallerData, boolean addException, boolean addThrowable) {}
        @Override public void add(Status status, String origin, boolean includeCallerData, boolean addCallerData, boolean addException, boolean addThrowable, boolean addStackTrace) {}
        @Override public void add(Status status, String origin, boolean includeCallerData, boolean addCallerData, boolean addException, boolean addThrowable, boolean addStackTrace, boolean addMessage) {}
        @Override public void add(Status status, String origin, boolean includeCallerData, boolean addCallerData, boolean addException, boolean addThrowable, boolean addStackTrace, boolean addMessage, boolean addLevel) {}
        @Override public void add(Status status, String origin, boolean includeCallerData, boolean addCallerData, boolean addException, boolean addThrowable, boolean addStackTrace, boolean addMessage, boolean addLevel, boolean addTimestamp) {}
    }

    /**
     * Helper method to create a {@link SaxEventRecorder} with a fresh
     * {@link TestContext}.
     */
    private SaxEventRecorder newRecorder() {
        return new SaxEventRecorder(new TestContext());
    }

    @Test
    public void testGetTagNamePrefersLocalName() {
        SaxEventRecorder recorder = newRecorder();
        // localName non‑empty – should be returned
        assertEquals("local", recorder.getTagName("local", "qName"));
        // localName empty – qName should be used
        assertEquals("qName", recorder.getTagName("", "qName"));
        // both null – returns null (the code will return qName which is null)
        assertNull(recorder.getTagName(null, null));
    }

    @Test
    public void testIsSpaceOnly() {
        SaxEventRecorder recorder = newRecorder();
        assertTrue(recorder.isSpaceOnly("   "));
        assertTrue(recorder.isSpaceOnly("\n\t "));
        assertFalse(recorder.isSpaceOnly(" a "));
        assertFalse(recorder.isSpaceOnly("text"));
    }

    @Test
    public void testCharactersCreatesAndAppendsBodyEvent() {
        SaxEventRecorder recorder = newRecorder();

        // First characters call with non‑space text – creates a BodyEvent
        recorder.characters("Hello".toCharArray(), 0, 5);
        assertThat(recorder.getSaxEventList(), hasSize(1));
        assertTrue(recorder.getLastEvent() instanceof BodyEvent);
        BodyEvent first = (BodyEvent) recorder.getLastEvent();
        assertEquals("Hello", first.getBody());

        // Second characters call with more text – should be appended to same BodyEvent
        recorder.characters(", World".toCharArray(), 0, 7);
        assertThat(recorder.getSaxEventList(), hasSize(1)); // still only one event
        BodyEvent afterAppend = (BodyEvent) recorder.getLastEvent();
        assertEquals("Hello, World", afterAppend.getBody());

        // Space‑only text after a BodyEvent – should be ignored
        recorder.characters("   ".toCharArray(), 0, 3);
        assertThat(recorder.getSaxEventList(), hasSize(1));
    }

    @Test
    public void testStartAndEndElementManipulateElementPath() {
        SaxEventRecorder recorder = newRecorder();

        // elementPath should be empty initially
        assertEquals(0, recorder.elementPath.size());

        // Simulate a start element
        recorder.startElement("", "root", "root", null);
        assertEquals(1, recorder.elementPath.size());
        assertEquals("root", recorder.elementPath.peekLast());

        // Simulate a nested start element
        recorder.startElement("", "child", "child", null);
        assertEquals(2, recorder.elementPath.size());
        assertEquals("child", recorder.elementPath.peekLast());

        // End the nested element
        recorder.endElement("", "child", "child");
        assertEquals(1, recorder.elementPath.size());
        assertEquals("root", recorder.elementPath.peekLast());

        // End the root element
        recorder.endElement("", "root", "root");
        assertEquals(0, recorder.elementPath.size());
    }

    @Test
    public void testRecordEventsParsesSimpleXml() throws Exception {
        String xml = "<root><child>text</child><empty/></root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        SaxEventRecorder recorder = newRecorder();

        recorder.recordEvents(is);

        List<SaxEvent> events = recorder.getSaxEventList();

        // Expected sequence:
        // Start root, Start child, Body "text", End child, Start empty, End empty, End root
        assertThat(events, hasSize(7));
        assertTrue(events.get(0) instanceof StartEvent);
        assertEquals("root", ((StartEvent) events.get(0)).getLocalName());

        assertTrue(events.get(1) instanceof StartEvent);
        assertEquals("child", ((StartEvent) events.get(1)).getLocalName());

        assertTrue(events.get(2) instanceof BodyEvent);
        assertEquals("text", ((BodyEvent) events.get(2)).getBody());

        assertTrue(events.get(3) instanceof EndEvent);
        assertEquals("child", ((EndEvent) events.get(3)).getLocalName());

        assertTrue(events.get(4) instanceof StartEvent);
        assertEquals("empty", ((StartEvent) events.get(4)).getLocalName());

        assertTrue(events.get(5) instanceof EndEvent);
        assertEquals("empty", ((EndEvent) events.get(5)).getLocalName());

        assertTrue(events.get(6) instanceof EndEvent);
        assertEquals("root", ((EndEvent) events.get(6)).getLocalName());

        // After a successful parse the elementPath must be empty
        assertEquals(0, recorder.elementPath.size());
    }

    @Test
    public void testRecordEventsMalformedXmlThrowsJoranException() throws Exception {
        // Missing closing tag for <child>
        String malformedXml = "<root><child>oops</root>";
        InputStream is = new ByteArrayInputStream(malformedXml.getBytes("UTF-8"));
        SaxEventRecorder recorder = newRecorder();

        try {
            recorder.recordEvents(is);
            fail("Expected JoranException due to malformed XML");
        } catch (JoranException je) {
            // Expected – verify that the cause is a SAXParseException
            assertTrue(je.getCause() instanceof SAXParseException);
        }
    }

    @Test
    public void testErrorAndWarningAddStatusMessages() throws Exception {
        SaxEventRecorder recorder = newRecorder();

        // Create a SAXParseException with known line/column numbers
        SAXParseException spe = new SAXParseException("boom", "publicId", "systemId", 10, 20);

        // error() should add two error messages via ContextAwareImpl
        recorder.error(spe);
        // warning() should add a warning message
        recorder.warning(spe);
        // fatalError() should add two error messages
        recorder.fatalError(spe);

        // The TestContext's StatusManager records added Status objects.
        TestContext ctx = (TestContext) recorder.getContext();
        List<Status> statuses = ctx.getStatusManager().getStatuses();

        // We expect 5 status objects: 2 from error, 1 from warning, 2 from fatalError
        assertEquals(5, statuses.size());

        // Verify that the messages contain the expected prefixes
        assertThat(statuses.get(0).getMessage(), containsString(CoreConstants.XML_PARSING + " - Parsing error"));
        assertThat(statuses.get(1).getMessage(), containsString("boom"));
        assertThat(statuses.get(2).getMessage(), containsString(CoreConstants.XML_PARSING + " - Parsing warning"));
        assertThat(statuses.get(3).getMessage(), containsString(CoreConstants.XML_PARSING + " - Parsing fatal error"));
        assertThat(statuses.get(4).getMessage(), containsString("boom"));
    }

    @Test
    public void testAddErrorInfoWarnDelegateToContextAwareImpl() {
        // The ContextAwareImpl used inside the recorder forwards calls to the
        // Context's StatusManager. By using the TestContext we can verify that
        // the calls do not throw and that the underlying StatusManager receives
        // a status (the concrete implementation of Status is not needed for the
        // test – we only ensure that the methods are callable without NPE).
        SaxEventRecorder recorder = newRecorder();

        // These calls should not throw any exception
        recorder.addError("error message");
        recorder.addError("error with exception", new RuntimeException("test"));
        recorder.addInfo("info message");
        recorder.addInfo("info with exception", new IllegalStateException("info"));
        recorder.addWarn("warn message");
        recorder.addWarn("warn with exception", new IllegalArgumentException("warn"));
    }

    @Test
    public void testLocatorIsStoredAndReturned() {
        SaxEventRecorder recorder = newRecorder();

        LocatorImpl locator = new LocatorImpl();
        locator.setLineNumber(42);
        locator.setColumnNumber(7);
        recorder.setDocumentLocator(locator);

        assertSame(locator, recorder.getLocator());
    }

    @Test
    public void testGetLastEventWhenEmptyReturnsNull() {
        SaxEventRecorder recorder = newRecorder();
        assertNull(recorder.getLastEvent());
    }

    @Test
    public void testShouldIgnoreForElementPathDefaultIsFalse() {
        SaxEventRecorder recorder = newRecorder();
        assertFalse(recorder.shouldIgnoreForElementPath("anyTag"));
    }
}
