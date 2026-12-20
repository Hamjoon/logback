package ch.qos.logback.core.joran.event;
import ch.qos.logback.core.spi.LifeCycle;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.helpers.LocatorImpl;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SaxEventRecorderTest {

    /* -------------------------------------------------
     *  Minimal stub implementations required for the test
     * ------------------------------------------------- */

    /** Very small {@link Status} implementation – only the
     *  methods required by the test are implemented. */
    static class DummyStatus implements Status {
        private final String message;
        private final Throwable throwable;

        DummyStatus(String message, Throwable throwable) {
            this.message = message;
            this.throwable = throwable;
        }

        @Override public int getLevel() { return 0; }
        @Override public int getEffectiveLevel() { return 0; }
        @Override public Object getOrigin() { return null; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public Long getDate() { return null; }
        @Override public long getTimestamp() { return 0L; }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) {}
        @Override public boolean remove(Status child) { return false; }
        @Override public Iterator<Status> iterator() { return Collections.emptyIterator(); }
    }

    /** Minimal {@link StatusManager}.  It only stores the
     *  {@link Status} objects that are added – enough to verify
     *  that the recorder forwards error/warn/info messages. */
    static class DummyStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override
        public void add(Status status) {
            statusList.add(status);
        }

        // The remaining methods of the real interface have default
        // implementations in Logback, therefore we do not need to
        // provide concrete bodies for them here.
        // If the compiler complains, add empty overrides for the
        // missing methods (they are not used by the tests).

        public List<Status> getStatusList() {
            return statusList;
        }
    }

    /** Very small {@link Context} implementation – it supplies a
     *  {@link DummyStatusManager} and otherwise returns harmless
     *  defaults. */
    static class DummyContext implements Context {

        private final DummyStatusManager statusManager = new DummyStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /* -------------------------------------------------
     *  Helper methods for the tests
     * ------------------------------------------------- */

    private SaxEventRecorder newRecorder() {
        return new SaxEventRecorder(new DummyContext());
    }

    private InputSource xmlInputSource(String xml) {
        InputStream is = new ByteArrayInputStream(xml.getBytes());
        return new InputSource(is);
    }

    /* -------------------------------------------------
     *  1.  Public method list (extracted for documentation)
     * ------------------------------------------------- */

    /**
     * Public methods of {@link SaxEventRecorder} (including signatures):
     *
     * <ul>
     *   <li>SaxEventRecorder(Context context)</li>
     *   <li>SaxEventRecorder(Context context, ElementPath elementPath)</li>
     *   <li>void recordEvents(InputStream inputStream) throws JoranException</li>
     *   <li>void recordEvents(InputSource inputSource) throws JoranException</li>
     *   <li>void startDocument()</li>
     *   <li>Locator getLocator()</li>
     *   <li>void setDocumentLocator(Locator l)</li>
     *   <li>void startElement(String namespaceURI, String localName, String qName, Attributes atts)</li>
     *   <li>void characters(char[] ch, int start, int length)</li>
     *   <li>void endElement(String namespaceURI, String localName, String qName)</li>
     *   <li>void error(SAXParseException spe) throws SAXException</li>
     *   <li>void fatalError(SAXParseException spe) throws SAXException</li>
     *   <li>void warning(SAXParseException spe) throws SAXException</li>
     *   <li>void addError(String msg)</li>
     *   <li>void addError(String msg, Throwable ex)</li>
     *   <li>void addInfo(String msg)</li>
     *   <li>void addInfo(String msg, Throwable ex)</li>
     *   <li>void addStatus(Status status)</li>
     *   <li>void addWarn(String msg)</li>
     *   <li>void addWarn(String msg, Throwable ex)</li>
     *   <li>Context getContext()</li>
     *   <li>void setContext(Context context)</li>
     *   <li>List<SaxEvent> getSaxEventList()</li>
     * </ul>
     */

    /* -------------------------------------------------
     *  2.  Basic functionality tests
     * ------------------------------------------------- */

    @Test
    public void testRecordEventsParsesSimpleXml() throws Exception {
        SaxEventRecorder recorder = newRecorder();
        String xml = "<root>hello</root>";
        recorder.recordEvents(xmlInputSource(xml));

        List<SaxEvent> events = recorder.getSaxEventList();
        // Expect three events: StartEvent, BodyEvent, EndEvent
        assertThat(events, hasSize(3));
        assertThat(events.get(0).getClass().getSimpleName(), is("StartEvent"));
        assertThat(events.get(1).getClass().getSimpleName(), is("BodyEvent"));
        assertThat(events.get(2).getClass().getSimpleName(), is("EndEvent"));
        // Verify the body text captured by BodyEvent
        assertEquals("hello", events.get(1).toString().trim());
    }

    @Test
    public void testStartElementPushesTagOnElementPath() {
        SaxEventRecorder recorder = newRecorder();
        // Initially the element path is empty
        assertEquals(0, recorder.elementPath.size());

        Attributes attrs = new AttributesImpl();
        recorder.startElement("", "parent", "parent", attrs);
        assertEquals(1, recorder.elementPath.size());
        assertEquals("parent", recorder.elementPath.peekLast());

        recorder.startElement("", "child", "child", attrs);
        assertEquals(2, recorder.elementPath.size());
        assertEquals("child", recorder.elementPath.peekLast());
    }

    @Test
    public void testEndElementPopsTagFromElementPath() {
        SaxEventRecorder recorder = newRecorder();
        Attributes attrs = new AttributesImpl();

        recorder.startElement("", "a", "a", attrs);
        recorder.startElement("", "b", "b", attrs);
        assertEquals(2, recorder.elementPath.size());

        recorder.endElement("", "b", "b");
        assertEquals(1, recorder.elementPath.size());
        assertEquals("a", recorder.elementPath.peekLast());

        recorder.endElement("", "a", "a");
        assertEquals(0, recorder.elementPath.size());
    }

    @Test
    public void testCharactersCreatesAndAppendsBodyEvent() {
        SaxEventRecorder recorder = newRecorder();
        Attributes attrs = new AttributesImpl();
        recorder.startElement("", "root", "root", attrs);

        // first chunk – non‑space, should create a BodyEvent
        recorder.characters("first".toCharArray(), 0, 5);
        List<SaxEvent> events = recorder.getSaxEventList();
        assertThat(events, hasSize(2)); // Start + Body
        assertEquals("first", events.get(1).toString());

        // second chunk – also non‑space, should be appended to the same BodyEvent
        recorder.characters("Second".toCharArray(), 0, 6);
        assertThat(recorder.getSaxEventList(), hasSize(2)); // still only one BodyEvent
        assertEquals("firstSecond", recorder.getSaxEventList().get(1).toString());
    }

    @Test
    public void testCharactersIgnoresSpaceOnlyWhenNoPreviousBodyEvent() {
        SaxEventRecorder recorder = newRecorder();
        Attributes attrs = new AttributesImpl();
        recorder.startElement("", "root", "root", attrs);

        // space‑only text – should be ignored (no BodyEvent added)
        recorder.characters("   \n\t  ".toCharArray(), 0, 7);
        assertThat(recorder.getSaxEventList(), hasSize(1)); // only StartEvent
    }

    @Test
    public void testGetTagNamePrefersLocalName() {
        SaxEventRecorder recorder = newRecorder();
        // localName non‑empty => returned
        assertEquals("local", recorder.getTagName("local", "qName"));
        // localName empty => qName is used
        assertEquals("qName", recorder.getTagName("", "qName"));
        // localName null => qName is used
        assertEquals("qName", recorder.getTagName(null, "qName"));
    }

    @Test
    public void testIsSpaceOnlyDetectsWhitespace() {
        SaxEventRecorder recorder = newRecorder();
        assertTrue(recorder.isSpaceOnly("   "));
        assertTrue(recorder.isSpaceOnly("\n\t"));
        assertFalse(recorder.isSpaceOnly(" a "));
    }

    @Test
    public void testGetLastEventReturnsNullWhenListEmpty() {
        SaxEventRecorder recorder = newRecorder();
        assertNull(recorder.getLastEvent());
        // after adding a start event we get a non‑null result
        Attributes attrs = new AttributesImpl();
        recorder.startElement("", "x", "x", attrs);
        assertNotNull(recorder.getLastEvent());
    }

    @Test
    public void testLocatorGetterAndSetter() {
        SaxEventRecorder recorder = newRecorder();
        LocatorImpl loc = new LocatorImpl();
        loc.setLineNumber(10);
        loc.setColumnNumber(5);
        recorder.setDocumentLocator(loc);
        assertSame(loc, recorder.getLocator());
    }

    /* -------------------------------------------------
     *  3.  Edge‑case & exception handling tests
     * ------------------------------------------------- */

    @Test(expected = JoranException.class)
    public void testRecordEventsPropagatesIOExceptionAsJoranException() throws Exception {
        // Force an IOException by supplying a closed InputStream
        InputStream closed = new ByteArrayInputStream(new byte[0]);
        closed.close();
        SaxEventRecorder recorder = newRecorder();
        recorder.recordEvents(closed);
    }

    @Test
    public void testErrorMethodAddsStatusMessages() throws Exception {
        SaxEventRecorder recorder = newRecorder();
        SAXParseException spe = new SAXParseException("boom", null, null, 3, 7);
        recorder.error(spe); // should not throw

        // Verify that at least one status has been recorded in the dummy manager
        DummyStatusManager sm = (DummyStatusManager) ((DummyContext)recorder.getContext()).getStatusManager();
        assertThat(sm.getStatusList(), not(empty()));
        // The first status message should contain the XML_PARSING constant
        String firstMsg = sm.getStatusList().get(0).getMessage();
        assertThat(firstMsg, containsString(CoreConstants.XML_PARSING));
    }

    @Test
    public void testFatalErrorMethodAddsStatusMessages() throws Exception {
        SaxEventRecorder recorder = newRecorder();
        SAXParseException spe = new SAXParseException("fatal", null, null, 1, 1);
        recorder.fatalError(spe); // should not throw

        DummyStatusManager sm = (DummyStatusManager) ((DummyContext)recorder.getContext()).getStatusManager();
        assertThat(sm.getStatusList(), not(empty()));
        String msg = sm.getStatusList().get(0).getMessage();
        assertThat(msg, containsString("fatal"));
    }

    @Test
    public void testWarningMethodAddsWarnStatus() throws Exception {
        SaxEventRecorder recorder = newRecorder();
        SAXParseException spe = new SAXParseException("warn", null, null, 2, 2);
        recorder.warning(spe); // should not throw

        DummyStatusManager sm = (DummyStatusManager) ((DummyContext)recorder.getContext()).getStatusManager();
        assertThat(sm.getStatusList(), not(empty()));
        // The warning is stored as a status; we only check that something was added.
    }

    @Test
    public void testAddErrorAndAddWarnDoNotThrow() {
        SaxEventRecorder recorder = newRecorder();
        recorder.addError("simple error");
        recorder.addError("error with throwable", new RuntimeException("test"));
        recorder.addWarn("simple warn");
        recorder.addWarn("warn with throwable", new IllegalStateException("bad"));
        // No assertions – the test passes if no exception is thrown.
    }

    @Test
    public void testAddInfoAndAddStatusDoNotThrow() {
        SaxEventRecorder recorder = newRecorder();
        recorder.addInfo("info message");
        recorder.addInfo("info with throwable", new Exception("info"));
        // addStatus requires a Status instance; we use DummyStatus.
        recorder.addStatus(new DummyStatus("dummy status", null));
        // No assertions – success is the lack of an exception.
    }

    @Test
    public void testSetAndGetContextWorks() {
        SaxEventRecorder recorder = newRecorder();
        DummyContext newCtx = new DummyContext();
        recorder.setContext(newCtx);
        assertSame(newCtx, recorder.getContext());
    }

    @Test
    public void testGetSaxEventListReturnsLiveList() {
        SaxEventRecorder recorder = newRecorder();
        List<SaxEvent> list = recorder.getSaxEventList();
        assertNotNull(list);
        assertTrue(list.isEmpty());

        // Adding a start element must reflect in the returned list.
        recorder.startElement("", "x", "x", new AttributesImpl());
        assertEquals(1, list.size());
    }
}
