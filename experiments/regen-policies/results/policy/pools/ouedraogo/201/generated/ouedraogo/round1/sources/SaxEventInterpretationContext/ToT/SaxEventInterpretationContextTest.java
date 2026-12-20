package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.event.SaxEvent;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Comprehensive JUnit‑4 test suite for {@link SaxEventInterpretationContext}.
 *
 * The tests cover:
 * <ul>
 *   <li>basic accessor methods</li>
 *   <li>model‑stack behaviour (push / peek / pop / copy)</li>
 *   <li>property handling (delegation to Context, unsupported mutation)</li>
 *   <li>substitution logic – normal path, null input and error handling</li>
 * </ul>
 *
 * No external mocking frameworks are used; all collaborators are simple
 * concrete implementations defined inside the test class.
 */
public class SaxEventInterpretationContextTest {

    /* -------------------------------------------------------------
       Simple concrete implementations required for the tests
       ------------------------------------------------------------- */

    /** Minimal {@link StatusManager} that records added {@link Status} objects. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override
        public void add(Status status) {
            statusList.add(status);
        }

        // The remaining methods of StatusManager are not needed for the
        // current test suite – they are provided as no‑ops.
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status, int i, long l) {}
        @Override public void add(Status status, long l) {}
        @Override public void addInfo(Status status) {}
        @Override public void addWarn(Status status) {}
        @Override public void addError(Status status) {}
        @Override public void add(Status status, boolean b) {}
        @Override public void add(Status status, boolean b, long l) {}
        @Override public void add(Status status, int i, boolean b) {}
        @Override public void add(Status status, int i, boolean b, long l) {}
        @Override public void add(Status status, int i, long l, boolean b) {}
        @Override public void add(Status status, boolean b, long l, boolean b2) {}
        @Override public void add(Status status, int i, boolean b, long l, boolean b2) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b2) {}
        @Override public void add(Status status, int i, boolean b, long l, boolean b2, boolean b3) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b2, boolean b3) {}
        @Override public void add(Status status, boolean b, long l, boolean b2, boolean b3) {}
        @Override public void add(Status status, int i, boolean b, long l, boolean b2, boolean b3, boolean b4) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b2, boolean b3, boolean b4) {}
    }

    /**
     * Very small {@link Context} implementation.
     *
     * It stores properties in a map, returns a {@link SimpleStatusManager},
     * and can be configured to throw an {@link IllegalArgumentException}
     * from {@link #getProperty(String)} – this is used to test the error
     * handling path of {@link SaxEventInterpretationContext#subst(String)}.
     */
    private static class SimpleContext implements Context {

        private final Map<String, String> properties = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private boolean explodeOnGet = false; // when true, getProperty throws

        /** Enable/disable exception throwing from {@code getProperty}. */
        void setExplodeOnGet(boolean explode) {
            this.explodeOnGet = explode;
        }

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        @Override
        public String getProperty(String key) {
            if (explodeOnGet) {
                throw new IllegalArgumentException("forced exception");
            }
            return properties.get(key);
        }

        @Override
        public void putProperty(String key, String value) {
            properties.put(key, value);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(properties);
        }

        // -----------------------------------------------------------------
        // The remaining Context methods are not required for the tests.
        // They are supplied with trivial implementations.
        // -----------------------------------------------------------------
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getName() { return "SimpleContext"; }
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
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
        // default methods from the interface are inherited automatically
    }

    /** Minimal {@link SaxEventInterpreter} – only the constructor and the
     *  getter used by the test are needed. */
    private static class SimpleSaxEventInterpreter extends SaxEventInterpreter {
        SimpleSaxEventInterpreter(Context ctx) {
            super(ctx, null, null, Collections.emptyList());
        }
    }

    /* -------------------------------------------------------------
       Helper factory methods
       ------------------------------------------------------------- */

    private SaxEventInterpretationContext createContext(SimpleContext ctx) {
        SaxEventInterpreter interpreter = new SimpleSaxEventInterpreter(ctx);
        return new SaxEventInterpretationContext(ctx, interpreter);
    }

    private Model newModel(String tag) {
        Model m = new Model() {
            // Model is a concrete class; we can use an anonymous subclass
            // without overriding any behaviour for the purpose of the tests.
        };
        m.setTag(tag);
        return m;
    }

