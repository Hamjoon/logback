package ch.qos.logback.core.pattern;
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
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.PostCompileProcessor;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Unit tests for {@link PatternLayoutBase}.
 *
 * The tests avoid using any external Logback implementation classes – only the
 * public API that is declared in the problem statement is used.  Simple test
 * implementations of {@link Context}, {@link StatusManager}, and
 * {@link Converter} are provided inside the test class.
 */
public class PatternLayoutBaseTest {

    /* -------------------------------------------------------------
     * Simple test implementations of the Logback interfaces
     * ------------------------------------------------------------- */

    /** Minimal {@link StatusManager} that records added statuses. */
    static class SimpleStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public int getCount() { return statuses.size(); }
        @Override public boolean add(StatusListener listener) { return false; }
        @Override public void remove(StatusListener listener) {}
        @Override public void clear() { statuses.clear(); }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    /** Minimal {@link Context} implementation required for the tests. */
    static class SimpleContext implements Context {
        private final Map<String, Object> objects = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "SimpleContext"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Simple {@link Converter} that appends a predefined string. */
    static class FixedStringConverter extends Converter<String> {
        private final String toAppend;
        private Converter<String> next;

        FixedStringConverter(String toAppend) {
            this.toAppend = toAppend;
        }

        @Override public String convert(String event) { return toAppend; }

        @Override public void write(StringBuilder buf, String event) {
            buf.append(toAppend);
        }

        @Override public void setNext(Converter<String> next) { this.next = next; }
        @Override public Converter<String> getNext() { return next; }
    }

    /** Concrete subclass of {@link PatternLayoutBase} providing a default map. */
    static class TestPatternLayout extends PatternLayoutBase<String> {
        private final Map<String, String> defaultMap;

        TestPatternLayout(Map<String, String> defaultMap) {
            this.defaultMap = defaultMap != null ? defaultMap : Collections.emptyMap();
        }

        @Override
        public Map<String, String> getDefaultConverterMap() {
            return defaultMap;
        }

        /** Helper to inject a head converter for write‑loop tests. */
        void setHead(Converter<String> head) {
            this.head = head;
        }

        /** Expose the protected post‑compile processor field for assertions. */
        PostCompileProcessor<String> getPostCompileProcessor() {
            return this.postCompileProcessor;
        }
    }

    /** Dummy {@link PostCompileProcessor} that records whether it was invoked. */
    static class RecordingPostCompileProcessor implements PostCompileProcessor<String> {
        boolean called = false;
        Context receivedContext = null;
        Converter<String> receivedHead = null;

        @Override
        public void process(Context context, Converter<String> head) {
            called = true;
            receivedContext = context;
            receivedHead = head;
        }
    }

    /* -------------------------------------------------------------
     * Tests
     * ------------------------------------------------------------- */

    @Test
    public void testSetAndGetPattern_andToString() {
        TestPatternLayout layout = new TestPatternLayout(null);
        layout.setPattern("%msg%n");
        assertEquals("%msg%n", layout.getPattern());
        assertEquals("ch.qos.logback.core.pattern.TestPatternLayout(\"%msg%n\")", layout.toString());
    }

    @Test
    public void testInstanceConverterMap_isMutableAndAffectsEffectiveMap() {
        TestPatternLayout layout = new TestPatternLayout(null);
        Map<String, String> instanceMap = layout.getInstanceConverterMap();
        assertTrue(instanceMap.isEmpty());

        instanceMap.put("foo", "FooConverter");
        assertEquals("FooConverter", layout.getEffectiveConverterMap().get("foo"));
    }

