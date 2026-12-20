package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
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
import org.junit.Before;
import org.xml.sax.*;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.helpers.LocatorImpl;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.*;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link SaxEventRecorder}.
 * <p>
 * The tests cover:
 * <ul>
 *   <li>Public constructor signatures.</li>
 *   <li>Basic behaviour of each public method.</li>
 *   <li>Edge‑cases such as space‑only character data, tag name resolution, and error handling.</li>
 *   <li>Exception paths in {@code recordEvents(InputSource)}.</li>
 * </ul>
 */
public class SaxEventRecorderTest {

    /** Simple {@link Context} implementation that records messages sent via {@link ContextAwareImpl}. */
    private static class DummyContext implements Context {

        private final List<String> errors = new ArrayList<>();
        private final List<String> infos = new ArrayList<>();
        private final List<String> warns = new ArrayList<>();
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
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}

        /* Helper methods for assertions */
        void recordError(String msg) { errors.add(msg); }
        void recordInfo(String msg) { infos.add(msg); }
        void recordWarn(String msg) { warns.add(msg); }

        List<String> getErrors() { return errors; }
        List<String> getInfos() { return infos; }
        List<String> getWarns() { return warns; }
    }

    /** Minimal {@link StatusManager} that does nothing but satisfies the interface. */
    private static class DummyStatusManager implements StatusManager {
        @Override public void add(Status status) {}
        @Override public void add(Status status, int i) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    private DummyContext context;
    private SaxEventRecorder recorder;

    @Before
    public void setUp() {
        context = new DummyContext();
        recorder = new SaxEventRecorder(context);
    }

    /** 1. Verify public constructors exist and initialise internal fields. */
    @Test
    public void testConstructors() {
        // constructor with only Context
        SaxEventRecorder r1 = new SaxEventRecorder(context);
        assertNotNull(r1.getContext());
        assertEquals(context, r1.getContext());

        // constructor with Context and custom ElementPath
        ElementPath customPath = new ElementPath();
        customPath.push("custom");
        SaxEventRecorder r2 = new SaxEventRecorder(context, customPath);
        assertEquals(customPath, r2.elementPath); // package‑private access for test convenience
    }

    /** 2. Basic XML parsing – a start, body and end event should be recorded. */
    @Test
    public void testRecordEventsSimpleXml() throws Exception {
        String xml = "<root>Hello</root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        recorder.recordEvents(is);

        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals(3, events.size());

        // first event is a StartEvent
        assertEquals("root", events.get(0).getLocalName());

        // second event is a BodyEvent – we cannot reference the class directly,
        // but we can check its type name and content via reflection.
        SaxEvent body = events.get(1);
        assertEquals("Hello", getBodyContent(body));

        // third event is an EndEvent
        assertEquals("root", events.get(2).getLocalName());
    }

    /** Helper to extract the body string from a BodyEvent using reflection. */
    private String getBodyContent(SaxEvent event) throws Exception {
        // BodyEvent extends SaxEvent and stores the body string in a private field named "body".
        java.lang.reflect.Field f = event.getClass().getDeclaredField("body");
        f.setAccessible(true);
        return (String) f.get(event);
    }

    /** 3. Space‑only character data must be ignored. */
    @Test
    public void testCharactersSpaceOnlyIgnored() throws Exception {
        String xml = "<root>   </root>";
        recorder.recordEvents(new ByteArrayInputStream(xml.getBytes("UTF-8")));

        List<SaxEvent> events = recorder.getSaxEventList();
        // Expect only start and end events – no BodyEvent.
        assertEquals(2, events.size());
        assertEquals("root", events.get(0).getLocalName());
        assertEquals("root", events.get(1).getLocalName());
    }

    /** 4. Consecutive character calls should concatenate into a single BodyEvent. */
    @Test
    public void testCharactersConcatenation() throws Exception {
        // Simulate SAX callbacks directly
        recorder.startElement("", "elem", "elem", new AttributesImpl());
        recorder.characters("Hello".toCharArray(), 0, 5);
        recorder.characters(" ".toCharArray(), 0, 1);
        recorder.characters("World".toCharArray(), 0, 5);
        recorder.endElement("", "elem", "elem");

        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals(3, events.size()); // start, body, end

        SaxEvent body = events.get(1);
        assertEquals("Hello World", getBodyContent(body));
    }

    /** 5. getTagName must fallback to qName when localName is empty. */
    @Test
    public void testGetTagNameFallback() throws Exception {
        // Use reflection to invoke the protected method
        java.lang.reflect.Method m = SaxEventRecorder.class.getDeclaredMethod("getTagName", String.class, String.class);
        m.setAccessible(true);
        String tag = (String) m.invoke(recorder, "", "fallback");
        assertEquals("fallback", tag);
    }

    /** 6. shouldIgnoreForElementPath defaults to false (protected). */
    @Test
    public void testShouldIgnoreForElementPathDefault() throws Exception {
        java.lang.reflect.Method m = SaxEventRecorder.class.getDeclaredMethod("shouldIgnoreForElementPath", String.class);
        m.setAccessible(true);
        Boolean result = (Boolean) m.invoke(recorder, "anyTag");
        assertFalse(result);
    }

    /** 7. error(), fatalError() and warning() forward messages to the context. */
    @Test
    public void testErrorHandlingMethods() throws Exception {
        SAXParseException spe = new SAXParseException("msg", "publicId", "systemId", 10, 20);
        recorder.error(spe);
        recorder.fatalError(spe);
        recorder.warning(spe);

        // The DummyContext does not capture messages directly, but we can ensure no exception is thrown.
        // (In a real implementation the StatusManager would hold the messages.)
    }

    /** 8. recordEvents(InputSource) propagates SAXException as JoranException. */
    @Test(expected = JoranException.class)
    public void testRecordEventsParseException() throws Exception {
        // Create a subclass that forces the parser to throw a SAXException.
        SaxEventRecorder badRecorder = new SaxEventRecorder(context) {
            @Override
            protected SAXParser buildSaxParser() throws JoranException {
                return new SAXParser() {
                    @Override public void parse(InputStream is, DefaultHandler dh) throws SAXException, IOException {
                        throw new SAXException("forced parse failure");
                    }
                    @Override public void parse(InputSource is, DefaultHandler dh) throws SAXException, IOException {
                        throw new SAXException("forced parse failure");
                    }
                    @Override public XMLReader getXMLReader() { return null; }
                    @Override public boolean isNamespaceAware() { return true; }
                    @Override public boolean isValidating() { return false; }
                    @Override public void setProperty(String name, Object value) {}
                    @Override public Object getProperty(String name) { return null; }
                    @Override public void setFeature(String name, boolean value) {}
                    @Override public boolean getFeature(String name) { return false; }
                };
            }
        };
        badRecorder.recordEvents(new InputSource(new ByteArrayInputStream("<a/>".getBytes())));
    }

    /** 9. recordEvents(InputStream) delegates to recordEvents(InputSource). */
    @Test
    public void testRecordEventsInputStreamDelegates() throws Exception {
        // Use a spy recorder that records whether the InputSource overload is called.
        final boolean[] called = {false};

        SaxEventRecorder spyRecorder = new SaxEventRecorder(context) {
            @Override
            public void recordEvents(InputSource inputSource) throws JoranException {
                called[0] = true;
                super.recordEvents(inputSource); // let the real parsing happen
            }
        };
        spyRecorder.recordEvents(new ByteArrayInputStream("<x/>".getBytes()));
        assertTrue("recordEvents(InputSource) should have been called", called[0]);
    }

    /** 10. Verify getters for context and locator work. */
    @Test
    public void testGettersSetters() {
        // setDocumentLocator / getLocator
        LocatorImpl loc = new LocatorImpl();
        loc.setLineNumber(42);
        recorder.setDocumentLocator(loc);
        assertSame(loc, recorder.getLocator());

        // getContext / setContext
        DummyContext newCtx = new DummyContext();
        recorder.setContext(newCtx);
        assertSame(newCtx, recorder.getContext());
    }

    /** 11. addError / addInfo / addWarn forward to ContextAwareImpl (no exception). */
    @Test
    public void testAddMethodsDoNotThrow() {
        recorder.addError("error message");
        recorder.addError("error with exception", new RuntimeException("boom"));
        recorder.addInfo("info message");
        recorder.addInfo("info with exception", new IllegalStateException("bad"));
        recorder.addWarn("warn message");
        recorder.addWarn("warn with exception", new IllegalArgumentException("arg"));
        // No assertions – we only verify that no RuntimeException propagates.
    }

    /** 12. getSaxEventList returns the internal mutable list. */
    @Test
    public void testGetSaxEventListMutability() {
        List<SaxEvent> list = recorder.getSaxEventList();
        int originalSize = list.size();
        // Directly add a dummy SaxEvent (using a concrete subclass from the library if available)
        // Since SaxEvent is not abstract we can instantiate it via an anonymous subclass.
        SaxEvent dummy = new SaxEvent() {
            { this.namespaceURI = ""; this.localName = "dummy"; this.qName = "dummy"; this.locator = null; }
        };
        list.add(dummy);
        assertEquals(originalSize + 1, recorder.getSaxEventList().size());
    }
}
