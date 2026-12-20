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
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class PatternLayoutBaseTest {

    /* -----------------------------------------------------------
     *  Helper / stub implementations
     * ----------------------------------------------------------- */

    /** Minimal {@link Context} implementation that records statuses
     *  and allows storing arbitrary objects (used for the pattern‑rule
     *  registry). */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }

        @Override public Object getObject(String key) { return objectMap.get(key); }

        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        // -----------------------------------------------------------------
        // The remaining Context methods are not needed for the tests.
        // They are implemented as no‑ops / simple stubs.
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
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Very small {@link StatusManager} that just records added statuses. */
    private static class SimpleStatusManager implements StatusManager {

        private final List<Status> statusList = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }

        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }

        @Override public int getCount() { return statusList.size(); }

        @Override public boolean add(StatusListener listener) { return false; }

        @Override public void remove(StatusListener listener) {}

        @Override public void clear() { statusList.clear(); }

        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    /** Simple converter that writes a fixed string. */
    public static class FixedStringConverter extends Converter<String> {
        private final String text;
        public FixedStringConverter(String text) { this.text = text; }

        @Override public String convert(String event) { return text; }

        @Override public void write(StringBuilder buf, String event) {
            buf.append(text);
        }
    }

    /** Concrete subclass of {@link PatternLayoutBase} used for testing. */
    private static class TestPatternLayout extends PatternLayoutBase<String> {

        /** The default map contains a single entry “msg” → FixedStringConverter. */
        @Override
        public Map<String, String> getDefaultConverterMap() {
            Map<String, String> map = new HashMap<>();
            // use the fully qualified name of the inner test converter class
            map.put("msg", FixedStringConverter.class.getName());
            return map;
        }
    }

    /* -----------------------------------------------------------
     *  1.  List of public methods (extracted from PatternLayoutBase)
     * ----------------------------------------------------------- */

    // abstract public Map<String,String> getDefaultConverterMap();   // abstract
    // public Map<String,String> getEffectiveConverterMap();
    // public void start();
    // public void setPostCompileProcessor(PostCompileProcessor<E> postCompileProcessor);
    // public String getPattern();
    // public void setPattern(String pattern);
    // public String toString();
    // public Map<String,String> getInstanceConverterMap();
    // public boolean isOutputPatternAsHeader();
    // public void setOutputPatternAsHeader(boolean outputPatternAsHeader);
    // public String getPresentationHeader();

    /* -----------------------------------------------------------
     *  2.  Basic functionality tests
     * ----------------------------------------------------------- */

    @Test
    public void testPatternGetterSetter() {
        TestPatternLayout layout = new TestPatternLayout();
        layout.setPattern("%msg");
        assertEquals("%msg", layout.getPattern());
    }

    @Test
    public void testToStringContainsPattern() {
        TestPatternLayout layout = new TestPatternLayout();
        layout.setPattern("%msg");
        String s = layout.toString();
        assertTrue(s.contains("%msg"));
        assertTrue(s.startsWith(PatternLayoutBaseTest.TestPatternLayout.class.getName()));
    }

    @Test
    public void testInstanceConverterMapInitiallyEmpty() {
        TestPatternLayout layout = new TestPatternLayout();
        assertTrue(layout.getInstanceConverterMap().isEmpty());

        layout.getInstanceConverterMap().put("custom", "com.example.CustomConverter");
        assertEquals(1, layout.getInstanceConverterMap().size());
        assertEquals("com.example.CustomConverter", layout.getInstanceConverterMap().get("custom"));
    }

    @Test
    public void testOutputPatternAsHeaderFlag() {
        TestPatternLayout layout = new TestPatternLayout();
        layout.setPattern("%msg");
        // default: flag false → delegate to super (which returns null)
        assertNull(layout.getPresentationHeader());

        layout.setOutputPatternAsHeader(true);
        // prefix is empty by default, so header should be exactly the pattern
        assertEquals("%msg", layout.getPresentationHeader());
    }

    @Test
    public void testGetEffectiveConverterMapMergesAllSources() {
        TestPatternLayout layout = new TestPatternLayout();

        // 1) default map already contains "msg"
        // 2) add a context‑level map that overrides "msg"
        SimpleContext ctx = new SimpleContext();
        Map<String, String> ctxMap = new HashMap<>();
        ctxMap.put("msg", FixedStringConverter.class.getName()); // same class, just to be present
        ctxMap.put("ctxOnly", "com.example.CtxConverter");
        ctx.putObject(CoreConstants.PATTERN_RULE_REGISTRY, ctxMap);
        layout.setContext(ctx);

        // 3) instance map overrides "msg" with a different (dummy) class name
        layout.getInstanceConverterMap().put("msg", "com.example.InstanceConverter");
        layout.getInstanceConverterMap().put("instOnly", "com.example.InstConverter");

        Map<String, String> effective = layout.getEffectiveConverterMap();

        // instance map should win
        assertEquals("com.example.InstanceConverter", effective.get("msg"));
        // context map entry should be present
        assertEquals("com.example.CtxConverter", effective.get("ctxOnly"));
        // instance‑only entry should be present
        assertEquals("com.example.InstConverter", effective.get("instOnly"));
    }

    /* -----------------------------------------------------------
     *  3.  Edge‑case & exception handling tests
     * ----------------------------------------------------------- */

    @Test
    public void testStartWithNullPatternAddsErrorStatus() {
        TestPatternLayout layout = new TestPatternLayout();
        SimpleContext ctx = new SimpleContext();
        layout.setContext(ctx);
        layout.start(); // pattern is null

        assertFalse(layout.isStarted());
        assertEquals(1, ctx.getStatusManager().getCount());
        Status s = ctx.getStatusManager().getCopyOfStatusList().get(0);
        assertTrue(s instanceof ErrorStatus);
        assertTrue(s.getMessage().contains("Empty or null pattern"));
    }

    @Test
    public void testStartWithEmptyPatternAddsErrorStatus() {
        TestPatternLayout layout = new TestPatternLayout();
        SimpleContext ctx = new SimpleContext();
        layout.setContext(ctx);
        layout.setPattern("");
        layout.start();

        assertFalse(layout.isStarted());
        assertEquals(1, ctx.getStatusManager().getCount());
        Status s = ctx.getStatusManager().getCopyOfStatusList().get(0);
        assertTrue(s instanceof ErrorStatus);
        assertTrue(s.getMessage().contains("Empty or null pattern"));
    }

    @Test
    public void testStartWithValidPatternCompilesAndWrites() {
        TestPatternLayout layout = new TestPatternLayout();
        SimpleContext ctx = new SimpleContext();
        layout.setContext(ctx);
        layout.setPattern("%msg"); // “msg” is mapped to FixedStringConverter

        layout.start();

        assertTrue(layout.isStarted());
        // after successful start, the head should be non‑null and writeLoopOnConverters should produce the fixed text
        String result = layout.writeLoopOnConverters("anyEvent");
        assertEquals("fixed", result);
    }

    @Test
    public void testStartWithUnknownConverterProducesErrorStatus() {
        TestPatternLayout layout = new TestPatternLayout();
        SimpleContext ctx = new SimpleContext();
        layout.setContext(ctx);
        layout.setPattern("%unknown"); // not present in any map

        layout.start();

        // start should still mark layout as started (the super.start() is still called),
        // but an ErrorStatus must have been added because of ScanException.
        assertTrue(layout.isStarted());
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        boolean foundError = statuses.stream()
                .anyMatch(s -> s instanceof ErrorStatus && s.getMessage().contains("Failed to parse pattern"));
        assertTrue("Expected an ErrorStatus for unknown converter", foundError);
    }

    @Test
    public void testPostCompileProcessorIsInvoked() {
        TestPatternLayout layout = new TestPatternLayout();
        SimpleContext ctx = new SimpleContext();
        layout.setContext(ctx);
        layout.setPattern("%msg");

        final boolean[] processorCalled = { false };
        PostCompileProcessor<String> processor = (context, head) -> processorCalled[0] = true;
        layout.setPostCompileProcessor(processor);

        layout.start();

        assertTrue("PostCompileProcessor should have been called", processorCalled[0]);
    }

    /* -----------------------------------------------------------
     *  4.  Additional helper – a custom FixedStringConverter that
     *      always writes the literal “fixed”.
     * ----------------------------------------------------------- */
    public static class FixedStringConverter extends Converter<String> {
        @Override public String convert(String event) { return "fixed"; }

        @Override public void write(StringBuilder buf, String event) {
            buf.append("fixed");
        }
    }
}
