package ch.qos.logback.core.joran.event;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;
import org.xml.sax.InputSource;
import org.xml.sax.SAXParseException;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link SaxEventRecorder}.
 *
 * The test class follows the steps requested:
 *
 * 1. Lists all public methods of {@code SaxEventRecorder}.
 * 2. Provides a basic test for each method.
 * 3. Identifies edge‑cases (null/empty inputs, malformed XML, space‑only text,
 *    IOException during parsing, etc.).
 * 4. Adds dedicated tests for those edge‑cases.
 *
 * Helper classes {@code MinimalContext}, {@code MinimalStatusManager} and
 * {@code TestRecorder} are defined inside the test file so that no external
 * mocking framework is required (the problem statement forbids mocking).
 */
public class SaxEventRecorderTest {

    /* --------------------------------------------------------------------- *
     *  1. PUBLIC METHODS OF SaxEventRecorder (extracted from the source)   *
     * --------------------------------------------------------------------- *
     *
     * public SaxEventRecorder(Context context)
     * public SaxEventRecorder(Context context, ElementPath elementPath)
     * public InputSource resolveEntity(String publicId, String systemId) throws SAXException, IOException
     * public final void recordEvents(InputStream inputStream) throws JoranException
     * public void recordEvents(InputSource inputSource) throws JoranException
     * public void startDocument()
     * public Locator getLocator()
     * public void setDocumentLocator(Locator l)
     * public void startElement(String namespaceURI, String localName, String qName, Attributes atts)
     * public void characters(char[] ch, int start, int length)
     * public void endElement(String namespaceURI, String localName, String qName)
     * public void error(SAXParseException spe) throws SAXException
     * public void fatalError(SAXParseException spe) throws SAXException
     * public void warning(SAXParseException spe) throws SAXException
     * public void addError(String msg)
     * public void addError(String msg, Throwable ex)
     * public void addInfo(String msg)
     * public void addInfo(String msg, Throwable ex)
     * public void addStatus(Status status)
     * public void addWarn(String msg)
     * public void addWarn(String msg, Throwable ex)
     * public Context getContext()
     * public void setContext(Context context)
     * public List<SaxEvent> getSaxEventList()
     *
     * --------------------------------------------------------------------- */

    /* --------------------------------------------------------------------- *
     *  Helper implementations                                               *
     * --------------------------------------------------------------------- */

    /**
     * Minimal {@link Context} implementation – only the methods that are
     * required by {@link SaxEventRecorder} are provided.
     */
    private static class MinimalContext implements Context {

        private final MinimalStatusManager statusManager = new MinimalStatusManager();

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        // -----------------------------------------------------------------
        // The remaining methods are not used by the recorder; they are
        // implemented with simple stubs.
        // -----------------------------------------------------------------
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /**
     * Very small {@link StatusManager} implementation that merely records
     * added {@link Status} objects in a list – this allows the tests to
     * verify that warnings / errors are reported without needing the full
     * Logback implementation.
     */
    private static class MinimalStatusManager implements StatusManager {

        final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }

        // The rest of the API is not needed for the current tests.
        @Override public void add(com.ch.qos.logback.core.status.OnConsoleStatusListener listener) {}
        @Override public void add(com.ch.qos.logback.core.status.OnConsoleStatusListener listener, int level) {}
        @Override public void add(StatusListener listener) {}
        @Override public void add(StatusListener listener, int level) {}
        @Override public void remove(StatusListener listener) {}
        @Override public void removeAll(StatusListener listener) {}
        @Override public void setLevel(int level) {}
        @Override public int getLevel() { return 0; }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public java.util.List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public int getCount() { return statuses.size(); }
        @Override public void add(Status status, int level) {}
        @Override public void add(Status status, int level, boolean addToStatusList) {}
        @Override public void addOnConsoleListener(ch.qos.logback.core.status.OnConsoleStatusListener listener) {}
        @Override public void removeOnConsoleListener(ch.qos.logback.core.status.OnConsoleStatusListener listener) {}
        @Override public java.util.List<StatusListener> getCopyOfListenersList() { return null; }
    }

    /**
     * Subclass of {@link SaxEventRecorder} that makes a few protected
     * members visible for testing and captures warnings generated by
     * {@code resolveEntity}.
     */
    private static class TestRecorder extends SaxEventRecorder {

        final List<String> warnedMessages = new ArrayList<>();

        public TestRecorder(Context context) {
            super(context);
        }

        public TestRecorder(Context context, ElementPath elementPath) {
            super(context, elementPath);
        }

