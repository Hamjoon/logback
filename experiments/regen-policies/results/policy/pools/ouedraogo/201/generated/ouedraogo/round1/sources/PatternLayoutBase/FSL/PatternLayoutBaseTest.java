package ch.qos.logback.core.pattern;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.pattern.color.ConverterSupplierByClassName;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Supplier;
import static org.junit.Assert.*;

public class PatternLayoutBaseTest {

    /**
     * Minimal {@link DynamicConverter} that simply returns the event string.
     */
    public static class EchoConverter extends DynamicConverter<String> {
        @Override
        public String convert(String event) {
            return event;
        }
    }

    /**
     * Simple {@link PostCompileProcessor} that records whether it has been invoked.
     */
    public static class RecordingProcessor implements PostCompileProcessor<String> {
        boolean invoked = false;
        Context contextSeen = null;
        Converter<String> headSeen = null;

        @Override
        public void process(Context context, Converter<String> head) {
            this.invoked = true;
            this.contextSeen = context;
            this.headSeen = head;
        }
    }

    /**
     * Very small {@link Context} implementation used only for the tests.
     */
    public static class SimpleContext implements Context {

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

        // -----------------------------------------------------------------
        // The remaining methods are not needed for the tests – they are
        // implemented with trivial behaviour just to satisfy the interface.
        // -----------------------------------------------------------------
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simpleContext"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /**
     * Very small {@link StatusManager} implementation that just records the
     * statuses that were added.
     */
    public static class SimpleStatusManager implements StatusManager {

        private final List<Status> statusList = new ArrayList<>();

        @Override
        public void add(Status status) {
            statusList.add(status);
        }

        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
        @Override public int getCount() { return statusList.size(); }
        @Override public boolean add(StatusListener listener) { return false; }
        @Override public void remove(StatusListener listener) {}
        @Override public void clear() { statusList.clear(); }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    /**
     * Concrete subclass of {@link PatternLayoutBase} used for the tests.
     */
    public static class TestPatternLayout extends PatternLayoutBase<String> {

        private final Map<String, Supplier<DynamicConverter>> defaultSuppliers = new HashMap<>();
        private final Map<String, String> legacyMap = new HashMap<>();

        public TestPatternLayout() {
            // default converter for %msg
            defaultSuppliers.put("msg", EchoConverter::new);
        }

        @Override
        protected Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
            return defaultSuppliers;
        }

        @Override
        @Deprecated
        public Map<String, String> getDefaultConverterMap() {
            return legacyMap;
        }
    }

    // -----------------------------------------------------------------
    // Helper methods
    // -----------------------------------------------------------------
    private static List<Status> getErrorStatuses(StatusManager sm) {
        List<Status> errors = new ArrayList<>();
        for (Status s : sm.getCopyOfStatusList()) {
            if (s instanceof ErrorStatus) {
                errors.add(s);
            }
        }
        return errors;
    }

    // -----------------------------------------------------------------
    // Test cases
    // -----------------------------------------------------------------

    @Test
    public void testEffectiveConverterMapMergesAllSources() {
        TestPatternLayout layout = new TestPatternLayout();

        // instance‑specific map
        layout.getInstanceConverterMap().put("inst", EchoConverter::new);

        // context‑supplied supplier map
        SimpleContext ctx = new SimpleContext();
        Map<String, Supplier<DynamicConverter>> ctxSuppliers = new HashMap<>();
        ctxSuppliers.put("ctx", EchoConverter::new);
        ctx.putObject(CoreConstants.PATTERN_RULE_REGISTRY_FOR_SUPPLIERS, ctxSuppliers);

        // legacy string map placed in context
        Map<String, String> legacyCtxMap = new HashMap<>();
        legacyCtxMap.put("legacyCtx", EchoConverter.class.getName());
        ctx.putObject(CoreConstants.PATTERN_RULE_REGISTRY, legacyCtxMap);

        // legacy string map in the deprecated default map
        layout.getDefaultConverterMap().put("legacyDef", EchoConverter.class.getName());

        layout.setContext(ctx);

        Map<String, Supplier<DynamicConverter>> effective = layout.getEffectiveConverterMap();

        // verify that all keys are present
        assertTrue(effective.containsKey("msg"));          // default
        assertTrue(effective.containsKey("inst"));         // instance
        assertTrue(effective.containsKey("ctx"));          // context supplier map
        assertTrue(effective.containsKey("legacyCtx"));    // migrated from context legacy map
        assertTrue(effective.containsKey("legacyDef"));    // migrated from default legacy map

        // the migrated entries must be instances of ConverterSupplierByClassName
        assertTrue(effective.get("legacyCtx") instanceof ConverterSupplierByClassName);
        assertTrue(effective.get("legacyDef") instanceof ConverterSupplierByClassName);
    }