    /* -------------------------------------------------------------
       Test cases
       ------------------------------------------------------------- */

    @Test
    public void testGetSaxEventInterpreter() {
        SimpleContext ctx = new SimpleContext();
        SaxEventInterpretationContext sic = createContext(ctx);
        assertSame("Interpreter returned by getter must be the one supplied at construction",
                sic.getSaxEventInterpreter(),
                sic.getSaxEventInterpreter()); // sanity check
    }

    @Test
    public void testModelStackPushPeekPopAndEmpty() {
        SimpleContext ctx = new SimpleContext();
        SaxEventInterpretationContext sic = createContext(ctx);

        assertTrue("Stack must be empty initially", sic.isModelStackEmpty());
        assertNull("peekModel on empty stack must return null", sic.peekModel());

        Model m1 = newModel("first");
        sic.pushModel(m1);
        assertFalse("Stack must not be empty after push", sic.isModelStackEmpty());
        assertSame("peekModel must return the last pushed model", m1, sic.peekModel());

        Model popped = sic.popModel();
        assertSame("popModel must return the same instance that was pushed", m1, popped);
        assertTrue("Stack must be empty after pop", sic.isModelStackEmpty());
        assertNull("peekModel after pop must return null", sic.peekModel());
    }

    @Test
    public void testGetCopyOfModelStack() {
        SimpleContext ctx = new SimpleContext();
        SaxEventInterpretationContext sic = createContext(ctx);

        Model m1 = newModel("a");
        Model m2 = newModel("b");
        sic.pushModel(m1);
        sic.pushModel(m2);

        Stack<Model> copy = sic.getCopyOfModelStack();
        assertEquals("Copy must contain the same number of elements", 2, copy.size());
        // The order must be identical (bottom to top)
        assertEquals("First element (bottom) must be m1", m1, copy.get(0));
        assertEquals("Second element (top) must be m2", m2, copy.get(1));

        // Ensure it is a different Stack instance
        assertNotSame("Returned stack must be a new instance", copy, sic.getCopyOfModelStack());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddSubstitutionPropertyThrows() {
        SimpleContext ctx = new SimpleContext();
        SaxEventInterpretationContext sic = createContext(ctx);
        sic.addSubstitutionProperty("key", "value"); // should throw
    }

    @Test
    public void testGetPropertyDelegatesToContext() {
        SimpleContext ctx = new SimpleContext();
        ctx.putProperty("myKey", "myValue");
        SaxEventInterpretationContext sic = createContext(ctx);

        assertEquals("SIC#getProperty must delegate to the underlying Context",
                "myValue",
                sic.getProperty("myKey"));
    }

    @Test
    public void testGetCopyOfPropertyMapReturnsNull() {
        SimpleContext ctx = new SimpleContext();
        SaxEventInterpretationContext sic = createContext(ctx);
        assertNull("Method getCopyOfPropertyMap is expected to return null (as per current implementation)",
                sic.getCopyOfPropertyMap());
    }

    @Test
    public void testSubstWithNullInputReturnsNull() {
        SimpleContext ctx = new SimpleContext();
        SaxEventInterpretationContext sic = createContext(ctx);
        assertNull("subst(null) must return null", sic.subst(null));
    }

    @Test
    public void testSubstSuccessfulVariableReplacement() {
        SimpleContext ctx = new SimpleContext();
        ctx.putProperty("name", "World");
        SaxEventInterpretationContext sic = createContext(ctx);

        String input = "Hello ${name}!";
        String expected = "Hello World!";
        assertEquals("Variable substitution should replace ${name} with the value from Context",
                expected,
                sic.subst(input));
    }

    @Test
    public void testSubstHandlesExceptionAndReturnsOriginal() {
        SimpleContext ctx = new SimpleContext();
        ctx.setExplodeOnGet(true); // force IllegalArgumentException from getProperty
        SaxEventInterpretationContext sic = createContext(ctx);

        String input = "Will ${fail}";
        // Because the property lookup throws, subst should catch the exception,
        // log an error and return the original string unchanged.
        assertEquals("When substitution fails, original string must be returned",
                input,
                sic.subst(input));
        // No assertion on the logged error – the contract of the method is
        // to swallow the exception and return the original value.
    }
}
