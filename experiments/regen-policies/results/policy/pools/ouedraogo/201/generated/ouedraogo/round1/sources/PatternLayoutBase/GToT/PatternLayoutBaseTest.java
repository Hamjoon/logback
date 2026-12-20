package ch.qos.logback.core.pattern;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.pattern.color.ConverterSupplierByClassName;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import org.junit.Before;

import java.util.*;
import java.util.concurrent.*;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PatternLayoutBaseTest {

    /** Simple in‑memory Context implementation used only for the tests. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "testContext"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}

        /** Very small StatusManager that only records added Status objects. */
        private static class SimpleStatusManager implements StatusManager {
            private final List<Status> statuses = new ArrayList<>();

            @Override public void add(Status status) { statuses.add(status); }
            @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
            @Override public int getCount() { return statuses.size(); }
            @Override public boolean add(StatusListener listener) { return false; }
            @Override public void remove(StatusListener listener) {}
            @Override public void clear() { statuses.clear(); }
            @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
        }
    }

    /** Minimal DynamicConverter that simply returns the event string. */
    private static class EchoDynamicConverter extends DynamicConverter<String> {
        @Override public String convert(String event) { return event; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
    }

    /** Concrete subclass of PatternLayoutBase used for all tests. */
    private static class TestPatternLayout extends PatternLayoutBase<String> {

        private final Map<String, Supplier<DynamicConverter>> defaultSuppliers = new HashMap<>();

        TestPatternLayout() {
            // default conversion word "msg" maps to EchoDynamicConverter
            defaultSuppliers.put("msg", EchoDynamicConverter::new);
        }

        @Override
        protected Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
            return defaultSuppliers;
        }

        @Override
        @Deprecated
        public Map<String, String> getDefaultConverterMap() {
            // empty legacy map – individual tests can populate it via the context
            return Collections.emptyMap();
        }

        /** Expose the protected writeLoopOnConverters for testing. */
        String write(String event) {
            return writeLoopOnConverters(event);
        }

        /** Expose the protected setContextForConverters for testing. */
        void invokeSetContextForConverters() {
            setContextForConverters(head);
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

    /** -----------------------------------------------------------------------
     *  1.  getEffectiveConverterMap – basic merging behaviour
     *  ----------------------------------------------------------------------- */
    @Test
    public void testGetEffectiveConverterMap_MergesAllSources() {
        // add a context‑level supplier
        Map<String, Supplier<DynamicConverter>> ctxMap = new HashMap<>();
        ctxMap.put("ctx", () -> new EchoDynamicConverter());
        context.putObject(CoreConstants.PATTERN_RULE_REGISTRY_FOR_SUPPLIERS, ctxMap);

        // add an instance‑level entry
        layout.getInstanceConverterMap().put("inst", () -> new EchoDynamicConverter());

        Map<String, Supplier<DynamicConverter>> effective = layout.getEffectiveConverterMap();

        // default, context and instance entries must be present
        assertTrue(effective.containsKey("msg"));
        assertTrue(effective.containsKey("ctx"));
        assertTrue(effective.containsKey("inst"));
    }

    /** -----------------------------------------------------------------------
     *  2.  start – normal pattern compilation and conversion
     *  ----------------------------------------------------------------------- */
    @Test
    public void testStart_ValidPatternProducesExpectedOutput() {
        layout.setPattern("%msg");
        layout.start();

        // after start the head should be non‑null and conversion works
        String result = layout.write("hello");
        assertEquals("hello", result);
    }

    /** -----------------------------------------------------------------------
     *  3.  start – null pattern should register an error and not throw
     *  ----------------------------------------------------------------------- */
    @Test
    public void testStart_NullPatternAddsErrorStatus() {
        layout.setPattern(null);
        layout.start();

        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        assertThat(statuses, hasItem(hasProperty("message", containsString("Empty or null pattern"))));
    }

    /** -----------------------------------------------------------------------
     *  4.  start – empty pattern behaves like null pattern
     *  ----------------------------------------------------------------------- */
    @Test
    public void testStart_EmptyPatternAddsErrorStatus() {
        layout.setPattern("");
        layout.start();

        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        assertThat(statuses, hasItem(hasProperty("message", containsString("Empty or null pattern"))));
    }

    /** -----------------------------------------------------------------------
     *  5.  start – malformed pattern triggers ScanException handling
     *  ----------------------------------------------------------------------- */
    @Test
    public void testStart_MalformedPatternAddsErrorStatus() {
        // an unterminated conversion specifier causes a ScanException
        layout.setPattern("%(");
        layout.start();

        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        assertTrue(statuses.stream().anyMatch(s -> s instanceof ErrorStatus &&
                ((ErrorStatus) s).getMessage().contains("Failed to parse pattern")));
    }

    /** -----------------------------------------------------------------------
     *  6.  Legacy map handling – String‑to‑className conversion
     *  ----------------------------------------------------------------------- */
    @Test
    public void testLegacyConverterMap_IsMigratedAndWorks() {
        // put a legacy map entry in the context
        Map<String, String> legacyMap = new HashMap<>();
        legacyMap.put("legacy", EchoDynamicConverter.class.getName());
        context.putObject(CoreConstants.PATTERN_RULE_REGISTRY, legacyMap);

        layout.setPattern("%legacy");
        layout.start();

        // the legacy word should be resolved and produce the event string
        String result = layout.write("legacy-test");
        assertEquals("legacy-test", result);
    }

    /** -----------------------------------------------------------------------
     *  7.  Instance converter map overrides defaults
     *  ----------------------------------------------------------------------- */
    @Test
    public void testInstanceConverterOverridesDefault() {
        // instance map provides a converter that returns a constant string
        layout.getInstanceConverterMap().put("msg",
                () -> new DynamicConverter<String>() {
                    @Override public String convert(String event) { return "override"; }
                    @Override public void start() {}
                    @Override public void stop() {}
                    @Override public boolean isStarted() { return true; }
                });

        layout.setPattern("%msg");
        layout.start();

        String result = layout.write("any");
        assertEquals("override", result);
    }

    /** -----------------------------------------------------------------------
     *  8.  setPostCompileProcessor – processor is invoked
     *  ----------------------------------------------------------------------- */
    @Test
    public void testSetPostCompileProcessor_IsInvokedDuringStart() {
        final List<String> called = new ArrayList<>();
        PostCompileProcessor<String> processor = (ctx, head) -> called.add("processed");
        layout.setPostCompileProcessor(processor);
        layout.setPattern("%msg");
        layout.start();

        assertEquals(Collections.singletonList("processed"), called);
    }

    /** -----------------------------------------------------------------------
     *  9.  setContextForConverters – ensures no exception when invoked manually
     *  ----------------------------------------------------------------------- */
    @Test
    public void testSetContextForConverters_DoesNotThrow() {
        layout.setPattern("%msg");
        layout.start(); // creates head
        // manually invoke the protected method via our subclass helper
        layout.invokeSetContextForConverters();
        // no exception means success – we also verify that the context is still set
        assertSame(context, layout.getContext());
    }

    /** -----------------------------------------------------------------------
     * 10.  getPattern / setPattern round‑trip
     *  ----------------------------------------------------------------------- */
    @Test
    public void testGetSetPattern() {
        layout.setPattern("%msg");
        assertEquals("%msg", layout.getPattern());
    }

    /** -----------------------------------------------------------------------
     * 11.  toString includes class name and pattern
     *  ----------------------------------------------------------------------- */
    @Test
    public void testToString_IncludesPattern() {
        layout.setPattern("%msg");
        String s = layout.toString();
        assertTrue(s.contains(TestPatternLayout.class.getName()));
        assertTrue(s.contains("%msg"));
    }

    /** -----------------------------------------------------------------------
     * 12.  getInstanceConverterMap returns mutable map
     *  ----------------------------------------------------------------------- */
    @Test
    public void testGetInstanceConverterMap_IsMutable() {
        Map<String, Supplier<DynamicConverter>> map = layout.getInstanceConverterMap();
        assertNotNull(map);
        map.put("new", EchoDynamicConverter::new);
        assertTrue(layout.getEffectiveConverterMap().containsKey("new"));
    }

    /** -----------------------------------------------------------------------
     * 13.  getPresentationHeaderPrefix – default is empty string
     *  ----------------------------------------------------------------------- */
    @Test
    public void testGetPresentationHeaderPrefix_DefaultIsEmpty() {
        assertEquals(CoreConstants.EMPTY_STRING, layout.getPresentationHeaderPrefix());
    }

    /** -----------------------------------------------------------------------
     * 14.  isOutputPatternAsHeader / setOutputPatternAsHeader
     *  ----------------------------------------------------------------------- */
    @Test
    public void testOutputPatternAsHeaderFlagAffectsPresentationHeader() {
        layout.setPattern("%msg");
        layout.setOutputPatternAsHeader(true);
        String header = layout.getPresentationHeader();
        assertEquals(layout.getPresentationHeaderPrefix() + "%msg", header);

        layout.setOutputPatternAsHeader(false);
        assertNotEquals("%msg", layout.getPresentationHeader());
    }

    /** -----------------------------------------------------------------------
     * 15.  getPresentationHeader – when flag is false delegates to super
     *  ----------------------------------------------------------------------- */
    @Test
    public void testGetPresentationHeader_DelegatesWhenFlagFalse() {
        // LayoutBase returns null by default for presentation header
        layout.setOutputPatternAsHeader(false);
        assertNull(layout.getPresentationHeader());
    }
}
