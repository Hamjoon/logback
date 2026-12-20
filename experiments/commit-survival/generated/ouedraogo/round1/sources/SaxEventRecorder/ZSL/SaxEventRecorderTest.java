package ch.qos.logback.core.joran.event;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.helpers.LocatorImpl;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class SaxEventRecorderTest {

    /* --------------------------------------------------------------------- *
     *  Minimal stub implementations for Context and StatusManager            *
     * --------------------------------------------------------------------- */

    /** Simple {@link Status} implementation that only records a message. */
    private static class SimpleStatus implements Status {
        private final String message;

        SimpleStatus(String message) {
            this.message = message;
        }

        @Override public int getLevel() { return 0; }
        @Override public int getEffectiveLevel() { return 0; }
        @Override public Object getOrigin() { return null; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return null; }
        @Override public Long getDate() { return null; }
        @Override public long getTimestamp() { return 0; }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) {}
        @Override public boolean remove(Status child) { return false; }
        @Override public java.util.Iterator<Status> iterator() { return java.util.Collections.emptyIterator(); }
    }

    /** Simple {@link StatusManager} that records the last added {@link Status}. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public void add(Status status, int i) { statuses.add(status); }
        @Override public void addCopyOf(Status status) { statuses.add(status); }
        @Override public void addCopyOf(Status status, int i) { statuses.add(status); }
        @Override public void addError(String msg) { statuses.add(new SimpleStatus(msg)); }
        @Override public void addError(String msg, Throwable ex) { statuses.add(new SimpleStatus(msg)); }
        @Override public void addInfo(String msg) { statuses.add(new SimpleStatus(msg)); }
        @Override public void addInfo(String msg, Throwable ex) { statuses.add(new SimpleStatus(msg)); }
        @Override public void addWarn(String msg) { statuses.add(new SimpleStatus(msg)); }
        @Override public void addWarn(String msg, Throwable ex) { statuses.add(new SimpleStatus(msg)); }
        @Override public void add(Status status, int i, boolean b) {}
        @Override public void addInfo(String msg, Throwable ex, int i) {}
        @Override public void addWarn(String msg, Throwable ex, int i) {}
        @Override public void addError(String msg, Throwable ex, int i) {}
        @Override public void addInfo(String msg, int i) {}
        @Override public void addWarn(String msg, int i) {}
        @Override public void addError(String msg, int i) {}
        @Override public void add(Status status, boolean b) {}
        @Override public void add(Status status, int i, boolean b, int i1) {}
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public void addOnConsoleListener(StatusListener listener) {}
        @Override public void removeOnConsoleListener(StatusListener listener) {}
        @Override public void removeAllOnConsoleListeners() {}
        @Override public void addListener(StatusListener listener) {}
        @Override public void removeListener(StatusListener listener) {}
        @Override public List<StatusListener> getCopyOfListenersList() { return java.util.Collections.emptyList(); }
        @Override public void addOnConsoleListener(StatusListener listener, int i) {}
        @Override public void removeOnConsoleListener(StatusListener listener, int i) {}
        @Override public void removeAllOnConsoleListeners(int i) {}
        @Override public void addListener(StatusListener listener, int i) {}
        @Override public void removeListener(StatusListener listener, int i) {}
        @Override public List<StatusListener> getCopyOfListenersList(int i) { return java.util.Collections.emptyList(); }
        @Override public void addOnConsoleListener(StatusListener listener, int i, boolean b) {}
        @Override public void removeOnConsoleListener(StatusListener listener, int i, boolean b) {}
        @Override public void removeAllOnConsoleListeners(int i, boolean b) {}
        @Override public void addListener(StatusListener listener, int i, boolean b) {}
        @Override public void removeListener(StatusListener listener, int i, boolean b) {}
        @Override public List<StatusListener> getCopyOfListenersList(int i, boolean b) { return java.util.Collections.emptyList(); }
        @Override public void addOnConsoleListener(StatusListener listener, boolean b) {}
        @Override public void removeOnConsoleListener(StatusListener listener, boolean b) {}
        @Override public void removeAllOnConsoleListeners(boolean b) {}
        @Override public void addListener(StatusListener listener, boolean b) {}
        @Override public void removeListener(StatusListener listener, boolean b) {}
        @Override public List<StatusListener> getCopyOfListenersList(boolean b) { return java.util.Collections.emptyList(); }
        @Override public void addOnConsoleListener(StatusListener listener, int i, boolean b, int i1) {}
        @Override public void removeOnConsoleListener(StatusListener listener, int i, boolean b, int i1) {}
        @Override public void removeAllOnConsoleListeners(int i, boolean b, int i1) {}
        @Override public void addListener(StatusListener listener, int i, boolean b, int i1) {}
        @Override public void removeListener(StatusListener listener, int i, boolean b, int i1) {}
        @Override public List<StatusListener> getCopyOfListenersList(int i, boolean b, int i1) { return java.util.Collections.emptyList(); }
        @Override public void addOnConsoleListener(StatusListener listener, int i, boolean b, int i1, int i2) {}
        @Override public void removeOnConsoleListener(StatusListener listener, int i, boolean b, int i1, int i2) {}
        @Override public void removeAllOnConsoleListeners(int i, boolean b, int i1, int i2) {}
        @Override public void addListener(StatusListener listener, int i, boolean b, int i1, int i2) {}
        @Override public void removeListener(StatusListener listener, int i, boolean b, int i1, int i2) {}
        @Override public List<StatusListener> getCopyOfListenersList(int i, boolean b, int i1, int i2) { return java.util.Collections.emptyList(); }
        @Override public void addOnConsoleListener(StatusListener listener, int i, boolean b, int i1, int i2, int i3) {}
        @Override public void removeOnConsoleListener(StatusListener listener, int i, boolean b, int i1, int i2, int i3) {}
        @Override public void removeAllOnConsoleListeners(int i, boolean b, int i1, int i2, int i3) {}
        @Override public void addListener(StatusListener listener, int i, boolean b, int i1, int i2, int i3) {}
        @Override public void removeListener(StatusListener listener, int i, boolean b, int i1, int i2, int i3) {}
        @Override public List<StatusListener> getCopyOfListenersList(int i, boolean b, int i1, int i2, int i3) { return java.util.Collections.emptyList(); }
        @Override public void addOnConsoleListener(StatusListener listener, int i, boolean b, int i1, int i2, int i3, int i4) {}
        @Override public void removeOnConsoleListener(StatusListener listener, int i, boolean b, int i1, int i2, int i3, int i4) {}
        @Override public void removeAllOnConsoleListeners(int i, boolean b, int i1, int i2, int i3, int i4) {}
        @Override public void addListener(StatusListener listener, int i, boolean b, int i1, int i2, int i3, int i4) {}
        @Override public void removeListener(StatusListener listener, int i, boolean b, int i1, int i2, int i3, int i4) {}
        @Override public List<StatusListener> getCopyOfListenersList(int i, boolean b, int i1, int i2, int i3, int i4) { return java.util.Collections.emptyList(); }
    }

    /** Simple {@link Context} implementation that only supplies a {@link StatusManager}. */
    private static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private String name;

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return java.util.Collections.emptyMap(); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return getExecutorService(); }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /* --------------------------------------------------------------------- *
     *  Helper method to create a recorder with a fresh SimpleContext          *
     * --------------------------------------------------------------------- */
    private SaxEventRecorder newRecorder() {
        return new SaxEventRecorder(new SimpleContext());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for getTagName                                                  *
     * --------------------------------------------------------------------- */

    @Test
    public void testGetTagNameUsesLocalName() {
        SaxEventRecorder rec = newRecorder();
        String tag = rec.getTagName("local", "qName");
        assertEquals("local", tag);
    }

    @Test
    public void testGetTagNameFallsBackToQName() {
        SaxEventRecorder rec = newRecorder();
        String tag = rec.getTagName("", "fallback");
        assertEquals("fallback", tag);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for startElement / elementPath handling                         *
     * --------------------------------------------------------------------- */

    @Test
    public void testStartElementAddsStartEventAndUpdatesElementPath() {
        SaxEventRecorder rec = newRecorder();
        Attributes attrs = new AttributesImpl(); // empty attributes
        rec.startElement("ns", "elem", "elem", attrs);

        // Verify that a StartEvent was recorded
        assertEquals(1, rec.getSaxEventList().size());
        assertTrue(rec.getSaxEventList().get(0) instanceof StartEvent);

        // Verify that elementPath now contains the pushed tag
        assertEquals("elem", rec.elementPath.peekLast());
    }

    @Test
    public void testStartElementIgnoresElementPathWhenShouldIgnoreReturnsTrue() {
        // Subclass to override shouldIgnoreForElementPath
        SaxEventRecorder rec = new SaxEventRecorder(new SimpleContext()) {
            @Override
            protected boolean shouldIgnoreForElementPath(String tagName) {
                return "ignoreMe".equals(tagName);
            }
        };
        Attributes attrs = new AttributesImpl();
        rec.startElement("", "ignoreMe", "ignoreMe", attrs);

        // The elementPath should stay empty because the tag is ignored
        assertEquals(0, rec.elementPath.size());

        // Still a StartEvent must be recorded
        assertEquals(1, rec.getSaxEventList().size());
        assertTrue(rec.getSaxEventList().get(0) instanceof StartEvent);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for characters handling                                        *
     * --------------------------------------------------------------------- */

    @Test
    public void testCharactersAppendsToExistingBodyEvent() {
        SaxEventRecorder rec = newRecorder();

        // first characters call creates a BodyEvent
        rec.characters("hello".toCharArray(), 0, 5);
        assertEquals(1, rec.getSaxEventList().size());
        assertTrue(rec.getSaxEventList().get(0) instanceof BodyEvent);
        BodyEvent be1 = (BodyEvent) rec.getSaxEventList().get(0);
        assertEquals("hello", be1.getBody());

        // second characters call should append to the existing BodyEvent
        rec.characters("world".toCharArray(), 0, 5);
        assertEquals(1, rec.getSaxEventList().size()); // still only one event
        BodyEvent be2 = (BodyEvent) rec.getSaxEventList().get(0);
        assertEquals("helloworld", be2.getBody());
    }

    @Test
    public void testCharactersIgnoresSpaceOnlyWhenNoPreviousBodyEvent() {
        SaxEventRecorder rec = newRecorder();

        // space‑only characters – should be ignored
        rec.characters("   ".toCharArray(), 0, 3);
        assertEquals(0, rec.getSaxEventList().size());

        // now add a real BodyEvent and then a space‑only one – the latter must be ignored
        rec.characters("text".toCharArray(), 0, 4);
        rec.characters("   ".toCharArray(), 0, 3);
        assertEquals(1, rec.getSaxEventList().size());
        assertTrue(rec.getSaxEventList().get(0) instanceof BodyEvent);
        BodyEvent be = (BodyEvent) rec.getSaxEventList().get(0);
        assertEquals("text", be.getBody());
    }

    /* --------------------------------------------------------------------- *
     *  Test for getLastEvent                                                *
     * --------------------------------------------------------------------- */

    @Test
    public void testGetLastEventBehaviour() {
        SaxEventRecorder rec = newRecorder();
        assertNull(rec.getLastEvent());

        rec.startElement("", "a", "a", new AttributesImpl());
        SaxEvent last = rec.getLastEvent();
        assertNotNull(last);
        assertTrue(last instanceof StartEvent);
        assertEquals("a", last.getLocalName());
    }

    /* --------------------------------------------------------------------- *
     *  Test for locator handling                                            *
     * --------------------------------------------------------------------- */

    @Test
    public void testLocatorSetAndGet() {
        SaxEventRecorder rec = newRecorder();
        LocatorImpl loc = new LocatorImpl();
        loc.setLineNumber(42);
        loc.setColumnNumber(7);
        rec.setDocumentLocator(loc);
        assertSame(loc, rec.getLocator());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for the high‑level recordEvents method (valid & invalid XML)   *
     * --------------------------------------------------------------------- */

    @Test
    public void testRecordEventsParsesSimpleXmlCorrectly() throws Exception {
        String xml = "<root><child>content</child></root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        SaxEventRecorder rec = newRecorder();

        rec.recordEvents(is);

        List<SaxEvent> events = rec.getSaxEventList();
        assertEquals(5, events.size());

        assertTrue(events.get(0) instanceof StartEvent);
        assertEquals("root", events.get(0).getLocalName());

        assertTrue(events.get(1) instanceof StartEvent);
        assertEquals("child", events.get(1).getLocalName());

        assertTrue(events.get(2) instanceof BodyEvent);
        assertEquals("content", ((BodyEvent) events.get(2)).getBody());

        assertTrue(events.get(3) instanceof EndEvent);
        assertEquals("child", events.get(3).getLocalName());

        assertTrue(events.get(4) instanceof EndEvent);
        assertEquals("root", events.get(4).getLocalName());

        // after parsing the elementPath must be empty
        assertEquals(0, rec.elementPath.size());
    }

    @Test(expected = JoranException.class)
    public void testRecordEventsMalformedXmlThrowsJoranException() throws Exception {
        // Missing closing tag for <child>
        String malformed = "<root><child></root>";
        InputStream is = new ByteArrayInputStream(malformed.getBytes("UTF-8"));
        SaxEventRecorder rec = newRecorder();

        rec.recordEvents(is);
    }

    /* --------------------------------------------------------------------- *
     *  Test that buildSaxParser returns a namespace‑aware parser            *
     * --------------------------------------------------------------------- */

    @Test
    public void testBuildSaxParserIsNamespaceAware() throws Exception {
        SaxEventRecorder rec = newRecorder();
        // Use reflection to invoke the private method
        java.lang.reflect.Method m = SaxEventRecorder.class.getDeclaredMethod("buildSaxParser");
        m.setAccessible(true);
        SAXParser parser = (SAXParser) m.invoke(rec);
        assertNotNull(parser);
        // The parser must be configured as namespace aware
        assertTrue(parser.getXMLReader().isNamespaceAware());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for ContextAware delegation (addError, getContext, etc.)    *
     * --------------------------------------------------------------------- */

    @Test
    public void testContextAwareDelegation() {
        SimpleContext ctx = new SimpleContext();
        ctx.setName("myCtx");
        SaxEventRecorder rec = new SaxEventRecorder(ctx);

        // Verify that getContext returns the same instance we supplied
        assertSame(ctx, rec.getContext());

        // Call the delegating methods – they should not throw
        rec.addInfo("info message");
        rec.addWarn("warn message");
        rec.addError("error message");
        rec.addInfo("info with ex", new RuntimeException("test"));
        rec.addWarn("warn with ex", new IllegalStateException("test"));
        rec.addError("error with ex", new IllegalArgumentException("test"));
    }
}