        // expose protected methods for direct testing
        public String exposeGetTagName(String localName, String qName) {
            return super.getTagName(localName, qName);
        }

        public boolean exposeIsSpaceOnly(String bodyStr) {
            return super.isSpaceOnly(bodyStr);
        }

        // capture warnings instead of delegating to ContextAwareImpl
        @Override
        public void addWarn(String msg) {
            warnedMessages.add(msg);
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            warnedMessages.add(msg + " : " + ex.getMessage());
        }

        // helper to retrieve the last recorded event (used in several tests)
        public SaxEvent getLastEvent() {
            return super.getLastEvent();
        }
    }

    /* --------------------------------------------------------------------- *
     *  2. BASIC TESTS FOR EACH PUBLIC METHOD                               *
     * --------------------------------------------------------------------- */

    @Test
    public void testConstructorsInitializeFields() {
        MinimalContext ctx = new MinimalContext();
        SaxEventRecorder rec1 = new SaxEventRecorder(ctx);
        assertNotNull(rec1.getSaxEventList());
        assertEquals(0, rec1.getSaxEventList().size());

        ElementPath customPath = new ElementPath();
        SaxEventRecorder rec2 = new SaxEventRecorder(ctx, customPath);
        assertSame(customPath, rec2.elementPath);
    }

    @Test
    public void testGetTagNameUsesLocalNameOrQName() {
        TestRecorder recorder = new TestRecorder(new MinimalContext());

        // local name present – should be returned
        assertEquals("local", recorder.exposeGetTagName("local", "qName"));

        // local name empty – fallback to qName
        assertEquals("qName", recorder.exposeGetTagName("", "qName"));

        // both null – should return null (the code will return qName which is null)
        assertNull(recorder.exposeGetTagName(null, null));
    }

    @Test
    public void testIsSpaceOnly() {
        TestRecorder recorder = new TestRecorder(new MinimalContext());

        assertTrue(recorder.exposeIsSpaceOnly("   "));
        assertTrue(recorder.exposeIsSpaceOnly("\n\t"));
        assertFalse(recorder.exposeIsSpaceOnly(" a "));
        assertFalse(recorder.exposeIsSpaceOnly(""));
    }

    @Test
    public void testStartDocumentDoesNothing() {
        TestRecorder recorder = new TestRecorder(new MinimalContext());
        recorder.startDocument(); // just ensure no exception is thrown
    }

    @Test
    public void testSetAndGetLocator() {
        TestRecorder recorder = new TestRecorder(new MinimalContext());
        Locator dummy = new Locator() {
            @Override public String getPublicId() { return null; }
            @Override public String getSystemId() { return null; }
            @Override public int getLineNumber() { return 10; }
            @Override public int getColumnNumber() { return 20; }
        };
        recorder.setDocumentLocator(dummy);
        assertSame(dummy, recorder.getLocator());
    }

    @Test
    public void testAddInfoAndAddErrorDelegateToContext() {
        // The recorder delegates to ContextAwareImpl; we only verify that the
        // call does not throw.
        TestRecorder recorder = new TestRecorder(new MinimalContext());
        recorder.addInfo("info message");
        recorder.addError("error message");
        // No assertions – we just ensure no NPE.
    }

    @Test
    public void testGetSaxEventListReturnsInternalList() {
        TestRecorder recorder = new TestRecorder(new MinimalContext());
        List<SaxEvent> list = recorder.getSaxEventList();
        assertNotNull(list);
        assertSame(list, recorder.getSaxEventList());
    }

    /* --------------------------------------------------------------------- *
     *  3. EDGE CASES & EXCEPTION HANDLING                                   *
     * --------------------------------------------------------------------- */

    @Test
    public void testResolveEntityReturnsWhitespaceAndAddsWarnings() throws Exception {
        TestRecorder recorder = new TestRecorder(new MinimalContext());

        InputSource source = recorder.resolveEntity(null, "http://example.com/evil.dtd");
        assertNotNull(source);
        // read the content of the returned InputSource
        try (InputStream is = source.getByteStream()) {
            byte[] bytes = new byte[10];
            int len = is.read(bytes);
            String content = new String(bytes, 0, len);
            assertEquals(" ", content);
        }

        // three warning messages are expected (see resolveEntity implementation)
        assertEquals(3, recorder.warnedMessages.size());
        assertTrue(recorder.warnedMessages.get(0).contains("Document Type Declaration"));
    }

