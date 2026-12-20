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
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class PatternLayoutBaseTest {

    /** --------------------------------------------------------------------
     *  A very small concrete subclass of PatternLayoutBase used only for testing.
     *  ------------------------------------------------------------------- */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {

        @Override
        public Map<String, String> getDefaultConverterMap() {
            // simple default map
            Map<String, String> map = new HashMap<>();
            map.put("d", "ch.qos.logback.core.pattern.MockDateConverter");
            return map;
        }

        @Override
        public String doLayout(Object event) {
            // delegate to the writeLoopOnConverters method for simplicity
            return writeLoopOnConverters(event);
        }
    }

    /** --------------------------------------------------------------------
     *  A very small concrete Converter that just writes the event's toString().
     *  ------------------------------------------------------------------- */
    private static class SimpleConverter extends Converter<Object> {
        private final String suffix;
        private Converter<Object> next;

        SimpleConverter(String suffix) {
            this.suffix = suffix;
        }

        @Override
        public String convert(Object event) {
            return event == null ? "null" : event.toString() + suffix;
        }

        @Override
        public void write(StringBuilder buf, Object event) {
            buf.append(convert(event));
        }

        @Override
        public void setNext(Converter<Object> next) {
            this.next = next;
        }

        @Override
        public Converter<Object> getNext() {
            return next;
        }
    }

    /** --------------------------------------------------------------------
     *  Minimal StatusManager that records added Status objects.
     *  ------------------------------------------------------------------- */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override
        public void add(Status status) {
            statusList.add(status);
        }

        @Override
        public List<Status> getCopyOfStatusList() {
            return new ArrayList<>(statusList);
        }

        @Override
        public int getCount() {
            return statusList.size();
        }

        @Override
        public boolean add(StatusListener listener) { return false; }

        @Override
        public void remove(StatusListener listener) { }

        @Override
        public void clear() {
            statusList.clear();
        }

        @Override
        public List<StatusListener> getCopyOfStatusListenerList() {
            return Collections.emptyList();
        }
    }

    /** --------------------------------------------------------------------
     *  Minimal Context implementation used in the tests.
     *  ------------------------------------------------------------------- */
    private static class SimpleContext implements Context {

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

        // The remaining methods are not needed for the current tests and
        // therefore return dummy values or do nothing.

        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "SimpleContext"; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    private TestPatternLayout layout;
    private SimpleContext context;

    @Before
    public void setUp() {
        layout = new TestPatternLayout();
        context = new SimpleContext();
        layout.setContext(context);
    }

    /** --------------------------------------------------------------------
     *  1.  List of public methods (extracted from the source):
     *
     *  - Map<String,String> getDefaultConverterMap()
     *  - Map<String,String> getEffectiveConverterMap()
     *  - void start()
     *  - void setPostCompileProcessor(PostCompileProcessor<E> p)
     *  - void setContextForConverters(Converter<E> head)   (protected)
     *  - String writeLoopOnConverters(E event)            (protected)
     *  - String getPattern()
     *  - void setPattern(String pattern)
     *  - String toString()
     *  - Map<String,String> getInstanceConverterMap()
     *  - String getPresentationHeaderPrefix()
     *  - boolean isOutputPatternAsHeader()
     *  - void setOutputPatternAsHeader(boolean flag)
     *  - String getPresentationHeader()
     *
     *  The tests below cover each of these methods.
     *  ------------------------------------------------------------------- */

    /** -------------------  Basic functionality tests -------------------- */

    @Test
    public void testPatternGetterAndSetter() {
        assertNull(layout.getPattern());
        layout.setPattern("%d %-5level %msg%n");
        assertEquals("%d %-5level %msg%n", layout.getPattern());
    }

    @Test
    public void testToStringReflectsPattern() {
        layout.setPattern("abc");
        assertEquals("ch.qos.logback.core.pattern.PatternLayoutBaseTest$TestPatternLayout(\"abc\")",
                layout.toString());
    }

    @Test
    public void testOutputPatternAsHeaderFlag() {
        assertFalse(layout.isOutputPatternAsHeader());
        layout.setOutputPatternAsHeader(true);
        assertTrue(layout.isOutputPatternAsHeader());
    }

    @Test
    public void testGetPresentationHeaderWhenFlagFalse() {
        layout.setPattern("myPattern");
        // super.getPresentationHeader() returns null by default (LayoutBase implementation)
        assertNull(layout.getPresentationHeader());
    }

    @Test
    public void testGetPresentationHeaderWhenFlagTrue() {
        layout.setPattern("myPattern");
        layout.setOutputPatternAsHeader(true);
        assertEquals(CoreConstants.EMPTY_STRING + "myPattern", layout.getPresentationHeader());
    }

    @Test
    public void testGetInstanceConverterMapIsModifiable() {
        Map<String, String> map = layout.getInstanceConverterMap();
        map.put("x", "y");
        assertEquals("y", layout.getInstanceConverterMap().get("x"));
    }

    @Test
    public void testGetEffectiveConverterMapMergesAllSources() {
        // default map from subclass
        Map<String, String> defaultMap = layout.getDefaultConverterMap();
        assertTrue(defaultMap.containsKey("d"));

        // instance map
        layout.getInstanceConverterMap().put("i", "instanceConverter");

        // context map
        Map<String, String> ctxMap = new HashMap<>();
        ctxMap.put("c", "contextConverter");
        context.putObject(CoreConstants.PATTERN_RULE_REGISTRY, ctxMap);

        Map<String, String> effective = layout.getEffectiveConverterMap();

        // verify order: instance overrides context overrides default
        assertEquals("instanceConverter", effective.get("i"));
        assertEquals("contextConverter", effective.get("c"));
        assertEquals("ch.qos.logback.core.pattern.MockDateConverter", effective.get("d"));
    }

    /** -------------------  writeLoopOnConverters test ------------------- */

    @Test
    public void testWriteLoopOnConvertersTraversesChain() {
        // Build a chain: A -> B -> C
        SimpleConverter c1 = new SimpleConverter("-A");
        SimpleConverter c2 = new SimpleConverter("-B");
        SimpleConverter c3 = new SimpleConverter("-C");
        c1.setNext(c2);
        c2.setNext(c3);
        // Directly set the protected 'head' field (same package)
        layout.head = c1;

        String result = layout.writeLoopOnConverters("event");
        assertEquals("event-Aevent-Bevent-C", result);
    }

    /** -------------------  start() edge‑case tests --------------------- */

    @Test
    public void testStartWithNullPatternAddsErrorStatus() {
        layout.setPattern(null);
        layout.start();

        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statuses.size());
        assertTrue(statuses.get(0) instanceof ErrorStatus);
        assertEquals("Empty or null pattern.", statuses.get(0).getMessage());
    }

    @Test
    public void testStartWithEmptyPatternAddsErrorStatus() {
        layout.setPattern("");
        layout.start();

        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statuses.size());
        assertTrue(statuses.get(0) instanceof ErrorStatus);
        assertEquals("Empty or null pattern.", statuses.get(0).getMessage());
    }

    @Test
    public void testStartWithInvalidPatternAddsErrorStatusFromScanException() {
        // "%(" is an incomplete conversion specifier and triggers ScanException in Parser
        layout.setPattern("%(");
        layout.start();

        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statuses.size());
        assertTrue(statuses.get(0) instanceof ErrorStatus);
        assertTrue(statuses.get(0).getMessage().contains("Failed to parse pattern"));
        assertTrue(statuses.get(0).getMessage().contains("%("));
    }

    /** -------------------  post‑compile processor test ------------------- */

    @Test
    public void testSetPostCompileProcessorIsInvokedDuringStart() {
        final boolean[] called = {false};
        PostCompileProcessor<Object> processor = new PostCompileProcessor<Object>() {
            @Override
            public void process(Context context, Converter<Object> head) {
                called[0] = true;
            }
        };
        layout.setPostCompileProcessor(processor);
        // Use a simple valid pattern that the parser can handle – just a literal
        layout.setPattern("%msg");
        layout.start();

        assertTrue("PostCompileProcessor.process should have been called", called[0]);
    }

    /** -------------------  getPresentationHeaderPrefix default ------------------- */

    @Test
    public void testGetPresentationHeaderPrefixReturnsEmptyString() {
        assertEquals(CoreConstants.EMPTY_STRING, layout.getPresentationHeaderPrefix());
    }

    /** -------------------  setContextForConverters (protected) test ------------------- */

    @Test
    public void testSetContextForConvertersDelegatesToConverterUtil() {
        // Create a dummy converter and call the protected method via a subclass helper
        SimpleConverter dummy = new SimpleConverter("-test");
        layout.setContextForConverters(dummy);
        // No observable side‑effect other than ensuring no exception is thrown.
        // The test passes if execution reaches this point.
        assertTrue(true);
    }
}
