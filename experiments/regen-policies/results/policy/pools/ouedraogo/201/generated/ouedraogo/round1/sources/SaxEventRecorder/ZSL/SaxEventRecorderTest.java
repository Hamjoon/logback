package ch.qos.logback.core.joran.event;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.InputSource;
import org.xml.sax.SAXParseException;
import org.xml.sax.helpers.AttributesImpl;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.Reader;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Comprehensive unit tests for {@link SaxEventRecorder}.
 *
 * The tests are written in the same package as the class under test so that
 * package‑private methods can be accessed directly.
 *
 * A minimal stub implementation of {@link Context} and {@link StatusManager}
 * is provided – this avoids the need for external Logback test utilities
 * while still exercising the interaction between {@code SaxEventRecorder}
 * and its {@code ContextAwareImpl}.
 */
public class SaxEventRecorderTest {

    /** Simple {@link Status} implementation that records the supplied data. */
    private static class TestStatus implements Status {
        private final int level;
        private final String message;
        private final Throwable throwable;

        TestStatus(int level, String message, Throwable throwable) {
            this.level = level;
            this.message = message;
            this.throwable = throwable;
        }

        @Override public int getLevel() { return level; }
        @Override public int getEffectiveLevel() { return level; }
        @Override public Object getOrigin() { return null; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public Long getDate() { return null; }
        @Override public long getTimestamp() { return 0L; }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) {}
        @Override public boolean remove(Status child) { return false; }
        @Override public java.util.Iterator<Status> iterator() { return java.util.Collections.emptyIterator(); }
    }

    /** Simple {@link StatusManager} that records added {@link Status} objects. */
    private static class TestStatusManager implements StatusManager {
        final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public void addInfo(String msg) { statuses.add(new TestStatus(Status.INFO, msg, null)); }
        @Override public void addInfo(String msg, Throwable ex) { statuses.add(new TestStatus(Status.INFO, msg, ex)); }
        @Override public void addWarn(String msg) { statuses.add(new TestStatus(Status.WARN, msg, null)); }
        @Override public void addWarn(String msg, Throwable ex) { statuses.add(new TestStatus(Status.WARN, msg, ex)); }
        @Override public void addError(String msg) { statuses.add(new TestStatus(Status.ERROR, msg, null)); }
        @Override public void addError(String msg, Throwable ex) { statuses.add(new TestStatus(Status.ERROR, msg, ex)); }
        @Override public void add(Status status, Throwable t) {}
        @Override public void add(Status status, Throwable t, boolean addOrigin) {}
        @Override public void addAll(List<Status> statusList) {}
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public void addOnConsoleListener(OnConsoleListener listener) {}
        @Override public void removeOnConsoleListener(OnConsoleListener listener) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public void addOnStatusChangeListener(OnStatusChangeListener listener) {}
        @Override public void removeOnStatusChangeListener(OnStatusChangeListener listener) {}
        @Override public void removeAllOnStatusChangeListeners() {}
        @Override public void addOnResetListener(OnResetListener listener) {}
        @Override public void removeOnResetListener(OnResetListener listener) {}
        @Override public void reset() {}
        @Override public boolean hasStatusListenerOnConsole() { return false; }
        @Override public boolean hasStatusListenerOnReset() { return false; }
    }

    /** Minimal {@link Context} implementation required by {@link ContextAwareImpl}. */
    private static class TestContext implements Context {
        private final TestStatusManager statusManager = new TestStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return java.util.Collections.emptyMap(); }
        @Override public String getName() { return "test"; }
        @Override public void setName(String name) {}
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

    /** Helper to read an {@link InputSource} into a {@link String}. */
    private static String readInputSource(InputSource source) throws Exception {
        try (Reader r = source.getCharacterStream() != null ?
                source.getCharacterStream() :
                new java.io.InputStreamReader(source.getByteStream())) {
            char[] buf = new char[1024];
            StringBuilder sb = new StringBuilder();
            int n;
            while ((n = r.read(buf)) != -1) {
                sb.append(buf, 0, n);
            }
            return sb.toString();
        }
    }

    @Test
    public void testResolveEntityReturnsWhitespaceAndLogsWarnings() throws Exception {
        TestContext context = new TestContext();
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        InputSource is = recorder.resolveEntity("publicId", "systemId");

        // The returned InputSource should contain exactly one space character.
        String content = readInputSource(is);
        assertEquals(" ", content);

        // Three warnings should have been added to the status manager.
        List<Status> warnings = context.getStatusManager().getCopyOfStatusList();
        assertEquals(3, warnings.size());
        assertTrue(warnings.get(0).getMessage().contains("Document Type Declaration"));
        assertTrue(warnings.get(1).getMessage().contains("disallowed to prevent"));
        assertTrue(warnings.get(2).getMessage().contains("returning contents of SYSTEM"));
        assertEquals(Status.WARN, warnings.get(0).getLevel());
    }

