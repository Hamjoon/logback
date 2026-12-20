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
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link SaxEventInterpretationContext}.
 *
 * The tests are written using JUnit 4 and do **not** use any mocking framework.
 * Simple stub implementations of the required Logback interfaces are provided
 * inside the test class so that the production classes can be instantiated
 * without relying on the full Logback runtime.
 */
public class SaxEventInterpretationContextTest {

    /* -------------------------------------------------------------
     *  Helper / stub implementations
     * ------------------------------------------------------------- */

    /** Minimal {@link Context} implementation that stores properties in a map
     *  and records error/status messages via a very small {@link StatusManager}. */
    private static class SimpleContext implements Context {

        private final Map<String, String> properties = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return this; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Very small {@link StatusManager} that just records added {@link Status} objects. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        // The remaining methods are not needed for the current tests.
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status, int i, String s) {}
        @Override public void addInfo(String msg, int i) {}
        @Override public void addInfo(String msg, int i, String s) {}
        @Override public void addWarn(String msg, int i) {}
        @Override public void addWarn(String msg, int i, String s) {}
        @Override public void addError(String msg, int i) {}
        @Override public void addError(String msg, int i, String s) {}
        @Override public void addInfo(String msg, Throwable ex, int i) {}
        @Override public void addWarn(String msg, Throwable ex, int i) {}
        @Override public void addError(String msg, Throwable ex, int i) {}
        @Override public void addInfo(String msg, Throwable ex, int i, String s) {}
        @Override public void addWarn(String msg, Throwable ex, int i, String s) {}
        @Override public void addError(String msg, Throwable ex, int i, String s) {}
        @Override public void addInfo(String msg, int i, String s, Throwable ex) {}
        @Override public void addWarn(String msg, int i, String s, Throwable ex) {}
        @Override public void addError(String msg, int i, String s, Throwable ex) {}
        @Override public void addInfo(String msg, int i, String s, Throwable ex, String s2) {}
        @Override public void addWarn(String msg, int i, String s, Throwable ex, String s2) {}
        @Override public void addError(String msg, int i, String s, Throwable ex, String s2) {}
    }

    /** Minimal stub for {@link SaxEventInterpreter}. The constructor arguments are
     *  accepted but never used by the tests. */
    private static class DummySaxEventInterpreter extends SaxEventInterpreter {
        public DummySaxEventInterpreter(Context context) {
            super(context, null, null, null);
        }
    }

    /** Simple {@link Model} subclass that only uses the default constructor. */
    private static class SimpleModel extends Model {
        private static final long serialVersionUID = 1L;
        // No extra behaviour needed for the tests.
    }

    /* -------------------------------------------------------------
     *  1. List of public methods (extracted from the source)
     * ------------------------------------------------------------- */
    // Constructor:
    //   SaxEventInterpretationContext(Context context, SaxEventInterpreter saxEventInterpreter)
    // Methods:
    //   public SaxEventInterpreter getSaxEventInterpreter()
    //   public Model peekModel()
    //   public void pushModel(Model m)
    //   public boolean isModelStackEmpty()
    //   public Model popModel()
    //   public Stack<Model> getCopyOfModelStack()
    //   public String getProperty(String key)
    //   public Map<String, String> getCopyOfPropertyMap()
    //   public String subst(String value)

    /* -------------------------------------------------------------
     *  2. Basic functionality tests
     * ------------------------------------------------------------- */

    @Test
    public void testConstructorAndGetter() {
        SimpleContext ctx = new SimpleContext();
        DummySaxEventInterpreter interpreter = new DummySaxEventInterpreter(ctx);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx, interpreter);

        assertSame("Interpreter getter must return the same instance passed to ctor",
                interpreter, ic.getSaxEventInterpreter());
    }

    @Test
    public void testModelStackPushPeekPopAndEmptyCheck() {
        SimpleContext ctx = new SimpleContext();
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx,
                new DummySaxEventInterpreter(ctx));

        assertTrue("Stack must be empty initially", ic.isModelStackEmpty());
        assertNull("peekModel on empty stack must return null", ic.peekModel());

        Model m1 = new SimpleModel();
        ic.pushModel(m1);
        assertFalse("Stack must not be empty after push", ic.isModelStackEmpty());
        assertSame("peekModel must return the model that was just pushed", m1, ic.peekModel());

        Model popped = ic.popModel();
        assertSame("popModel must return the same model that was pushed", m1, popped);
        assertTrue("Stack must be empty after pop", ic.isModelStackEmpty());
    }

    @Test
    public void testPushNullModel() {
        SimpleContext ctx = new SimpleContext();
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx,
                new DummySaxEventInterpreter(ctx));

        ic.pushModel(null);
        assertFalse("Stack should not be empty after pushing null", ic.isModelStackEmpty());
        assertNull("peekModel should return null when the top element is null", ic.peekModel());
        assertNull("popModel should return null when the top element is null", ic.popModel());
        assertTrue("Stack must be empty after popping the null element", ic.isModelStackEmpty());
    }

    @Test
    public void testGetCopyOfModelStackIsIndependent() {
        SimpleContext ctx = new SimpleContext();
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx,
                new DummySaxEventInterpreter(ctx));

        Model mA = new SimpleModel();
        Model mB = new SimpleModel();
        ic.pushModel(mA);
        ic.pushModel(mB);

        Stack<Model> copy = ic.getCopyOfModelStack();
        assertEquals("Copy must contain the same number of elements as the original stack",
                2, copy.size());

        // The copy must be a different object
        assertNotSame("Copy must be a different Stack instance", copy, ic.getCopyOfModelStack());

        // Mutating the original stack must not affect the copy
        ic.popModel(); // removes mB
        assertEquals("Copy size must stay unchanged after original stack mutation", 2, copy.size());
        assertSame("Top element of copy must still be mB", mB, copy.peek());
    }

    @Test
    public void testGetPropertyDelegatesToContext() {
        SimpleContext ctx = new SimpleContext();
        ctx.putProperty("myKey", "myValue");
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx,
                new DummySaxEventInterpreter(ctx));

        assertEquals("getProperty must delegate to the underlying Context",
                "myValue", ic.getProperty("myKey"));
        assertNull("Unknown key must return null", ic.getProperty("unknown"));
    }

    @Test
    public void testGetCopyOfPropertyMapReturnsNullAsSpecified() {
        SimpleContext ctx = new SimpleContext();
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx,
                new DummySaxEventInterpreter(ctx));

        assertNull("The implementation returns null for getCopyOfPropertyMap()", ic.getCopyOfPropertyMap());
    }

    @Test
    public void testSubstReturnsNullForNullInput() {
        SimpleContext ctx = new SimpleContext();
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx,
                new DummySaxEventInterpreter(ctx));

        assertNull("subst(null) must return null", ic.subst(null));
    }

    /* -------------------------------------------------------------
     *  3. Edge‑case / exceptional scenario tests
     * ------------------------------------------------------------- */

    @Test(expected = java.util.EmptyStackException.class)
    public void testPopModelOnEmptyStackThrowsException() {
        SimpleContext ctx = new SimpleContext();
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx,
                new DummySaxEventInterpreter(ctx));

        // This should throw EmptyStackException
        ic.popModel();
    }

    @Test
    public void testSubstVariableResolution() {
        SimpleContext ctx = new SimpleContext();
        ctx.putProperty("host", "localhost");
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx,
                new DummySaxEventInterpreter(ctx));

        String input = "http://${host}:8080";
        String expected = "http://localhost:8080";

        assertEquals("subst must replace ${host} with the value from the Context",
                expected, ic.subst(input));
    }

    @Test
    public void testSubstWhenVariableIsUndefinedReturnsOriginalString() {
        SimpleContext ctx = new SimpleContext(); // no properties set
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx,
                new DummySaxEventInterpreter(ctx));

        String input = "value=${undefined}";
        // OptionHelper leaves the placeholder unchanged when it cannot resolve it
        assertEquals("When a variable cannot be resolved, subst should return the original string",
                input, ic.subst(input));
    }

    @Test
    public void testSubstHandlesScanExceptionGracefully() {
        SimpleContext ctx = new SimpleContext();
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx,
                new DummySaxEventInterpreter(ctx));

        // An input that triggers a ScanException inside OptionHelper (unclosed ${)
        String malformed = "prefix-${unclosed";
        String result = ic.subst(malformed);

        // According to the implementation, on exception the original value is returned
        assertEquals("On ScanException, subst must return the original value", malformed, result);

        // Verify that an error status was recorded
        List<Status> errors = ctx.getStatusManager().getCopyOfStatusList();
        assertFalse("An error status should have been added", errors.isEmpty());
        boolean containsMessage = errors.stream()
                .anyMatch(s -> s.getMessage().contains("Problem while parsing [" + malformed + "]"));
        assertTrue("The error status must contain the expected message", containsMessage);
    }

    /* -------------------------------------------------------------
     *  4. Helper method to retrieve recorded statuses (used above)
     * ------------------------------------------------------------- */
    private List<Status> getRecordedStatuses(SimpleContext ctx) {
        return ctx.getStatusManager().getCopyOfStatusList();
    }
}
