package ch.qos.logback.core.pattern;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.pattern.PostCompileProcessor;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Unit tests for {@link PatternLayoutBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>Effective converter map merging (default, context, instance maps)</li>
 *   <li>Successful start (pattern parsing, compilation, converter chain execution)</li>
 *   <li>Error handling when pattern parsing fails</li>
 *   <li>Presentation header handling (outputPatternAsHeader flag)</li>
 *   <li>toString representation</li>
 *   <li>Post‑compile processor invocation</li>
 *   <li>writeLoopOnConverters logic</li>
 * </ul>
 *
 * A minimal concrete subclass {@code SimplePatternLayout} is used to
 * instantiate the abstract class.  A simple {@code DummyMsgConverter}
 * implements the {@link Converter} contract and is referenced in the
 * default converter map.
 */
public class PatternLayoutBaseTest {

    /**
     * Minimal {@link Context} implementation that only supports the
     * features required by the tests: object storage and a
     * {@link StatusManager} that records added {@link Status} objects.
     */
    static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }

        @Override public Object getObject(String key) { return objectMap.get(key); }

        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        // -----------------------------------------------------------------
        // The remaining Context methods are not needed for the current tests.
        // They are implemented as no‑op or simple stubs.
        // -----------------------------------------------------------------
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "SimpleContext"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /**
     * Simple {@link StatusManager} that records every added {@link Status}
     * in a list for later inspection.
     */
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

    /**
     * A dummy converter used in the tests. It simply writes the event
     * (a {@link String}) to the supplied {@link StringBuilder}.
     */
    public static class DummyMsgConverter extends Converter<String> {

        @Override
        public String convert(String event) {
            return event;
        }

        @Override
        public void write(StringBuilder buf, String event) {
            buf.append(event);
        }
    }

    /**
     * Concrete subclass of {@link PatternLayoutBase} that supplies a
     * default converter map containing the {@code %msg} conversion word.
     */
    static class SimplePatternLayout extends PatternLayoutBase<String> {

        @Override
        public Map<String, String> getDefaultConverterMap() {
            Map<String, String> map = new HashMap<>();
            map.put("msg", DummyMsgConverter.class.getName());
            return map;
        }

        // expose the protected {@code setContextForConverters} for testing
        public void exposeSetContextForConverters(Converter<String> head) {
            setContextForConverters(head);
        }
    }

    /**
     * Verifies that {@code getEffectiveConverterMap()} correctly merges
     * the default map, the context map and the instance map in the proper
     * order (instance map wins over context map which wins over default map).
     */
    @Test
    public void testEffectiveConverterMapMerging() {
        SimplePatternLayout layout = new SimplePatternLayout();

        // default map contains "msg"
        Map<String, String> defaultMap = layout.getDefaultConverterMap();
        assertTrue(defaultMap.containsKey("msg"));

        // add a context specific mapping that overrides "msg"
        SimpleContext ctx = new SimpleContext();
        Map<String, String> contextMap = new HashMap<>();
        contextMap.put("msg", "com.example.DoesNotExist"); // deliberately bogus
        ctx.putObject(CoreConstants.PATTERN_RULE_REGISTRY, contextMap);
        layout.setContext(ctx);

        // add an instance specific mapping that overrides both
        layout.getInstanceConverterMap().put("msg", DummyMsgConverter.class.getName());

        Map<String, String> effective = layout.getEffectiveConverterMap();

        // the instance map value must be present
        assertEquals(DummyMsgConverter.class.getName(), effective.get("msg"));
    }

    /**
     * Tests a successful {@code start()} execution path:
     * <ul>
     *   <li>Pattern is parsed and compiled.</li>
     *   <li>The converter chain is stored in {@code head}.</li>
     *   <li>{@code writeLoopOnConverters()} produces the expected output.</li>
     * </ul>
     */
    @Test
    public void testStartSuccessAndWriteLoop() {
        SimplePatternLayout layout = new SimplePatternLayout();
        layout.setContext(new SimpleContext());
        layout.setPattern("%msg"); // uses the dummy converter

        layout.start();
        assertTrue(layout.isStarted());

        // The head should be an instance of DummyMsgConverter
        assertNotNull(layout.head);
        assertTrue(layout.head instanceof DummyMsgConverter);

        // Verify that the write loop concatenates the event string
        String event = "HelloWorld";
        String result = layout.writeLoopOnConverters(event);
        assertEquals(event, result);
    }

    /**
     * Ensures that a {@link ScanException} during pattern parsing results
     * in an {@link ErrorStatus} being added to the context's {@link StatusManager}.
     */
    @Test
    public void testStartWithInvalidPatternAddsErrorStatus() {
        SimplePatternLayout layout = new SimplePatternLayout();
        SimpleContext ctx = new SimpleContext();
        layout.setContext(ctx);

        // "%unknown" is not present in the default map and will cause a ScanException
        layout.setPattern("%unknown");

        layout.start();

        // Layout should not be marked as started
        assertFalse(layout.isStarted());

        // An ErrorStatus must have been recorded
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertFalse(statuses.isEmpty());
        boolean foundError = false;
        for (Status s : statuses) {
            if (s instanceof ErrorStatus && s.getMessage().contains("%unknown")) {
                foundError = true;
                break;
            }
        }
        assertTrue("Expected an ErrorStatus for the invalid pattern", foundError);
    }

    /**
     * Verifies the behaviour of {@code getPresentationHeader()} when the
     * {@code outputPatternAsHeader} flag is toggled.
     */
    @Test
    public void testPresentationHeaderFlag() {
        SimplePatternLayout layout = new SimplePatternLayout();
        layout.setPattern("myPattern");

        // default: flag off → delegate to super (which returns null)
        assertNull(layout.getPresentationHeader());

        // turn flag on
        layout.setOutputPatternAsHeader(true);
        assertEquals(layout.getPresentationHeaderPrefix() + "myPattern", layout.getPresentationHeader());
    }

    /**
     * Checks the {@code toString()} implementation.
     */
    @Test
    public void testToStringRepresentation() {
        SimplePatternLayout layout = new SimplePatternLayout();
        layout.setPattern("%msg");
        String s = layout.toString();
        assertTrue(s.contains(PatternLayoutBaseTest.SimplePatternLayout.class.getName()));
        assertTrue(s.contains("%msg"));
    }

    /**
     * Validates that a {@link PostCompileProcessor} is invoked during {@code start()}.
     */
    @Test
    public void testPostCompileProcessorInvocation() {
        SimplePatternLayout layout = new SimplePatternLayout();
        layout.setContext(new SimpleContext());
        layout.setPattern("%msg");

        final boolean[] called = { false };
        PostCompileProcessor<String> processor = new PostCompileProcessor<String>() {
            @Override
            public void process(Context context, Converter<String> head) {
                called[0] = true;
                // sanity check: head must not be null
                assertNotNull(head);
            }
        };
        layout.setPostCompileProcessor(processor);
        layout.start();

        assertTrue("PostCompileProcessor should have been called", called[0]);
    }

    /**
     * Tests the protected {@code setContextForConverters} method via a
     * subclass‑exposed wrapper.
     */
    @Test
    public void testSetContextForConvertersProtectedMethod() {
        SimplePatternLayout layout = new SimplePatternLayout();
        SimpleContext ctx = new SimpleContext();
        layout.setContext(ctx);

        DummyMsgConverter converter = new DummyMsgConverter();
        // invoke the protected method through the public wrapper
        layout.exposeSetContextForConverters(converter);

        // No exception means the method behaved as expected (it simply
        // forwards to ConverterUtil which we cannot verify directly).
    }

    /**
     * Confirms that {@code getInstanceConverterMap()} returns the mutable map
     * used internally.
     */
    @Test
    public void testGetInstanceConverterMapIsMutable() {
        SimplePatternLayout layout = new SimplePatternLayout();
        Map<String, String> map = layout.getInstanceConverterMap();
        map.put("testKey", "testValue");
        assertEquals("testValue", layout.getInstanceConverterMap().get("testKey"));
    }

    /**
     * Verifies that {@code getPresentationHeaderPrefix()} returns the
     * constant defined in {@link CoreConstants}.
     */
    @Test
    public void testPresentationHeaderPrefix() {
        SimplePatternLayout layout = new SimplePatternLayout();
        assertEquals(CoreConstants.EMPTY_STRING, layout.getPresentationHeaderPrefix());
    }
}