    @Test
    public void testStartWithValidPatternInitialisesConverters() {
        TestPatternLayout layout = new TestPatternLayout();
        SimpleContext ctx = new SimpleContext();
        layout.setContext(ctx);
        layout.setPattern("%msg%msg"); // two %msg converters

        layout.start();

        assertTrue(layout.isStarted());

        // The head must be non‑null and the chain must contain at least two converters
        assertNotNull(layout.head);
        assertNotNull(layout.head.getNext());

        // Verify that writeLoopOnConverters concatenates the two converter outputs
        String result = layout.writeLoopOnConverters("XYZ");
        assertEquals("XYZXYZ", result);
    }

    @Test
    public void testStartWithEmptyPatternAddsErrorStatusAndDoesNotStart() {
        TestPatternLayout layout = new TestPatternLayout();
        SimpleContext ctx = new SimpleContext();
        layout.setContext(ctx);
        layout.setPattern(""); // empty pattern

        layout.start();

        assertFalse(layout.isStarted());

        List<Status> errors = getErrorStatuses(ctx.getStatusManager());
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).getMessage().contains("Empty or null pattern"));
    }

    @Test
    public void testStartWithInvalidPatternAddsErrorStatusViaStatusManager() {
        TestPatternLayout layout = new TestPatternLayout();
        SimpleContext ctx = new SimpleContext();
        layout.setContext(ctx);
        // an obviously malformed pattern that triggers a ScanException
        layout.setPattern("%(");

        layout.start();

        assertFalse(layout.isStarted());

        List<Status> errors = getErrorStatuses(ctx.getStatusManager());
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).getMessage().contains("Failed to parse pattern"));
    }

    @Test
    public void testPostCompileProcessorIsInvokedDuringStart() {
        TestPatternLayout layout = new TestPatternLayout();
        SimpleContext ctx = new SimpleContext();
        layout.setContext(ctx);
        layout.setPattern("%msg");

        RecordingProcessor processor = new RecordingProcessor();
        layout.setPostCompileProcessor(processor);

        layout.start();

        assertTrue(processor.invoked);
        assertSame(ctx, processor.contextSeen);
        assertNotNull(processor.headSeen);
    }

    @Test
    public void testWriteLoopOnConvertersUsesAllConvertersInChain() {
        TestPatternLayout layout = new TestPatternLayout();
        SimpleContext ctx = new SimpleContext();
        layout.setContext(ctx);
        // pattern with three %msg converters
        layout.setPattern("%msg%msg%msg");
        layout.start();

        String out = layout.writeLoopOnConverters("A");
        assertEquals("AAA", out);
    }

    @Test
    public void testToStringContainsClassNameAndPattern() {
        TestPatternLayout layout = new TestPatternLayout();
        layout.setPattern("myPattern");
        String s = layout.toString();
        assertTrue(s.startsWith(TestPatternLayout.class.getName()));
        assertTrue(s.endsWith("(\"myPattern\")"));
    }

    @Test
    public void testPresentationHeaderFlagControlsHeaderOutput() {
        TestPatternLayout layout = new TestPatternLayout();
        layout.setPattern("headerPattern");

        // default: flag is false → super implementation (null by default)
        assertNull(layout.getPresentationHeader());

        // enable flag
        layout.setOutputPatternAsHeader(true);
        assertEquals(layout.getPresentationHeaderPrefix() + "headerPattern", layout.getPresentationHeader());
    }

    @Test
    public void testGetInstanceConverterMapReturnsLiveMap() {
        TestPatternLayout layout = new TestPatternLayout();
        Map<String, Supplier<DynamicConverter>> map = layout.getInstanceConverterMap();
        assertSame(map, layout.getInstanceConverterMap());

        // modify the map and ensure the change is reflected in the effective map
        map.put("added", EchoConverter::new);
        layout.setPattern("%added");
        layout.start();
        assertNotNull(layout.head);
        assertEquals("test", layout.writeLoopOnConverters("test"));
    }
}
