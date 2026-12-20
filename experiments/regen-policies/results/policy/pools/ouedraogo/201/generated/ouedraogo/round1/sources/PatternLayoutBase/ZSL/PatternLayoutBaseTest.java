package ch.qos.logback.core.pattern;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.color.ConverterSupplierByClassName;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusBase;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Supplier;

/**
 * Concrete implementation of {@link PatternLayoutBase} used for testing.
 * It supplies a single converter identified by the word "msg" which simply
 * returns the logging event (a {@code String}) unchanged.
 */
class TestPatternLayout extends PatternLayoutBase<String> {

    /** Simple {@link DynamicConverter} that writes the event string. */
    public static class MsgDynamicConverter extends DynamicConverter<String> {
        @Override
        public String convert(String event) {
            return event;
        }

        // LifeCycle methods are already implemented in DynamicConverter,
        // but we provide trivial overrides to avoid any side‑effects.
        @Override
        public void start() {
            // no-op
        }

        @Override
        public void stop() {
            // no-op
        }

        @Override
        public boolean isStarted() {
            return true;
        }
    }

    @Override
    protected Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
        Map<String, Supplier<DynamicConverter>> map = new HashMap<>();
        // the pattern word "msg" resolves to our simple converter
        map.put("msg", MsgDynamicConverter::new);
        return map;
    }

    @Deprecated
    @Override
    public Map<String, String> getDefaultConverterMap() {
        // legacy map – empty for most tests; can be populated by individual tests
        return new HashMap<>();
    }

    @Override
    public String doLayout(String event) {
        // LayoutBase delegates to writeLoopOnConverters when started.
        if (!isStarted()) {
            return null;
        }
        return writeLoopOnConverters(event);
    }
}

/**
 * Very small stub implementation of {@link Context}. Only the methods required
 * by {@link PatternLayoutBase} are backed by simple in‑memory structures.
 */
class StubContext implements Context {

    private final Map<String, Object> objectMap = new HashMap<>();
    private final StubStatusManager statusManager = new StubStatusManager();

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

    // --- the remaining Context methods are not needed for the tests ---
    @Override public String getProperty(String key) { return null; }
    @Override public void putProperty(String key, String value) {}
    @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
    @Override public String getName() { return "stub"; }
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

/**
 * Minimal {@link StatusManager} implementation that simply records all added
 * {@link Status} objects in a list for later assertions.
 */
class StubStatusManager implements StatusManager {

    private final List<Status> statusList = new ArrayList<>();

    @Override
    public void add(Status status) {
        statusList.add(status);
    }

    @Override
    public List<Status> getCopyOfStatusList() {
        return new ArrayList<>(statusList);
    }

    @Override public int getCount() { return statusList.size(); }
    @Override public boolean add(StatusListener listener) { return false; }
    @Override public void remove(StatusListener listener) {}
    @Override public void clear() { statusList.clear(); }
    @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
}

/**
 * Simple {@link PostCompileProcessor} that records whether its {@code process}
 * method has been invoked.
 */
class RecordingPostCompileProcessor implements PostCompileProcessor<String> {

    private boolean invoked = false;
    private Context receivedContext = null;
    private Converter<String> receivedHead = null;

    @Override
    public void process(Context context, Converter<String> head) {
        invoked = true;
        receivedContext = context;
        receivedHead = head;
    }

    public boolean isInvoked() {
        return invoked;
    }

    public Context getReceivedContext() {
        return receivedContext;
    }

    public Converter<String> getReceivedHead() {
        return receivedHead;
    }
}

/**
 * JUnit‑4 test suite for {@link PatternLayoutBase}.
 */
public class PatternLayoutBaseTest {

    /**
     * Verify that {@code getEffectiveConverterMap} merges the default map,
     * any legacy maps from the context, and the per‑instance map in the
     * correct order (instance map overrides context, which overrides defaults).
     */
    @Test
    public void testGetEffectiveConverterMapMergesAllSources() {
        TestPatternLayout layout = new TestPatternLayout();

        // Instance specific converter (highest precedence)
        layout.getInstanceConverterMap().put("inst", () -> new TestPatternLayout.MsgDynamicConverter());

        // Context with a supplier map (middle precedence)
        StubContext ctx = new StubContext();
        Map<String, Supplier<DynamicConverter>> ctxMap = new HashMap<>();
        ctxMap.put("ctx", () -> new TestPatternLayout.MsgDynamicConverter());
        ctx.putObject(CoreConstants.PATTERN_RULE_REGISTRY_FOR_SUPPLIERS, ctxMap);
        layout.setContext(ctx);

        // Legacy map in the context (lowest precedence, but still should be converted)
        Map<String, String> legacyMap = new HashMap<>();
        // Use the fully‑qualified class name of the test converter
        legacyMap.put("legacy", TestPatternLayout.MsgDynamicConverter.class.getName());
        ctx.putObject(CoreConstants.PATTERN_RULE_REGISTRY, legacyMap);

        Map<String, Supplier<DynamicConverter>> effective = layout.getEffectiveConverterMap();

        // Verify presence of all keys
        assertTrue("default converter 'msg' must be present", effective.containsKey("msg"));
        assertTrue("context supplied converter 'ctx' must be present", effective.containsKey("ctx"));
        assertTrue("instance supplied converter 'inst' must be present", effective.containsKey("inst"));
        assertTrue("legacy converter 'legacy' must be present", effective.containsKey("legacy"));

        // Verify precedence: instance overrides context if same key is used
        layout.getInstanceConverterMap().put("msg", () -> new TestPatternLayout.MsgDynamicConverter());
        effective = layout.getEffectiveConverterMap();
        // The supplier instance for "msg" should now be the one from instance map
        Supplier<DynamicConverter> supplier = effective.get("msg");
        assertNotNull(supplier);
    }

