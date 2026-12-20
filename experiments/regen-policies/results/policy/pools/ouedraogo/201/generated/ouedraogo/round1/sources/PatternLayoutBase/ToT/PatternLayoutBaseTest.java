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
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class PatternLayoutBaseTest {

    /** -----------------------------------------------------------------------
     *  Minimal test‑double for {@link Context}.  Only the methods required by
     *  {@code PatternLayoutBase} are implemented.
     * ----------------------------------------------------------------------- */
    static class TestContext implements Context {

        private final Map<String, Object> objects = new HashMap<>();
        private final TestStatusManager statusManager = new TestStatusManager();

        @Override public StatusManager getStatusManager() {
            return statusManager;
        }

        @Override public Object getObject(String key) {
            return objects.get(key);
        }

        @Override public void putObject(String key, Object value) {
            objects.put(key, value);
        }

        // --------------------------------------------------------------------
        // The remaining methods are not needed for the tests – they return
        // harmless defaults.
        // --------------------------------------------------------------------
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "testContext"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** -----------------------------------------------------------------------
     *  Simple {@link StatusManager} implementation that records the added
     *  {@link Status} objects in a list.
     * ----------------------------------------------------------------------- */
    static class TestStatusManager implements StatusManager {

        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) {
            statuses.add(status);
        }

        List<Status> getStatuses() {
            return statuses;
        }

        // --------------------------------------------------------------------
        // Unused methods – return harmless defaults.
        // --------------------------------------------------------------------
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public int getCount() { return statuses.size(); }
        @Override public boolean add(StatusListener listener) { return false; }
        @Override public void remove(StatusListener listener) {}
        @Override public void clear() { statuses.clear(); }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    /** -----------------------------------------------------------------------
     *  A tiny {@link DynamicConverter} that simply returns a fixed string.
     * ----------------------------------------------------------------------- */
    static class TestDynamicConverter extends DynamicConverter<String> {

        private final String payload;

        TestDynamicConverter(String payload) {
            this.payload = payload;
        }

        @Override
        public String convert(String event) {
            return payload;
        }
    }

    /** -----------------------------------------------------------------------
     *  Concrete subclass of {@link PatternLayoutBase} used for the tests.
     * ----------------------------------------------------------------------- */
    static class TestPatternLayout extends PatternLayoutBase<String> {

        // --------------------------------------------------------------------
        // The default map contains a single entry "def".
        // --------------------------------------------------------------------
        @Override
        protected Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
            Map<String, Supplier<DynamicConverter>> map = new HashMap<>();
            map.put("def", () -> new TestDynamicConverter("D"));
            return map;
        }

        // --------------------------------------------------------------------
        // Legacy map – empty for most tests, but can be filled by a test.
        // --------------------------------------------------------------------
        @Override
        @Deprecated
        public Map<String, String> getDefaultConverterMap() {
            return Collections.emptyMap();
        }

        // Expose the protected prefix for verification.
        @Override
        protected String getPresentationHeaderPrefix() {
            return "PREFIX-";
        }
    }

    /** -----------------------------------------------------------------------
     *  Helper that creates a supplier returning a {@link TestDynamicConverter}
     *  with the supplied identifier.
     * ----------------------------------------------------------------------- */
    private Supplier<DynamicConverter> supplierFor(String id) {
        return () -> new TestDynamicConverter(id);
    }

    @Test
    public void testEffectiveConverterMapMergesAllSources() {
        // ----- set‑up ---------------------------------------------------------
        TestPatternLayout layout = new TestPatternLayout();
        TestContext ctx = new TestContext();

        // 1. context‑specific supplier map (most specific)
        Map<String, Supplier<DynamicConverter>> ctxSuppliers = new HashMap<>();
        ctxSuppliers.put("ctx", supplierFor("C"));
        ctx.putObject(CoreConstants.PATTERN_RULE_REGISTRY_FOR_SUPPLIERS, ctxSuppliers);

        // 2. legacy string‑based map in the context
        Map<String, String> legacyStringMap = new HashMap<>();
        legacyStringMap.put("legacy", TestDynamicConverter.class.getName());
        ctx.putObject(CoreConstants.PATTERN_RULE_REGISTRY, legacyStringMap);

        // 3. instance‑specific map (overrides everything else)
        layout.getInstanceConverterMap().put("inst", supplierFor("I"));

        // 4. default map is provided by TestPatternLayout ("def")
        layout.setContext(ctx);

        // ----- exercise -------------------------------------------------------
        Map<String, Supplier<DynamicConverter>> effective = layout.getEffectiveConverterMap();

        // ----- verify ---------------------------------------------------------
        // Expected keys: default, legacy, context, instance
        assertTrue(effective.containsKey("def"));
        assertTrue(effective.containsKey("legacy"));
        assertTrue(effective.containsKey("ctx"));
        assertTrue(effective.containsKey("inst"));

        // Verify that each supplier creates a converter that returns the expected payload
        assertEquals("D", effective.get("def").get().convert(null));
        assertEquals(TestDynamicConverter.class.getName(),
                     effective.get("legacy").get().getClass().getName()); // legacy uses reflection‑based supplier
        assertEquals("C", effective.get("ctx").get().convert(null));
        assertEquals("I", effective.get("inst").get().convert(null));
    }

    @Test
    public void testStartWithEmptyPatternAddsErrorStatus() {
        TestPatternLayout layout = new TestPatternLayout();
        TestContext ctx = new TestContext();
        layout.setContext(ctx);

        // pattern is left null (default) → should trigger error handling
        layout.start();

        // The layout must not be marked as started
        assertFalse(layout.isStarted());

        // The status manager should contain exactly one ErrorStatus with the expected message
        List<Status> statuses = ((TestStatusManager) ctx.getStatusManager()).getStatuses();
        assertEquals(1, statuses.size());
        assertTrue(statuses.get(0) instanceof ErrorStatus);
        assertEquals("Empty or null pattern.", statuses.get(0).getMessage());
    }

    @Test
    public void testWriteLoopOnConverters() {
        TestPatternLayout layout = new TestPatternLayout();

        // Build a chain: first converter returns "A", second returns "B"
        TestDynamicConverter first = new TestDynamicConverter("A");
        TestDynamicConverter second = new TestDynamicConverter("B");
        first.setNext(second);   // Converter.setNext is final, but accessible via inheritance
        layout.head = first;      // head field is package‑private, test class is in same package

        String result = layout.writeLoopOnConverters("ignoredEvent");
        assertEquals("AB", result);
    }

    @Test
    public void testToStringReflectsPattern() {
        TestPatternLayout layout = new TestPatternLayout();
        layout.setPattern("myPattern");

        String expected = layout.getClass().getName() + "(\"myPattern\")";
        assertEquals(expected, layout.toString());
    }

    @Test
    public void testPresentationHeaderUsesPatternWhenFlagIsSet() {
        TestPatternLayout layout = new TestPatternLayout();
        layout.setPattern("headerPattern");

        // default: flag is false → should delegate to LayoutBase (which returns null)
        assertNull(layout.getPresentationHeader());

        // enable the flag
        layout.setOutputPatternAsHeader(true);
        assertEquals("PREFIX-" + "headerPattern", layout.getPresentationHeader());
    }
}
