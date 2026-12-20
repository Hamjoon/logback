package ch.qos.logback.core.pattern;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusBase;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.PostCompileProcessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

/**
 * Unit tests for {@link PatternLayoutBase}.
 * <p>
 * The tests use a concrete subclass {@link TestPatternLayout} that provides a
 * minimal default converter map and a simple {@link DummyConverter}. A tiny
 * {@link SimpleContext} implementation is supplied together with a very small
 * {@link SimpleStatusManager} that records the statuses added by the layout.
 * </p>
 */
public class PatternLayoutBaseTest {

    /** --------------------------------------------------------------------- *
     *  Helper classes used throughout the test suite.
     *  --------------------------------------------------------------------- */

    /** Simple {@link StatusManager} that records added statuses in a list. */
    static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override
        public void add(Status status) {
            statusList.add(status);
        }

        @Override
        public List<Status> getCopyOfStatusList() {
            return new ArrayList<>(statusList);
        }

        @Override
        public int getCount() {
            return statusList.size();
        }

        @Override
        public boolean add(StatusListener listener) {
            return false;
        }

        @Override
        public void remove(StatusListener listener) {
        }

        @Override
        public void clear() {
            statusList.clear();
        }

        @Override
        public List<StatusListener> getCopyOfStatusListenerList() {
            return Collections.emptyList();
        }
    }

    /** Minimal {@link Context} implementation required by the layout. */
    static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        @Override
        public Object getObject(String key) {
            return objectMap.get(key);
        }

        @Override
        public void putObject(String key, Object value) {
            objectMap.put(key, value);
        }

        // The remaining Context methods are not needed for the tests and return
        // harmless defaults.

        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Very small {@link Converter} that simply returns a fixed prefix plus the event. */
    public static class DummyConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return "DUMMY:" + event;
        }
    }

    /** Simple {@link PostCompileProcessor} that records whether it has been invoked. */
    static class TestPostProcessor implements PostCompileProcessor<Object> {
        boolean called = false;
        Context receivedContext = null;
        Converter<Object> receivedHead = null;

        @Override
        public void process(Context context, Converter<Object> head) {
            called = true;
            receivedContext = context;
            receivedHead = head;
        }
    }

    /** Concrete subclass of {@link PatternLayoutBase} used for testing. */
    static class TestPatternLayout extends PatternLayoutBase<Object> {
        @Override
        public Map<String, String> getDefaultConverterMap() {
            Map<String, String> map = new HashMap<>();
            // map the pattern word "d" to our DummyConverter
            map.put("d", DummyConverter.class.getName());
            // also add a key that will be overridden in tests
            map.put("override", "defaultOverride");
            return map;
        }
    }

    /** --------------------------------------------------------------------- *
     *  Test cases.
     *  --------------------------------------------------------------------- */

    @Test
    public void testEffectiveConverterMapMergesCorrectly() {
        TestPatternLayout layout = new TestPatternLayout();
        SimpleContext ctx = new SimpleContext();

        // context specific map (more specific than default)
        Map<String, String> ctxMap = new HashMap<>();
        ctxMap.put("c", "contextC");
        ctxMap.put("override", "contextOverride"); // should be overridden by instance map later
        ctx.putObject(CoreConstants.PATTERN_RULE_REGISTRY, ctxMap);

        // instance specific map (most specific)
        layout.getInstanceConverterMap().put("b", "instanceB");
        layout.getInstanceConverterMap().put("override", "instanceOverride");

        layout.setContext(ctx);

        Map<String, String> effective = layout.getEffectiveConverterMap();

        // default entry
        assertEquals("defaultOverride", effective.get("override")); // will be overwritten by instance later
        // after merging, instance map should win
        assertEquals("instanceOverride", effective.get("override"));
        // entries from each source must be present
        assertEquals("A", effective.getOrDefault("a", "A")); // default map doesn't contain "a", just sanity
        assertEquals("contextC", effective.get("c"));
        assertEquals("instanceB", effective.get("b"));
    }

    @Test
    public void testStartWithValidPatternInitializesHeadAndWrites() {
        TestPatternLayout layout = new TestPatternLayout();
        SimpleContext ctx = new SimpleContext();
        layout.setContext(ctx);
        layout.setPattern("%d"); // our dummy converter

        TestPostProcessor processor = new TestPostProcessor();
        layout.setPostCompileProcessor(processor);

        layout.start();

        assertTrue("Layout should be started", layout.isStarted());
        assertTrue("PostCompileProcessor must have been called", processor.called);
        assertSame("Context passed to processor must be the layout's context",
                ctx, processor.receivedContext);
        assertNotNull("Head converter must be set", layout.head);

        // Verify that writeLoopOnConverters produces the expected output
        String result = layout.writeLoopOnConverters("myEvent");
        assertEquals("DUMMY:myEvent", result);
    }

    @Test
    public void testStartWithEmptyPatternAddsError() {
        TestPatternLayout layout = new TestPatternLayout();
        SimpleContext ctx = new SimpleContext();
        layout.setContext(ctx);
        layout.setPattern(""); // empty pattern

        layout.start();

        assertFalse("Layout must not be started with empty pattern", layout.isStarted());
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statuses.size());
        assertTrue(statuses.get(0) instanceof ErrorStatus);
        assertTrue(statuses.get(0).getMessage().contains("Empty or null pattern"));
    }

    @Test
    public void testStartWithInvalidPatternAddsErrorStatus() {
        TestPatternLayout layout = new TestPatternLayout();
        SimpleContext ctx = new SimpleContext();
        layout.setContext(ctx);
        // "%(" is an incomplete composite conversion specifier and forces a ScanException
        layout.setPattern("%(");

        layout.start();

        assertFalse("Layout must not be started when parsing fails", layout.isStarted());
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statuses.size());
        assertTrue(statuses.get(0) instanceof ErrorStatus);
        assertTrue(statuses.get(0).getMessage().contains("Failed to parse pattern"));
    }

    @Test
    public void testPresentationHeaderFlag() {
        TestPatternLayout layout = new TestPatternLayout();
        SimpleContext ctx = new SimpleContext();
        layout.setContext(ctx);
        layout.setPattern("myPattern");

        // default: flag is false, should delegate to super (which returns null)
        assertNull("Default presentation header should be null", layout.getPresentationHeader());

        // enable flag
        layout.setOutputPatternAsHeader(true);
        assertEquals("myPattern", layout.getPresentationHeader());

        // disable again
        layout.setOutputPatternAsHeader(false);
        assertNull("Header should revert to super implementation (null)", layout.getPresentationHeader());
    }

    @Test
    public void testToStringIncludesPattern() {
        TestPatternLayout layout = new TestPatternLayout();
        layout.setPattern("abc");
        String s = layout.toString();
        assertTrue(s.contains(TestPatternLayout.class.getName()));
        assertTrue(s.contains("\"abc\""));
    }

    @Test
    public void testSetAndInvokePostCompileProcessor() {
        TestPatternLayout layout = new TestPatternLayout();
        SimpleContext ctx = new SimpleContext();
        layout.setContext(ctx);
        layout.setPattern("%d");

        TestPostProcessor processor = new TestPostProcessor();
        layout.setPostCompileProcessor(processor);
        layout.start();

        assertTrue("Processor should have been invoked during start()", processor.called);
        assertSame("Processor should receive the same context", ctx, processor.receivedContext);
        assertNotNull("Processor should receive the head converter", processor.receivedHead);
    }

    @Test
    public void testGetInstanceConverterMapReturnsLiveMap() {
        TestPatternLayout layout = new TestPatternLayout();
        Map<String, String> map = layout.getInstanceConverterMap();
        map.put("newKey", "newValue");
        assertEquals("newValue", layout.getInstanceConverterMap().get("newKey"));
    }
}
