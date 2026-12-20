package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.PostCompileProcessor;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

/**
 * Concrete subclass used only for testing the abstract {@link PatternLayoutBase}.
 */
class TestPatternLayout extends PatternLayoutBase<String> {

    /** Simple {@link Converter} that just appends a fixed string. */
    static class FixedStringConverter extends Converter<String> {
        private final String toAppend;
        FixedStringConverter(String s) { this.toAppend = s; }

        @Override
        public String convert(String event) {
            return toAppend;
        }

        @Override
        public void write(StringBuilder buf, String event) {
            buf.append(toAppend);
        }
    }

    /** Expose the protected {@code head} field for test setup. */
    void setHead(Converter<String> head) {
        this.head = head;
    }

    @Override
    public Map<String, String> getDefaultConverterMap() {
        // return a simple map – the content itself is not used by the tests
        Map<String, String> map = new HashMap<String, String>();
        map.put("default", "DummyDefaultConverter");
        return map;
    }

    @Override
    public String doLayout(String event) {
        // For the purpose of the test we simply delegate to writeLoopOnConverters
        return writeLoopOnConverters(event);
    }
}

/**
 * Very small {@link Context} implementation that only supports the operations
 * required by the tests (object map and a {@link StatusManager}).
 */
class SimpleContext implements Context {
    private final Map<String, Object> objects = new HashMap<String, Object>();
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
    @Override public Object getConfigurationLock() { return this; }
    @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
    @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
    @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
    @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
    @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
    @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
    @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
    @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
    @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
}

/**
 * Minimal {@link StatusManager} that records added {@link Status} objects.
 */
class SimpleStatusManager implements StatusManager {
    private final List<Status> statuses = new ArrayList<Status>();

    @Override public void add(Status status) { statuses.add(status); }
    @Override public List<Status> getCopyOfStatusList() { return new ArrayList<Status>(statuses); }
    @Override public int getCount() { return statuses.size(); }
    @Override public boolean add(ch.qos.logback.core.status.StatusListener listener) { return false; }
    @Override public void remove(ch.qos.logback.core.status.StatusListener listener) {}
    @Override public void clear() { statuses.clear(); }
    @Override public List<ch.qos.logback.core.status.StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
}

/**
 * Test suite for {@link PatternLayoutBase}.
 */
public class PatternLayoutBaseTest {

    /* --------------------------------------------------------------------- */
    /* 1. Public method signatures (extracted for documentation)          */
    /* --------------------------------------------------------------------- */
    // abstract Map<String,String> getDefaultConverterMap();
    // public Map<String,String> getEffectiveConverterMap();
    // public void start();
    // public void setPostCompileProcessor(PostCompileProcessor<E> postCompileProcessor);
    // protected void setContextForConverters(Converter<E> head);
    // protected String writeLoopOnConverters(E event);
    // public String getPattern();
    // public void setPattern(String pattern);
    // public String toString();
    // public Map<String,String> getInstanceConverterMap();
    // protected String getPresentationHeaderPrefix();
    // public boolean isOutputPatternAsHeader();
    // public void setOutputPatternAsHeader(boolean outputPatternAsHeader);
    // public String getPresentationHeader();

