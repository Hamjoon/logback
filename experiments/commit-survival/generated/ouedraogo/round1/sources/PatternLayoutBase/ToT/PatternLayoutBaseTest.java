package ch.qos.logback.core.pattern;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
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
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class PatternLayoutBaseTest {

    /** -----------------------------------------------------------------------
     *  Minimal concrete implementation of PatternLayoutBase for testing.
     *  -------------------------------------------------------------------- */
    private static class TestPatternLayout extends PatternLayoutBase<String> {
        private final Map<String, String> defaultMap = new HashMap<>();

        TestPatternLayout() {
            // provide at least one default mapping so that the map is non‑null
            defaultMap.put("msg", "ch.qos.logback.core.pattern.TestPatternLayout$SimpleMessageConverter");
        }

        @Override
        public Map<String, String> getDefaultConverterMap() {
            return defaultMap;
        }

        /** Simple converter used only for the writeLoopOnConverters test. */
        public static class SimpleMessageConverter extends Converter<String> {
            private final String suffix;
            SimpleMessageConverter(String suffix) {
                this.suffix = suffix;
            }
            @Override
            public String convert(String event) {
                return event + suffix;
            }
        }
    }

    /** -----------------------------------------------------------------------
     *  Very small Context implementation that records Status objects.
     *  -------------------------------------------------------------------- */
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

    private static class SimpleContext implements Context {
        private final Map<String, Object> objects = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** -----------------------------------------------------------------------
     *  1. getEffectiveConverterMap merges default, context and instance maps.
     *  -------------------------------------------------------------------- */
    @Test
    public void testGetEffectiveConverterMapMergesAllSources() {
        TestPatternLayout layout = new TestPatternLayout();

        // default map already contains "msg"
        // add a context map that overrides "msg" and adds "date"
        SimpleContext ctx = new SimpleContext();
        Map<String, String> contextMap = new HashMap<>();
        contextMap.put("msg", "overriddenConverter");
        contextMap.put("date", "dateConverter");
        ctx.putObject(CoreConstants.PATTERN_RULE_REGISTRY, contextMap);
        layout.setContext(ctx);

        // instance map adds its own entry and overrides "date"
        layout.getInstanceConverterMap().put("date", "instanceDateConverter");
        layout.getInstanceConverterMap().put("level", "levelConverter");

        Map<String, String> effective = layout.getEffectiveConverterMap();

        // expectations
        assertEquals("overriddenConverter", effective.get("msg"));
        assertEquals("instanceDateConverter", effective.get("date"));
        assertEquals("levelConverter", effective.get("level"));
        // default entry that is not overridden should stay (if any)
        // In our default map only "msg" exists, already overridden.
        assertEquals(3, effective.size());
    }

    /** -----------------------------------------------------------------------
     *  2. start() with null pattern records an error status.
     *  -------------------------------------------------------------------- */
    @Test
    public void testStartWithNullPatternAddsErrorStatus() {
        TestPatternLayout layout = new TestPatternLayout();
        SimpleContext ctx = new SimpleContext();
        layout.setContext(ctx);
        layout.setPattern(null); // explicitly null

        layout.start();

        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertFalse("No status recorded", statuses.isEmpty());
        Status first = statuses.get(0);
        assertTrue("First status should be an ErrorStatus", first instanceof ErrorStatus);
        assertTrue(first.getMessage().contains("Empty or null pattern"));
    }

    /** -----------------------------------------------------------------------
     *  3. start() with empty string also records an error status.
     *  -------------------------------------------------------------------- */
    @Test
    public void testStartWithEmptyPatternAddsErrorStatus() {
        TestPatternLayout layout = new TestPatternLayout();
        SimpleContext ctx = new SimpleContext();
        layout.setContext(ctx);
        layout.setPattern(""); // empty string

        layout.start();

        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertFalse(statuses.isEmpty());
        assertTrue(statuses.get(0).getMessage().contains("Empty or null pattern"));
    }

    /** -----------------------------------------------------------------------
     *  4. writeLoopOnConverters concatenates output of a converter chain.
     *  -------------------------------------------------------------------- */
    @Test
    public void testWriteLoopOnConvertersChainsCorrectly() {
        TestPatternLayout layout = new TestPatternLayout();

        // First converter writes the event itself
        TestPatternLayout.SimpleMessageConverter first =
                new TestPatternLayout.SimpleMessageConverter("-first");
        // Second converter writes a constant suffix
        TestPatternLayout.SimpleMessageConverter second =
                new TestPatternLayout.SimpleMessageConverter("-second");

        // Link the converters
        first.setNext(second);
        // Directly assign to the package‑private field 'head'
        layout.head = first;

        String result = layout.writeLoopOnConverters("EVENT");
        assertEquals("EVENT-first-second", result);
    }

    /** -----------------------------------------------------------------------
     *  5. toString() contains class name and current pattern.
     *  -------------------------------------------------------------------- */
    @Test
    public void testToStringIncludesPattern() {
        TestPatternLayout layout = new TestPatternLayout();
        layout.setPattern("%msg%n");
        String s = layout.toString();
        assertTrue(s.startsWith(TestPatternLayout.class.getName()));
        assertTrue(s.contains("%msg%n"));
        assertTrue(s.matches(".*\\(\"%msg%n\"\\)"));
    }

    /** -----------------------------------------------------------------------
     *  6. getPresentationHeader respects outputPatternAsHeader flag.
     *  -------------------------------------------------------------------- */
    @Test
    public void testGetPresentationHeaderRespectsFlag() {
        TestPatternLayout layout = new TestPatternLayout();
        layout.setPattern("%msg");
        // flag false – should delegate to super (LayoutBase returns null by default)
        layout.setOutputPatternAsHeader(false);
        assertNull(layout.getPresentationHeader());

        // flag true – should return prefix + pattern.
        layout.setOutputPatternAsHeader(true);
        assertEquals(CoreConstants.EMPTY_STRING + "%msg", layout.getPresentationHeader());
    }

    /** -----------------------------------------------------------------------
     *  7. set/get outputPatternAsHeader works as expected.
     *  -------------------------------------------------------------------- */
    @Test
    public void testSetAndGetOutputPatternAsHeader() {
        TestPatternLayout layout = new TestPatternLayout();
        assertFalse(layout.isOutputPatternAsHeader());

        layout.setOutputPatternAsHeader(true);
        assertTrue(layout.isOutputPatternAsHeader());

        layout.setOutputPatternAsHeader(false);
        assertFalse(layout.isOutputPatternAsHeader());
    }

    /** -----------------------------------------------------------------------
     *  8. getInstanceConverterMap returns the mutable map used by getEffectiveConverterMap.
     *  -------------------------------------------------------------------- */
    @Test
    public void testInstanceConverterMapIsMutable() {
        TestPatternLayout layout = new TestPatternLayout();
        Map<String, String> instanceMap = layout.getInstanceConverterMap();
        assertNotNull(instanceMap);
        instanceMap.put("custom", "myConverter");

        Map<String, String> effective = layout.getEffectiveConverterMap();
        assertEquals("myConverter", effective.get("custom"));
    }
}
