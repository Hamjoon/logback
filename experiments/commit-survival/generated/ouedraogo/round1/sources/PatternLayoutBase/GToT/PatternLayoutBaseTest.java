/**
 * JUnit‑4 test suite for {@link ch.qos.logback.core.pattern.PatternLayoutBase}.
 *
 * The test class follows the steps requested in the prompt:
 *
 * 1. List of public methods (including inherited ones that are overridden)
 * 2. Basic test for each public method
 * 3. Identification of edge cases / exception scenarios
 * 4. Tests that specifically cover those edge cases
 * 5. All tests are merged into a single file.
 *
 * NOTE:  PatternLayoutBase is abstract, therefore a minimal concrete subclass
 *        (TestPatternLayout) is defined inside the test file.  The subclass
 *        provides a trivial implementation of {@code getDefaultConverterMap()}
 *        and a public wrapper around the protected {@code writeLoopOnConverters}
 *        method so that it can be exercised.
 *
 *        A very small in‑memory {@code Context} implementation (SimpleContext)
 *        together with a simple {@code StatusManager} (SimpleStatusManager) are
 *        used – no external Logback classes are required.
 */
package ch.qos.logback.core.pattern;
import ch.qos.logback.core.spi.LifeCycle;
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
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.layout.PatternLayoutBaseTest.TestPatternLayout;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

/**
 * Minimal concrete implementation of {@link PatternLayoutBase}.
 */
class TestPatternLayout extends PatternLayoutBase<String> {

    /** trivial default map – empty (no converters) */
    @Override
    public Map<String, String> getDefaultConverterMap() {
        return Collections.emptyMap();
    }

    /** expose the protected {@code writeLoopOnConverters} for testing */
    String invokeWriteLoopOnConverters(String event) {
        return super.writeLoopOnConverters(event);
    }
}

/**
 * Very small {@link Context} implementation that only supports the features
 * needed by the tests (object map and a {@link StatusManager}).
 */
class SimpleContext implements Context {

    private final Map<String, Object> objectMap = new HashMap<>();
    private final SimpleStatusManager statusManager = new SimpleStatusManager();

    @Override public StatusManager getStatusManager() { return statusManager; }

    @Override public Object getObject(String key) { return objectMap.get(key); }

    @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

    // ----------------------------------------------------------------------
    // The remaining methods are not needed for the current tests.  They are
    // implemented with simple stubs to satisfy the interface contract.
    // ----------------------------------------------------------------------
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
    @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
    @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
    @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
    @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
}

/**
 * Simple {@link StatusManager} that records added {@link Status} objects.
 */
class SimpleStatusManager implements StatusManager {

    private final List<Status> statusList = new ArrayList<>();

    @Override public void add(Status status) { statusList.add(status); }

    // ----------------------------------------------------------------------
    // Only the {@code add} method is required for the tests.  The other
    // methods are supplied with trivial implementations.
    // ----------------------------------------------------------------------
    @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
    @Override public int getCount() { return statusList.size(); }
    @Override public boolean add(StatusListener listener) { return false; }
    @Override public void remove(StatusListener listener) {}
    @Override public void clear() { statusList.clear(); }
    @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
}

/**
 * A very small {@link Converter} that simply appends a constant string.
 */
class ConstantConverter extends Converter<String> {

    private final String constant;
    private Converter<String> next;

    ConstantConverter(String constant) {
        this.constant = constant;
    }

    @Override public String convert(String event) { return constant; }

    @Override public void write(StringBuilder buf, String event) {
        buf.append(constant);
    }

    @Override public void setNext(Converter<String> next) { this.next = next; }

    @Override public Converter<String> getNext() { return next; }
}

/**
 * ----------------------------------------------------------------------
 * Test class – all test cases are bundled here.
 * ----------------------------------------------------------------------
 */
public class PatternLayoutBaseTest {

    /**
     * ------------------------------------------------------------------
     * 1. List of public (including overridden) methods of PatternLayoutBase
     * ------------------------------------------------------------------
     *
     * public Map<String,String> getDefaultConverterMap();               // abstract
     * public Map<String,String> getEffectiveConverterMap();
     * public void start();
     * public void setPostCompileProcessor(PostCompileProcessor<E> p);
     * protected void setContextForConverters(Converter<E> head);
     * protected String writeLoopOnConverters(E event);
     * public String getPattern();
     * public void setPattern(String pattern);
     * public String toString();
     * public Map<String,String> getInstanceConverterMap();
     * protected String getPresentationHeaderPrefix();
     * public boolean isOutputPatternAsHeader();
     * public void setOutputPatternAsHeader(boolean flag);
     * public String getPresentationHeader();   // overrides LayoutBase
     */

    // ------------------------------------------------------------------
    // Helper to create a fresh layout for each test
    // ------------------------------------------------------------------
    private TestPatternLayout createLayout() {
        return new TestPatternLayout();
    }

    // ------------------------------------------------------------------
    // 2. BASIC TESTS FOR EACH PUBLIC METHOD
    // ------------------------------------------------------------------

    @Test
    public void testSetAndGetPattern() {
        TestPatternLayout layout = createLayout();
        layout.setPattern("%msg%n");
        assertEquals("%msg%n", layout.getPattern());
    }

    @Test
    public void testToStringIncludesPattern() {
        TestPatternLayout layout = createLayout();
        layout.setPattern("abc");
        String s = layout.toString();
        assertTrue(s.contains("PatternLayoutBaseTest$TestPatternLayout"));
        assertTrue(s.contains("(\"abc\")"));
    }

