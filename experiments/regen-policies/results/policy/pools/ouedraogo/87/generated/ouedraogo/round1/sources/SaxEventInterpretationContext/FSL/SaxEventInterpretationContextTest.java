package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.Status;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.util.ScanException;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link SaxEventInterpretationContext}.
 *
 * The tests cover:
 * <ul>
 *   <li>construction and basic getters</li>
 *   <li>model‑stack manipulation (push, pop, peek, copy)</li>
 *   <li>property handling (delegation to {@link Context})</li>
 *   <li>the {@code subst} method – normal substitution, null handling and error handling</li>
 *   <li>the unsupported {@code addSubstitutionProperty} method</li>
 * </ul>
 */
public class SaxEventInterpretationContextTest {

    /**
     * Minimal {@link Context} implementation that stores properties in a map
     * and provides a very simple {@link StatusManager}.
     */
    private static class SimpleContext implements Context {
        private final Map<String, String> properties = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { throw new UnsupportedOperationException(); }
        @Override public void putObject(String key, Object value) { throw new UnsupportedOperationException(); }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { throw new UnsupportedOperationException(); }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { throw new UnsupportedOperationException(); }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { throw new UnsupportedOperationException(); }
    }

    /** Very small {@link StatusManager} that just records added {@link Status} objects. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        // The real interface contains many more methods; they are not needed for the tests.
        public List<Status> getStatuses() { return Collections.unmodifiableList(statuses); }
    }

    /** Minimal stub for {@link SaxEventInterpreter}. All arguments may be {@code null} because the test
     * only checks that the reference is stored and returned. */
    private static class SimpleSaxEventInterpreter extends SaxEventInterpreter {
        public SimpleSaxEventInterpreter(Context ctx) {
            super(ctx, null, null, Collections.emptyList());
        }
    }

    /** Helper to create a fresh test fixture. */
    private SaxEventInterpretationContext createContext() {
        SimpleContext ctx = new SimpleContext();
        SimpleSaxEventInterpreter interpreter = new SimpleSaxEventInterpreter(ctx);
        return new SaxEventInterpretationContext(ctx, interpreter);
    }

    @Test
    public void constructorAndGetterWork() {
        SimpleContext ctx = new SimpleContext();
        SimpleSaxEventInterpreter interpreter = new SimpleSaxEventInterpreter(ctx);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx, interpreter);
        assertSame("getSaxEventInterpreter must return the instance supplied to the constructor",
                interpreter, ic.getSaxEventInterpreter());
        assertSame("Context stored in the base class must be the one supplied",
                ctx, ic.getContext());
    }

    @Test
    public void modelStackBasicOperations() {
        SaxEventInterpretationContext ic = createContext();
        assertTrue("Initially the model stack must be empty", ic.isModelStackEmpty());
        assertNull("peekModel on empty stack must return null", ic.peekModel());

        Model m1 = new Model();
        Model m2 = new Model();

        ic.pushModel(m1);
        assertFalse("Stack must not be empty after push", ic.isModelStackEmpty());
        assertSame("peekModel must return the last pushed model", m1, ic.peekModel());

        ic.pushModel(m2);
        assertSame("peekModel must now return the second model", m2, ic.peekModel());

        // pop should return models in LIFO order
        Model popped = ic.popModel();
        assertSame("popModel must return the last pushed model", m2, popped);
        assertSame("After popping, peekModel must return the previous model", m1, ic.peekModel());

        // final pop leaves the stack empty
        ic.popModel();
        assertTrue("Stack must be empty after popping all models", ic.isModelStackEmpty());
        assertNull("peekModel must return null on empty stack again", ic.peekModel());
    }

    @Test
    public void getCopyOfModelStackReturnsIndependentCopy() {
        SaxEventInterpretationContext ic = createContext();
        Model m1 = new Model();
        Model m2 = new Model();
        ic.pushModel(m1);
        ic.pushModel(m2);

        Stack<Model> copy = ic.getCopyOfModelStack();
        assertEquals("Copy must have same size as original", 2, copy.size());
        assertSame("Top element of copy must be same as original top", m2, copy.peek());

        // Mutating the copy must not affect the original stack
        copy.pop();
        assertEquals("Original stack size must stay unchanged after mutating the copy", 2, ic.getCopyOfModelStack().size());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void addSubstitutionPropertyThrows() {
        SaxEventInterpretationContext ic = createContext();
        ic.addSubstitutionProperty("key", "value");
    }

    @Test
    public void getPropertyDelegatesToContext() {
        SimpleContext ctx = new SimpleContext();
        ctx.putProperty("myKey", "myValue");
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx, new SimpleSaxEventInterpreter(ctx));

        assertEquals("getProperty must return the value stored in the underlying Context",
                "myValue", ic.getProperty("myKey"));
        assertNull("Unknown keys must return null", ic.getProperty("unknown"));
    }

    @Test
    public void getCopyOfPropertyMapReturnsNullByDesign() {
        SaxEventInterpretationContext ic = createContext();
        assertNull("Method is deliberately unimplemented and must return null", ic.getCopyOfPropertyMap());
    }

    @Test
    public void substHandlesNullInput() {
        SaxEventInterpretationContext ic = createContext();
        assertNull("subst(null) must return null", ic.subst(null));
    }

    @Test
    public void substPerformsVariableReplacementUsingContextProperties() {
        SimpleContext ctx = new SimpleContext();
        ctx.putProperty("host", "localhost");
        ctx.putProperty("port", "8080");
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx, new SimpleSaxEventInterpreter(ctx));

        String input = "http://${host}:${port}/api";
        String expected = "http://localhost:8080/api";

        assertEquals("subst must replace ${...} placeholders with Context properties", expected, ic.subst(input));
    }

    @Test
    public void substReturnsOriginalWhenOptionHelperThrowsScanException() {
        // An unclosed variable expression triggers a ScanException inside OptionHelper.substVars
        SaxEventInterpretationContext ic = createContext();
        String malformed = "value-${unclosed";
        // The method should swallow the exception and return the original string
        assertEquals("When substitution fails, the original value must be returned", malformed, ic.subst(malformed));
    }

    @Test
    public void substReturnsOriginalWhenOptionHelperThrowsIllegalArgumentException() {
        // OptionHelper throws IllegalArgumentException for a null PropertyContainer – we can simulate it
        // by passing a context that itself throws when getProperty is called.
        Context badContext = new Context() {
            @Override public StatusManager getStatusManager() { return new SimpleStatusManager(); }
            @Override public Object getObject(String key) { return null; }
            @Override public void putObject(String key, Object value) { }
            @Override public String getProperty(String key) { throw new IllegalArgumentException("forced"); }
            @Override public void putProperty(String key, String value) { }
            @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
            @Override public String getName() { return "bad"; }
            @Override public void setName(String name) { }
            @Override public long getBirthTime() { return 0L; }
            @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
            @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
            @Override public ExecutorService getExecutorService() { return null; }
            @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
            @Override public void setSequenceNumberGenerator(SequenceNumberGenerator seq) { }
            @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
            @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
        };
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(badContext, new SimpleSaxEventInterpreter(badContext));

        String input = "value-${any}";
        // Because the underlying substitution throws IllegalArgumentException, the original value must be returned.
        assertEquals("When substitution throws IllegalArgumentException, the original value must be returned",
                input, ic.subst(input));
    }
}