    /* --------------------------------------------------------------------- */
    /* 2. Basic functionality tests                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testPatternGetterSetter_andToString() {
        TestPatternLayout pl = new TestPatternLayout();
        assertNull(pl.getPattern());

        pl.setPattern("%msg%n");
        assertEquals("%msg%n", pl.getPattern());

        String expected = TestPatternLayout.class.getName() + "(\"%msg%n\")";
        assertEquals(expected, pl.toString());
    }

    @Test
    public void testInstanceConverterMapIsMutable() {
        TestPatternLayout pl = new TestPatternLayout();
        Map<String, String> map = pl.getInstanceConverterMap();
        assertTrue(map.isEmpty());

        map.put("key", "value");
        assertEquals("value", pl.getInstanceConverterMap().get("key"));
    }

    @Test
    public void testGetEffectiveConverterMapMergesAllSources() {
        TestPatternLayout pl = new TestPatternLayout();

        // default map (provided by subclass)
        Map<String, String> defaultMap = pl.getDefaultConverterMap();

        // instance map
        pl.getInstanceConverterMap().put("instKey", "InstValue");

        // context map
        SimpleContext ctx = new SimpleContext();
        Map<String, String> ctxMap = new HashMap<String, String>();
        ctxMap.put("ctxKey", "CtxValue");
        ctx.putObject(CoreConstants.PATTERN_RULE_REGISTRY, ctxMap);
        pl.setContext(ctx);

        Map<String, String> effective = pl.getEffectiveConverterMap();

        // all three sources should be present
        assertEquals(defaultMap.get("default"), effective.get("default"));
        assertEquals("InstValue", effective.get("instKey"));
        assertEquals("CtxValue", effective.get("ctxKey"));
    }

    @Test
    public void testWriteLoopOnConvertersWithTwoConverters() {
        TestPatternLayout pl = new TestPatternLayout();

        TestPatternLayout.FixedStringConverter c1 = new TestPatternLayout.FixedStringConverter("A");
        TestPatternLayout.FixedStringConverter c2 = new TestPatternLayout.FixedStringConverter("B");
        c1.setNext(c2); // link

        pl.setHead(c1);

        String result = pl.writeLoopOnConverters("ignoredEvent");
        assertEquals("AB", result);
    }

    @Test
    public void testWriteLoopOnConvertersWhenHeadIsNull() {
        TestPatternLayout pl = new TestPatternLayout();
        pl.setHead(null);
        String result = pl.writeLoopOnConverters("any");
        assertEquals("", result);
    }

    @Test
    public void testOutputPatternAsHeaderFlagAffectsPresentationHeader() {
        TestPatternLayout pl = new TestPatternLayout();
        pl.setPattern("%msg");
        pl.setPresentationHeader("SuperHeader"); // set via inherited method

        // flag false – should return the header set above
        pl.setOutputPatternAsHeader(false);
        assertEquals("SuperHeader", pl.getPresentationHeader());

        // flag true – should return prefix + pattern
        pl.setOutputPatternAsHeader(true);
        // getPresentationHeaderPrefix returns EMPTY_STRING, so we expect just the pattern
        assertEquals("%msg", pl.getPresentationHeader());
    }

    @Test
    public void testGetPresentationHeaderPrefixReturnsEmptyString() {
        TestPatternLayout pl = new TestPatternLayout();
        assertEquals(CoreConstants.EMPTY_STRING, pl.getPresentationHeaderPrefix());
    }

    /* --------------------------------------------------------------------- */
    /* 3. Edge‑case / error handling tests                                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStartWithNullPatternAddsErrorAndDoesNotStart() {
        TestPatternLayout pl = new TestPatternLayout();
        SimpleContext ctx = new SimpleContext();
        pl.setContext(ctx);
        pl.setPattern(null); // explicitly null

        pl.start();

        // LayoutBase should not be marked as started
        assertFalse(pl.isStarted());

        // The error message should have been recorded in the status manager
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertFalse(statuses.isEmpty());
        boolean found = false;
        for (Status s : statuses) {
            if (s.getMessage().contains("Empty or null pattern")) {
                found = true;
                break;
            }
        }
        assertTrue("Expected an error status about empty or null pattern", found);
    }

    @Test
    public void testStartWithEmptyPatternAddsErrorAndDoesNotStart() {
        TestPatternLayout pl = new TestPatternLayout();
        SimpleContext ctx = new SimpleContext();
        pl.setContext(ctx);
        pl.setPattern(""); // empty string

        pl.start();

        assertFalse(pl.isStarted());

        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertFalse(statuses.isEmpty());
        boolean found = false;
        for (Status s : statuses) {
            if (s.getMessage().contains("Empty or null pattern")) {
                found = true;
                break;
            }
        }
        assertTrue("Expected an error status about empty or null pattern", found);
    }

    @Test
    public void testSetPostCompileProcessorIsStored() {
        TestPatternLayout pl = new TestPatternLayout();

        // a trivial processor that does nothing
        PostCompileProcessor<String> processor = new PostCompileProcessor<String>() {
            @Override public void process(Context context, Converter<String> head) {
                // no‑op
            }
        };
        pl.setPostCompileProcessor(processor);

        // Use reflection to verify the protected field (since there is no public getter)
        try {
            java.lang.reflect.Field f = PatternLayoutBase.class.getDeclaredField("postCompileProcessor");
            f.setAccessible(true);
            Object stored = f.get(pl);
            assertSame(processor, stored);
        } catch (Exception e) {
            fail("Reflection failed: " + e.getMessage());
        }
    }

    /* --------------------------------------------------------------------- */
    /* 4. Protection of the protected helper method (setContextForConverters) */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetContextForConvertersDelegatesToConverterUtil() {
        // The method itself only forwards the call; we verify that it does not
        // throw and that the head can be set afterwards.
        TestPatternLayout pl = new TestPatternLayout();
        TestPatternLayout.FixedStringConverter conv = new TestPatternLayout.FixedStringConverter("X");
        // No real context needed – we just ensure the method runs.
        pl.setContextForConverters(conv);
        // If no exception, the test passes.
    }
}
