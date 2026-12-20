package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.StatusBase;
import org.junit.Before;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class PatternLayoutBaseTest {

    /** Simple in‑memory {@link Context} implementation used only for the tests. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objects = new HashMap<>();
        private final Map<String, String> properties = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** Very small {@link StatusManager} that only records added statuses. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> list = new ArrayList<>();

        @Override public void add(Status status) { list.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(list); }
        @Override public int getCount() { return list.size(); }
        @Override public boolean add(ch.qos.logback.core.status.StatusListener listener) { return false; }
        @Override public void remove(ch.qos.logback.core.status.StatusListener listener) {}
        @Override public void clear() { list.clear(); }
        @Override public List<ch.qos.logback.core.status.StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    /** Converter used in the tests – simply writes the event's {@code toString()} value. */
    public static class TestMessageConverter extends Converter<Object> {
        @Override public String convert(Object event) { return event == null ? "null" : event.toString(); }
    }

    /**
     * Minimal concrete subclass of {@link PatternLayoutBase} that supplies a default
     * converter map containing the {@code msg} word.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {
        @Override public Map<String, String> getDefaultConverterMap() {
            Map<String, String> map = new HashMap<>();
            map.put("msg", TestMessageConverter.class.getName());
            return map;
        }

        /** Expose the protected {@code setContextForConverters} for testing. */
        public void exposeSetContextForConverters() {
            super.setContextForConverters(this.head);
        }
    }

    /** Simple {@link PostCompileProcessor} that records whether it was invoked. */
    private static class RecordingPostCompileProcessor implements PostCompileProcessor<Object> {
        boolean called = false;
        Context receivedContext = null;
        Converter<Object> receivedHead = null;

        @Override public void process(Context context, Converter<Object> head) {
            called = true;
            receivedContext = context;
            receivedHead = head;
        }
    }

    private SimpleContext context;
    private TestPatternLayout layout;

    @Before
    public void setUp() {
        context = new SimpleContext();
        layout = new TestPatternLayout();
        layout.setContext(context);
    }

    @Test
    public void testGetEffectiveConverterMap_mergesMapsWithCorrectPrecedence() {
        // default map contains "msg"
        // add a context‑level map that overrides "msg" and adds "ctx"
        Map<String, String> ctxMap = new HashMap<>();
        ctxMap.put("msg", TestMessageConverter.class.getName()); // same entry – should stay
        ctxMap.put("ctx", "some.ContextConverter");
        context.putObject(CoreConstants.PATTERN_RULE_REGISTRY, ctxMap);

        // instance map overrides "msg" and adds "inst"
        layout.getInstanceConverterMap().put("msg", TestMessageConverter.class.getName());
        layout.getInstanceConverterMap().put("inst", "some.InstanceConverter");

        Map<String, String> effective = layout.getEffectiveConverterMap();

        // verify that all three keys are present
        assertEquals(3, effective.size());
        assertTrue(effective.containsKey("msg"));
        assertTrue(effective.containsKey("ctx"));
        assertTrue(effective.containsKey("inst"));

        // instance map should win if there were a conflict
        assertEquals("some.InstanceConverter", effective.get("inst"));
        assertEquals(TestMessageConverter.class.getName(), effective.get("msg"));
        assertEquals("some.ContextConverter", effective.get("ctx"));
    }

    @Test
    public void testStart_parsesPatternAndInitialisesHead() {
        layout.setPattern("%msg");
        layout.start();

        assertTrue("layout should be started", layout.isStarted());
        assertNotNull("head converter must be created", layout.head);

        // writeLoopOnConverters should return the string representation of the event
        String result = layout.writeLoopOnConverters("HelloWorld");
        assertEquals("HelloWorld", result);
    }

    @Test
    public void testWriteLoopOnConverters_multipleConverters() {
        // pattern with two consecutive %msg converters
        layout.setPattern("%msg%msg");
        layout.start();

        String result = layout.writeLoopOnConverters("AB");
        // each converter writes the event, so we expect it twice
        assertEquals("ABAB", result);
    }

    @Test
    public void testStart_withEmptyPattern_addsErrorStatus() {
        layout.setPattern("");
        layout.start();

        assertFalse("layout must not be started", layout.isStarted());

        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statuses.size());
        assertTrue(statuses.get(0) instanceof ErrorStatus);
        assertEquals("Empty or null pattern.", statuses.get(0).getMessage());
    }

    @Test
    public void testStart_withInvalidPattern_addsErrorStatus() {
        // an unmatched '(' triggers a ScanException in the parser
        layout.setPattern("%(");
        layout.start();

        assertFalse("layout must not be started", layout.isStarted());

        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statuses.size());
        assertTrue(statuses.get(0) instanceof ErrorStatus);
        assertTrue(statuses.get(0).getMessage().contains("Failed to parse pattern"));
    }

    @Test
    public void testSetPostCompileProcessor_isInvokedDuringStart() {
        RecordingPostCompileProcessor processor = new RecordingPostCompileProcessor();
        layout.setPostCompileProcessor(processor);
        layout.setPattern("%msg");
        layout.start();

        assertTrue("processor should have been called", processor.called);
        assertSame("processor must receive the same context", context, processor.receivedContext);
        assertNotNull("processor must receive the head converter", processor.receivedHead);
    }

    @Test
    public void testGetPresentationHeader_respectsOutputPatternAsHeaderFlag() {
        layout.setPattern("myPattern");
        // default: flag is false – super implementation returns null (LayoutBase default)
        assertNull(layout.getPresentationHeader());

        layout.setOutputPatternAsHeader(true);
        assertEquals("myPattern", layout.getPresentationHeader());

        // ensure the prefix from getPresentationHeaderPrefix (empty string) is honoured
        layout.setOutputPatternAsHeader(false);
        assertNull(layout.getPresentationHeader());
    }

    @Test
    public void testToString_containsClassNameAndPattern() {
        layout.setPattern("xyz");
        String s = layout.toString();
        assertTrue(s.contains(PatternLayoutBaseTest.TestPatternLayout.class.getName()));
        assertTrue(s.contains("\"xyz\""));
    }

    @Test
    public void testIsAndSetOutputPatternAsHeader() {
        assertFalse(layout.isOutputPatternAsHeader());
        layout.setOutputPatternAsHeader(true);
        assertTrue(layout.isOutputPatternAsHeader());
        layout.setOutputPatternAsHeader(false);
        assertFalse(layout.isOutputPatternAsHeader());
    }

    @Test
    public void testGetAndSetPattern() {
        assertNull(layout.getPattern());
        layout.setPattern("somePattern");
        assertEquals("somePattern", layout.getPattern());
    }

    @Test
    public void testGetInstanceConverterMap_returnsLiveMap() {
        Map<String, String> map = layout.getInstanceConverterMap();
        assertNotNull(map);
        map.put("newKey", "newValue");
        assertEquals("newValue", layout.getInstanceConverterMap().get("newKey"));
    }
}