    @Test
    public void testCharactersCreatesBodyEventWhenNonSpace() {
        TestRecorder recorder = new TestRecorder(new MinimalContext());

        // simulate start element to have a previous event (otherwise body would be ignored)
        recorder.startElement("", "root", "root", null);
        recorder.characters("Hello".toCharArray(), 0, 5);

        SaxEvent last = recorder.getLastEvent();
        assertTrue(last instanceof BodyEvent);
        assertEquals("Hello", ((BodyEvent) last).getBody());
    }

    @Test
    public void testCharactersIgnoresSpaceOnlyWhenNoPriorBodyEvent() {
        TestRecorder recorder = new TestRecorder(new MinimalContext());

        recorder.characters("   ".toCharArray(), 0, 3);
        assertTrue(recorder.getSaxEventList().isEmpty());
    }

    @Test
    public void testCharactersAppendsToExistingBodyEvent() {
        TestRecorder recorder = new TestRecorder(new MinimalContext());

        recorder.startElement("", "root", "root", null);
        recorder.characters("Hello".toCharArray(), 0, 5);
        recorder.characters(", World".toCharArray(), 0, 7);

        SaxEvent last = recorder.getLastEvent();
        assertTrue(last instanceof BodyEvent);
        assertEquals("Hello, World", ((BodyEvent) last).getBody());
    }

    @Test
    public void testStartAndEndElementRecordEventsAndElementPath() throws Exception {
        String xml = "<root><child>text</child></root>";
        TestRecorder recorder = new TestRecorder(new MinimalContext());

        recorder.recordEvents(new ByteArrayInputStream(xml.getBytes()));
        List<SaxEvent> events = recorder.getSaxEventList();

        // Expected sequence: Start(root), Start(child), Body(text), End(child), End(root)
        assertEquals(5, events.size());
        assertTrue(events.get(0) instanceof StartEvent);
        assertTrue(events.get(1) instanceof StartEvent);
        assertTrue(events.get(2) instanceof BodyEvent);
        assertTrue(events.get(3) instanceof EndEvent);
        assertTrue(events.get(4) instanceof EndEvent);

        // After parsing the elementPath must be empty again
        assertEquals(0, recorder.elementPath.size());
    }

    @Test(expected = JoranException.class)
    public void testRecordEventsThrowsJoranExceptionOnIOException() throws Exception {
        // InputStream that throws IOException on read()
        InputStream broken = new InputStream() {
            @Override public int read() throws IOException { throw new IOException("forced IO error"); }
        };
        TestRecorder recorder = new TestRecorder(new MinimalContext());
        recorder.recordEvents(broken);
    }

    @Test(expected = JoranException.class)
    public void testRecordEventsThrowsJoranExceptionOnMalformedXml() throws Exception {
        String malformed = "<root><unclosed></root>";
        TestRecorder recorder = new TestRecorder(new MinimalContext());
        recorder.recordEvents(new ByteArrayInputStream(malformed.getBytes()));
    }

    @Test
    public void testShouldIgnoreForElementPathDefaultIsFalse() {
        TestRecorder recorder = new TestRecorder(new MinimalContext());
        // The protected method is not overridden, so it must return false
        assertFalse(recorder.shouldIgnoreForElementPath("anyTag"));
    }

    @Test
    public void testGetLastEventReturnsNullWhenListEmpty() {
        TestRecorder recorder = new TestRecorder(new MinimalContext());
        assertNull(recorder.getLastEvent());
    }

    /* --------------------------------------------------------------------- *
     *  4. ADDITIONAL TESTS FOR PROTECTED BEHAVIOUR USING SUBCLASSING        *
     * --------------------------------------------------------------------- */

    private static class IgnoringRecorder extends TestRecorder {
        IgnoringRecorder(Context ctx) {
            super(ctx);
        }

        @Override
        protected boolean shouldIgnoreForElementPath(String tagName) {
            // ignore any tag named "ignoreMe"
            return "ignoreMe".equals(tagName);
        }
    }

    @Test
    public void testShouldIgnoreForElementPathAffectsElementPathPushPop() throws Exception {
        IgnoringRecorder recorder = new IgnoringRecorder(new MinimalContext());

        // First element is ignored – elementPath should stay empty
        recorder.startElement("", "ignoreMe", "ignoreMe", null);
        assertEquals(0, recorder.elementPath.size());

        // Second element is not ignored – elementPath should contain it
        recorder.startElement("", "keepMe", "keepMe", null);
        assertEquals(1, recorder.elementPath.size());
        assertEquals("keepMe", recorder.elementPath.peekLast());

        // End the non‑ignored element – path should be empty again
        recorder.endElement("", "keepMe", "keepMe");
        assertEquals(0, recorder.elementPath.size());
    }
}