    @Test
    public void testEffectiveConverterMapMergesDefaultContextAndInstanceMaps() {
        // default map
        Map<String, String> defaultMap = new HashMap<>();
        defaultMap.put("a", "DefaultA");
        defaultMap.put("b", "DefaultB");

        // context map (more specific)
        Map<String, String> contextMap = new HashMap<>();
        contextMap.put("b", "ContextB");
        contextMap.put("c", "ContextC");

        // instance map (most specific)
        Map<String, String> instanceMap = new HashMap<>();
        instanceMap.put("c", "InstanceC");
        instanceMap.put("d", "InstanceD");

        // Setup layout with default map
        TestPatternLayout layout = new TestPatternLayout(defaultMap);
        // put context map into the SimpleContext
        SimpleContext ctx = new SimpleContext();
        ctx.putObject(CoreConstants.PATTERN_RULE_REGISTRY, contextMap);
        layout.setContext(ctx);
        // populate instance map
        layout.getInstanceConverterMap().putAll(instanceMap);

        Map<String, String> effective = layout.getEffectiveConverterMap();

        // Verify precedence: instance > context > default
        assertEquals("DefaultA", effective.get("a"));
        assertEquals("ContextB", effective.get("b"));
        assertEquals("InstanceC", effective.get("c"));
        assertEquals("InstanceD", effective.get("d"));
        // No extra keys
        assertEquals(4, effective.size());
    }

    @Test
    public void testOutputPatternAsHeaderFlagControlsPresentationHeader() {
        TestPatternLayout layout = new TestPatternLayout(null);
        layout.setPattern("myPattern");

        // When flag is false, we should get the superclass header (null by default)
        layout.setOutputPatternAsHeader(false);
        assertNull(layout.getPresentationHeader());

        // When flag is true, the pattern should be returned (prefix is empty string)
        layout.setOutputPatternAsHeader(true);
        assertEquals(layout.getPattern(), layout.getPresentationHeader());
    }

    @Test
    public void testWriteLoopOnConvertersTraversesChain() {
        TestPatternLayout layout = new TestPatternLayout(null);
        FixedStringConverter c1 = new FixedStringConverter("A");
        FixedStringConverter c2 = new FixedStringConverter("B");
        c1.setNext(c2);
        layout.setHead(c1);

        String result = layout.writeLoopOnConverters("ignoredEvent");
        assertEquals("AB", result);
    }

    @Test
    public void testSetPostCompileProcessorStoresProcessor() {
        TestPatternLayout layout = new TestPatternLayout(null);
        RecordingPostCompileProcessor processor = new RecordingPostCompileProcessor();
        layout.setPostCompileProcessor(processor);
        assertSame(processor, layout.getPostCompileProcessor());
    }

    @Test
    public void testStartWithNullPatternAddsErrorStatus() {
        TestPatternLayout layout = new TestPatternLayout(null);
        SimpleContext ctx = new SimpleContext();
        layout.setContext(ctx);
        layout.setPattern(null); // explicit null

        layout.start();

        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statuses.size());
        assertTrue(statuses.get(0) instanceof ErrorStatus);
        assertEquals("Empty or null pattern.", statuses.get(0).getMessage());
    }

    @Test
    public void testStartWithEmptyPatternAddsErrorStatus() {
        TestPatternLayout layout = new TestPatternLayout(null);
        SimpleContext ctx = new SimpleContext();
        layout.setContext(ctx);
        layout.setPattern(""); // empty string

        layout.start();

        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statuses.size());
        assertTrue(statuses.get(0) instanceof ErrorStatus);
        assertEquals("Empty or null pattern.", statuses.get(0).getMessage());
    }

    @Test
    public void testGetEffectiveConverterMapWhenContextIsNull() {
        // default map only
        Map<String, String> defaultMap = new HashMap<>();
        defaultMap.put("x", "DefaultX");
        TestPatternLayout layout = new TestPatternLayout(defaultMap);
        // No context set
        layout.getInstanceConverterMap().put("y", "InstanceY");

        Map<String, String> effective = layout.getEffectiveConverterMap();
        assertEquals("DefaultX", effective.get("x"));
        assertEquals("InstanceY", effective.get("y"));
        assertEquals(2, effective.size());
    }

    @Test
    public void testGetPresentationHeaderPrefixReturnsEmptyString() {
        TestPatternLayout layout = new TestPatternLayout(null);
        assertEquals(CoreConstants.EMPTY_STRING, layout.getPresentationHeaderPrefix());
    }
}