    @Test
    public void testIsAndSetOutputPatternAsHeader() {
        TestPatternLayout layout = createLayout();
        assertFalse(layout.isOutputPatternAsHeader());
        layout.setOutputPatternAsHeader(true);
        assertTrue(layout.isOutputPatternAsHeader());
    }

    @Test
    public void testGetInstanceConverterMapIsMutable() {
        TestPatternLayout layout = createLayout();
        Map<String, String> map = layout.getInstanceConverterMap();
        map.put("foo", "BarConverter");
        assertEquals("BarConverter", layout.getInstanceConverterMap().get("foo"));
    }

    @Test
    public void testGetEffectiveConverterMapMergesAllSources() {
        // default map (empty), context map, instance map
        TestPatternLayout layout = createLayout();

        // --- instance map
        layout.getInstanceConverterMap().put("inst", "InstConverter");

        // --- context map
        SimpleContext context = new SimpleContext();
        Map<String, String> ctxMap = new HashMap<>();
        ctxMap.put("ctx", "CtxConverter");
        context.putObject(CoreConstants.PATTERN_RULE_REGISTRY, ctxMap);
        layout.setContext(context);

        Map<String, String> effective = layout.getEffectiveConverterMap();

        // both entries must be present
        assertEquals("InstConverter", effective.get("inst"));
        assertEquals("CtxConverter", effective.get("ctx"));
    }

    @Test
    public void testStartWithValidLiteralPattern() {
        TestPatternLayout layout = createLayout();
        layout.setPattern("plain text");
        layout.start();                     // should not throw
        assertTrue(layout.isStarted());    // inherited from LayoutBase
    }

    @Test
    public void testWriteLoopOnConverters() {
        TestPatternLayout layout = createLayout();
        // build a tiny converter chain: "A" -> "B"
        ConstantConverter c1 = new ConstantConverter("A");
        ConstantConverter c2 = new ConstantConverter("B");
        c1.setNext(c2);
        layout.head = c1;   // protected field – accessible because test is in same package

        String result = layout.invokeWriteLoopOnConverters("ignored");
        assertEquals("AB", result);
    }

    @Test
    public void testGetPresentationHeaderWhenFlagFalse() {
        TestPatternLayout layout = createLayout();
        layout.setPattern("myPattern");
        // flag is false by default – should delegate to LayoutBase (which returns null)
        assertNull(layout.getPresentationHeader());
    }

    @Test
    public void testGetPresentationHeaderWhenFlagTrue() {
        TestPatternLayout layout = createLayout();
        layout.setPattern("myPattern");
        layout.setOutputPatternAsHeader(true);
        String header = layout.getPresentationHeader();
        // getPresentationHeaderPrefix returns CoreConstants.EMPTY_STRING
        assertEquals("myPattern", header);
    }

    // ------------------------------------------------------------------
    // 3. EDGE CASES & EXCEPTION SCENARIOS
    // ------------------------------------------------------------------

    @Test
    public void testStartWithNullPatternAddsErrorStatus() {
        TestPatternLayout layout = createLayout();
        SimpleContext ctx = new SimpleContext();
        layout.setContext(ctx);
        layout.start();                     // pattern == null
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertFalse(statuses.isEmpty());
        Status first = statuses.get(0);
        assertTrue(first instanceof ErrorStatus);
        assertTrue(first.getMessage().contains("Empty or null pattern"));
    }

    @Test
    public void testStartWithEmptyPatternAddsErrorStatus() {
        TestPatternLayout layout = createLayout();
        SimpleContext ctx = new SimpleContext();
        layout.setContext(ctx);
        layout.setPattern("");
        layout.start();                     // empty pattern
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertFalse(statuses.isEmpty());
        Status first = statuses.get(0);
        assertTrue(first instanceof ErrorStatus);
        assertTrue(first.getMessage().contains("Empty or null pattern"));
    }

    @Test
    public void testStartWithInvalidPatternProducesScanExceptionStatus() {
        TestPatternLayout layout = createLayout();
        SimpleContext ctx = new SimpleContext();
        layout.setContext(ctx);
        // an incomplete conversion specifier – the parser will throw ScanException
        layout.setPattern("%");
        layout.start();                     // should catch ScanException
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertFalse(statuses.isEmpty());
        Status first = statuses.get(0);
        assertTrue(first instanceof ErrorStatus);
        assertTrue(first.getMessage().contains("Failed to parse pattern"));
    }

    // ------------------------------------------------------------------
    // 4. POST‑COMPILE PROCESSOR TEST (ensures the hook is invoked)
    // ------------------------------------------------------------------
    private static class RecordingPostCompileProcessor implements PostCompileProcessor<String> {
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

    @Test
    public void testPostCompileProcessorIsInvokedDuringStart() {
        TestPatternLayout layout = createLayout();
        SimpleContext ctx = new SimpleContext();
        layout.setContext(ctx);
        layout.setPattern("plain");

        RecordingPostCompileProcessor processor = new RecordingPostCompileProcessor();
        layout.setPostCompileProcessor(processor);

        layout.start();

        assertTrue(processor.called);
        assertEquals(ctx, processor.receivedContext);
        // head may be null for a pattern without converters – that's acceptable
    }

    // ------------------------------------------------------------------
    // 5. COMPLETE TEST CLASS – all tests are now part of this file.
    // ------------------------------------------------------------------
}