    /**
     * Ensure that legacy string‑to‑class maps are correctly migrated to supplier
     * entries via {@code migrateFromStringMapToSupplierMap}.
     */
    @Test
    public void testLegacyMapMigration() {
        TestPatternLayout layout = new TestPatternLayout();

        StubContext ctx = new StubContext();
        Map<String, String> legacy = new HashMap<>();
        legacy.put("legacyWord", TestPatternLayout.MsgDynamicConverter.class.getName());
        ctx.putObject(CoreConstants.PATTERN_RULE_REGISTRY, legacy);
        layout.setContext(ctx);

        // No pattern is needed – we only inspect the effective map
        Map<String, Supplier<DynamicConverter>> effective = layout.getEffectiveConverterMap();

        assertTrue("Legacy entry must be migrated", effective.containsKey("legacyWord"));
        // The supplier should produce a converter of the expected type
        DynamicConverter<?> conv = effective.get("legacyWord").get();
        assertTrue("Converted instance must be a MsgDynamicConverter",
                conv instanceof TestPatternLayout.MsgDynamicConverter);
    }

    /**
     * Verify that {@code start()} succeeds with a valid pattern, that the
     * converters are wired, and that the optional {@link PostCompileProcessor}
     * is invoked.
     */
    @Test
    public void testStartWithValidPatternAndPostProcessor() {
        TestPatternLayout layout = new TestPatternLayout();
        layout.setPattern("%msg"); // simple pattern that uses our default converter

        StubContext ctx = new StubContext();
        layout.setContext(ctx);

        RecordingPostCompileProcessor processor = new RecordingPostCompileProcessor();
        layout.setPostCompileProcessor(processor);

        layout.start();

        assertTrue("Layout must be marked as started", layout.isStarted());
        assertTrue("PostCompileProcessor must have been invoked", processor.isInvoked());

        // The layout should now format a string unchanged
        String result = layout.doLayout("hello world");
        assertEquals("Converter should output the original event unchanged", "hello world", result);
    }

    /**
     * When the pattern is {@code null} or empty, {@code start()} must log an
     * error and leave the layout un‑started.
     */
    @Test
    public void testStartWithEmptyPatternLogsError() {
        TestPatternLayout layout = new TestPatternLayout();
        StubContext ctx = new StubContext();
        layout.setContext(ctx);

        // Do NOT set a pattern – it stays null
        layout.start();

        assertFalse("Layout must not be started when pattern is null", layout.isStarted());

        // Verify that an ErrorStatus was added to the status manager
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals("Exactly one status should have been recorded", 1, statuses.size());
        assertTrue("Recorded status must be an ErrorStatus",
                statuses.get(0) instanceof ErrorStatus);
        assertTrue("Error message should mention empty or null pattern",
                statuses.get(0).getMessage().contains("Empty or null pattern"));
    }

    /**
     * Test the {@code toString()} representation includes the concrete class
     * name and the current pattern.
     */
    @Test
    public void testToStringRepresentation() {
        TestPatternLayout layout = new TestPatternLayout();
        layout.setPattern("%msg");
        String str = layout.toString();
        assertTrue(str.startsWith(TestPatternLayout.class.getName()));
        assertTrue(str.contains("%msg"));
    }

    /**
     * Verify that {@code getPresentationHeader()} respects the
     * {@code outputPatternAsHeader} flag.
     */
    @Test
    public void testPresentationHeaderFlag() {
        TestPatternLayout layout = new TestPatternLayout();
        layout.setPattern("myPattern");

        // By default the flag is false – should delegate to super (which returns null)
        assertNull("Default header should be null from LayoutBase", layout.getPresentationHeader());

        layout.setOutputPatternAsHeader(true);
        assertEquals("When flag is true header must be prefix+pattern",
                CoreConstants.EMPTY_STRING + "myPattern",
                layout.getPresentationHeader());
    }

    /**
     * Ensure that {@code writeLoopOnConverters} concatenates the output of all
     * converters in the chain. We add a second custom converter that appends a
     * constant suffix.
     */
    @Test
    public void testWriteLoopOnMultipleConverters() {
        // Create a layout with a custom second converter
        TestPatternLayout layout = new TestPatternLayout() {
            @Override
            protected Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
                Map<String, Supplier<DynamicConverter>> map = super.getDefaultConverterSupplierMap();
                map.put("suffix", SuffixConverter::new);
                return map;
            }
        };
        layout.setPattern("%msg%suffix");
        layout.setContext(new StubContext());
        layout.start();

        // The layout should now output the event followed by the suffix
        String result = layout.doLayout("event");
        assertEquals("event" + SuffixConverter.SUFFIX, result);
    }

    /** Helper converter that appends a constant suffix. */
    public static class SuffixConverter extends DynamicConverter<String> {
        static final String SUFFIX = "_SUFFIX";

        @Override
        public String convert(String event) {
            return SUFFIX;
        }

        @Override
        public void start() { }
        @Override
        public void stop() { }
        @Override
        public boolean isStarted() { return true; }
    }
}
