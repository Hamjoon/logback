package ch.qos.logback.core.pattern;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.pattern.color.ConverterSupplierByClassName;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class PatternLayoutBaseTest {

    /** -----------------------------------------------------------------------
     *  Helper concrete implementation of the abstract PatternLayoutBase class.
     * ----------------------------------------------------------------------- */
    private static class TestPatternLayout extends PatternLayoutBase<String> {

        private final Map<String, Supplier<DynamicConverter>> defaultSuppliers = new HashMap<>();
        private final Map<String, String> defaultLegacyMap = new HashMap<>();

        /** expose the protected field so tests can manipulate it */
        Map<String, Supplier<DynamicConverter>> getMutableInstanceMap() {
            return super.instanceConverterMap;
        }

        void addDefaultSupplier(String key, Supplier<DynamicConverter> supplier) {
            defaultSuppliers.put(key, supplier);
        }

        void addDefaultLegacy(String key, String className) {
            defaultLegacyMap.put(key, className);
        }

        @Override
        protected Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
            return defaultSuppliers;
        }

        @Override
        @Deprecated
        public Map<String, String> getDefaultConverterMap() {
            return defaultLegacyMap;
        }
    }

    /** -----------------------------------------------------------------------
     *  Minimal DynamicConverter used by the tests.  It simply writes a fixed
     *  string that is supplied via the constructor.
     * ----------------------------------------------------------------------- */
    private static class FixedDynamicConverter extends DynamicConverter<String> {
        private final String output;

        FixedDynamicConverter(String output) {
            this.output = output;
        }

        @Override
        public String convert(String event) {
            return output;
        }

        // Life‑cycle methods are no‑ops for the test
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
    }

    /** -----------------------------------------------------------------------
     *  Very small StatusManager implementation that just records the statuses
     *  it receives.  This allows the tests to verify that errors are reported.
     * ----------------------------------------------------------------------- */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> list = new ArrayList<>();

        @Override public void add(Status status) { list.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(list); }
        @Override public int getCount() { return list.size(); }
        // The remaining methods are not needed for the current test suite.
        @Override public boolean add(StatusListener listener) { return false; }
        @Override public void remove(StatusListener listener) {}
        @Override public void clear() { list.clear(); }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    /** -----------------------------------------------------------------------
     *  Very small Context implementation that delegates to SimpleStatusManager
     *  and stores arbitrary objects in a map.  Only the methods exercised by
     *  PatternLayoutBase are implemented.
     * ----------------------------------------------------------------------- */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objects = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private final Map<String, String> properties = new HashMap<>();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }

        // PropertyContainer methods
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }

        // The remaining Context methods are not needed for the tests and therefore
        // return harmless defaults or throw UnsupportedOperationException if called.
        @Override public String getName() { return "simpleContext"; }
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

    /** -----------------------------------------------------------------------
     *  1. Test the basic getters / setters and toString().
     * ----------------------------------------------------------------------- */
    @Test
    public void testPatternGetterSetterAndToString() {
        TestPatternLayout layout = new TestPatternLayout();
        assertNull(layout.getPattern());

        layout.setPattern("%msg");
        assertEquals("%msg", layout.getPattern());

        String expected = layout.getClass().getName() + "(\"%msg\")";
        assertEquals(expected, layout.toString());
    }

    /** -----------------------------------------------------------------------
     *  2. Verify that the boolean flag controlling the header works.
     * ----------------------------------------------------------------------- */
    @Test
    public void testOutputPatternAsHeaderFlag() {
        TestPatternLayout layout = new TestPatternLayout();
        layout.setPattern("%d %msg%n");
        assertFalse(layout.isOutputPatternAsHeader());

        layout.setOutputPatternAsHeader(true);
        assertTrue(layout.isOutputPatternAsHeader());

        // When the flag is true, getPresentationHeader should return the pattern
        // prefixed by the (empty) header prefix.
        assertEquals(layout.getPattern(), layout.getPresentationHeader());

        layout.setOutputPatternAsHeader(false);
        assertEquals(super.getPresentationHeader(), layout.getPresentationHeader());
    }

    /** -----------------------------------------------------------------------
     *  3. Test getInstanceConverterMap() returns the mutable map that the class
     *     maintains for per‑instance converters.
     * ----------------------------------------------------------------------- */
    @Test
    public void testInstanceConverterMap() {
        TestPatternLayout layout = new TestPatternLayout();
        Map<String, Supplier<DynamicConverter>> instanceMap = layout.getInstanceConverterMap();
        assertNotNull(instanceMap);
        assertTrue(instanceMap.isEmpty());

        Supplier<DynamicConverter> sup = () -> new FixedDynamicConverter("inst");
        instanceMap.put("instKey", sup);
        assertSame(sup, layout.getInstanceConverterMap().get("instKey"));
    }

    /** -----------------------------------------------------------------------
     *  4. Verify that getEffectiveConverterMap merges default, context and instance
     *     maps correctly and that instance‑level entries win over defaults.
     * ----------------------------------------------------------------------- */
    @Test
    public void testEffectiveConverterMapMerging() {
        TestPatternLayout layout = new TestPatternLayout();

        // default map contains key "def"
        Supplier<DynamicConverter> defSup = () -> new FixedDynamicConverter("default");
        layout.addDefaultSupplier("def", defSup);

        // instance map contains key "def" (overrides) and "inst"
        Supplier<DynamicConverter> instSup = () -> new FixedDynamicConverter("instance");
        layout.getMutableInstanceMap().put("def", instSup);
        Supplier<DynamicConverter> onlyInstSup = () -> new FixedDynamicConverter("onlyInst");
        layout.getMutableInstanceMap().put("inst", onlyInstSup);

        // context map contains key "ctx"
        SimpleContext ctx = new SimpleContext();
        Map<String, Supplier<DynamicConverter>> ctxMap = new HashMap<>();
        Supplier<DynamicConverter> ctxSup = () -> new FixedDynamicConverter("context");
        ctxMap.put("ctx", ctxSup);
        ctx.putObject(CoreConstants.PATTERN_RULE_REGISTRY_FOR_SUPPLIERS, ctxMap);
        layout.setContext(ctx);

        Map<String, Supplier<DynamicConverter>> effective = layout.getEffectiveConverterMap();

        // instance overrides default
        assertSame(instSup, effective.get("def"));
        // instance‑only entry is present
        assertSame(onlyInstSup, effective.get("inst"));
        // context entry is present
        assertSame(ctxSup, effective.get("ctx"));
        // default entry that is not overridden should be present (none in this test)
        assertNull(effective.get("nonexistent"));
    }

    /** -----------------------------------------------------------------------
     *  5. Test successful start() with a simple pattern that uses a custom
     *     converter.  After start the layout must be marked as started and the
     *     writeLoopOnConverters method must return the expected string.
     * ----------------------------------------------------------------------- */
    @Test
    public void testStartWithValidPattern() {
        TestPatternLayout layout = new TestPatternLayout();

        // Register a converter for the word "s" that returns the constant "X"
        layout.addDefaultSupplier("s", () -> new FixedDynamicConverter("X"));

        layout.setPattern("%s");
        SimpleContext ctx = new SimpleContext();
        layout.setContext(ctx);

        layout.start();

        assertTrue(layout.isStarted());

        // writeLoopOnConverters should invoke the compiled chain and return "X"
        String result = layout.writeLoopOnConverters("anyEvent");
        assertEquals("X", result);
    }

    /** -----------------------------------------------------------------------
     *  6. start() with a null pattern must add an ErrorStatus and must not
     *     start the layout.
     * ----------------------------------------------------------------------- */
    @Test
    public void testStartWithNullPatternAddsError() {
        TestPatternLayout layout = new TestPatternLayout();
        SimpleContext ctx = new SimpleContext();
        layout.setContext(ctx);
        layout.setPattern(null); // explicit null

        layout.start();

        assertFalse(layout.isStarted());

        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statuses.size());
        assertTrue(statuses.get(0) instanceof ErrorStatus);
        assertEquals("Empty or null pattern.", statuses.get(0).getMessage());
    }

    /** -----------------------------------------------------------------------
     *  7. start() with an illegal pattern should catch ScanException and record
     *     an ErrorStatus.  The exact pattern that triggers a ScanException is
     *     "%(" (unmatched '(') in the current Logback parser.
     * ----------------------------------------------------------------------- */
    @Test
    public void testStartWithInvalidPatternAddsErrorStatus() {
        TestPatternLayout layout = new TestPatternLayout();
        SimpleContext ctx = new SimpleContext();
        layout.setContext(ctx);
        layout.setPattern("%("); // malformed pattern

        layout.start();

        // layout must not be started because parsing failed
        assertFalse(layout.isStarted());

        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statuses.size());
        Status status = statuses.get(0);
        assertTrue(status instanceof ErrorStatus);
        assertTrue(status.getMessage().contains("Failed to parse pattern"));
    }

    /** -----------------------------------------------------------------------
     *  8. Verify that setPostCompileProcessor stores the processor and that it
     *     is invoked during start().  The test processor records that it has been
     *     called.
     * ----------------------------------------------------------------------- */
    @Test
    public void testSetPostCompileProcessorIsInvoked() {
        TestPatternLayout layout = new TestPatternLayout();

        // simple converter for "%m"
        layout.addDefaultSupplier("m", () -> new FixedDynamicConverter("msg"));
        layout.setPattern("%m");
        SimpleContext ctx = new SimpleContext();
        layout.setContext(ctx);

        final boolean[] invoked = {false};
        PostCompileProcessor<String> processor = (context, head) -> invoked[0] = true;

        layout.setPostCompileProcessor(processor);
        layout.start();

        assertTrue(invoked[0]);
    }

    /** -----------------------------------------------------------------------
     *  9. Protected method setContextForConverters simply forwards to
     *     ConverterUtil.  We verify that it does not throw and that the context
     *     is correctly passed (the test simply calls the method – if it were
     *     broken an exception would be thrown).
     * ----------------------------------------------------------------------- */
    @Test
    public void testSetContextForConvertersDoesNotThrow() {
        TestPatternLayout layout = new TestPatternLayout();
        layout.addDefaultSupplier("s", () -> new FixedDynamicConverter("X"));
        layout.setPattern("%s");
        SimpleContext ctx = new SimpleContext();
        layout.setContext(ctx);
        layout.start();

        // invoke the protected method via reflection
        try {
            java.lang.reflect.Method m = PatternLayoutBase.class
                    .getDeclaredMethod("setContextForConverters", Converter.class);
            m.setAccessible(true);
            m.invoke(layout, layout.head);
        } catch (Exception e) {
            fail("Invocation of setContextForConverters threw: " + e);
        }
    }

    /** -----------------------------------------------------------------------
     *  10. getPresentationHeaderPrefix is protected and returns an empty string.
     *      The test accesses it via reflection to ensure the default implementation.
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetPresentationHeaderPrefix() throws Exception {
        TestPatternLayout layout = new TestPatternLayout();
        java.lang.reflect.Method m = PatternLayoutBase.class
                .getDeclaredMethod("getPresentationHeaderPrefix");
        m.setAccessible(true);
        String prefix = (String) m.invoke(layout);
        assertEquals(CoreConstants.EMPTY_STRING, prefix);
    }
}