    @Test
    public void testRecordEventsParsesSimpleXml() throws Exception {
        TestContext context = new TestContext();
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        String xml = "<root><child>text</child></root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        recorder.recordEvents(is);

        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals(5, events.size());

        // 0: start root
        assertTrue(events.get(0) instanceof StartEvent);
        assertEquals("root", events.get(0).getLocalName());

        // 1: start child
        assertTrue(events.get(1) instanceof StartEvent);
        assertEquals("child", events.get(1).getLocalName());

        // 2: body event with "text"
        assertTrue(events.get(2) instanceof BodyEvent);
        // Use reflection to obtain the body string from BodyEvent
        java.lang.reflect.Field bodyField = events.get(2).getClass().getDeclaredField("body");
        bodyField.setAccessible(true);
        Object bodyObj = bodyField.get(events.get(2));
        String bodyStr = bodyObj instanceof StringBuilder ?
                ((StringBuilder) bodyObj).toString() :
                bodyObj.toString();
        assertEquals("text", bodyStr);

        // 3: end child
        assertTrue(events.get(3) instanceof EndEvent);
        assertEquals("child", events.get(3).getLocalName());

        // 4: end root
        assertTrue(events.get(4) instanceof EndEvent);
        assertEquals("root", events.get(4).getLocalName());

        // After parsing the elementPath must be empty.
        assertEquals(0, recorder.elementPath.size());
    }

    @Test
    public void testCharactersConcatenatesBodyEvent() throws Exception {
        TestContext context = new TestContext();
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        // First characters call – creates a BodyEvent
        recorder.characters(new char[] {'a', 'b'}, 0, 2);
        assertEquals(1, recorder.getSaxEventList().size());

        // Second characters call – should append to the same BodyEvent
        recorder.characters(new char[] {'c', 'd'}, 0, 2);
        assertEquals(1, recorder.getSaxEventList().size());

        SaxEvent last = recorder.getLastEvent();
        assertTrue(last instanceof BodyEvent);

        // Extract the concatenated body via reflection
        java.lang.reflect.Field bodyField = last.getClass().getDeclaredField("body");
        bodyField.setAccessible(true);
        Object bodyObj = bodyField.get(last);
        String bodyStr = bodyObj instanceof StringBuilder ?
                ((StringBuilder) bodyObj).toString() :
                bodyObj.toString();

        assertEquals("abcd", bodyStr);
    }

    @Test
    public void testIsSpaceOnly() {
        TestContext context = new TestContext();
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        assertTrue(recorder.isSpaceOnly("   "));
        assertTrue(recorder.isSpaceOnly("\n\t "));
        assertFalse(recorder.isSpaceOnly(" a "));
        assertFalse(recorder.isSpaceOnly("text"));
    }

    @Test
    public void testGetLastEventWhenEmpty() {
        TestContext context = new TestContext();
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        assertNull(recorder.getLastEvent());
    }

    @Test
    public void testGetTagNameFallsBackToQName() {
        TestContext context = new TestContext();
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        Attributes attrs = new AttributesImpl();

        // localName is empty, qName is "fallback"
        recorder.startElement("", "", "fallback", attrs);
        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals(1, events.size());
        SaxEvent ev = events.get(0);
        assertEquals("fallback", ev.getLocalName());
    }

    @Test
    public void testErrorFatalErrorAndWarningAddStatus() throws Exception {
        TestContext context = new TestContext();
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        SAXParseException spe = new SAXParseException("boom", null, null, 10, 20);
        recorder.error(spe);
        recorder.fatalError(spe);
        recorder.warning(spe);

        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        // Expect two error statuses (error + fatalError) and one warning.
        long errorCount = statuses.stream().filter(s -> s.getLevel() == Status.ERROR).count();
        long warnCount = statuses.stream().filter(s -> s.getLevel() == Status.WARN).count();

        assertEquals(2, errorCount);
        assertEquals(1, warnCount);

        // Verify that messages contain line/column information.
        assertTrue(statuses.get(0).getMessage().contains("line 10"));
        assertTrue(statuses.get(0).getMessage().contains("column 20"));
    }
}
