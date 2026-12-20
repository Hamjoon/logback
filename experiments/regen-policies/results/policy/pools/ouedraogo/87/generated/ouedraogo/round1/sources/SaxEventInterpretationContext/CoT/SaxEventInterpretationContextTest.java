package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class SaxEventInterpretationContextTest {

    /** -----------------------------------------------------------
     *  Simple in‑memory implementation of {@link Context} used only for
     *  the purpose of these unit tests.  It stores properties in a map
     *  and deliberately throws an {@link IllegalArgumentException} when
     *  the property key is the literal string “bad”.  This behaviour
     *  allows us to verify the exception‑handling path inside
     *  {@link SaxEventInterpretationContext#subst(String)}.
     *  ----------------------------------------------------------- */
    private static class SimpleContext implements Context {
        private final Map<String, String> props = new HashMap<>();

        @Override public String getProperty(String key) {
            if ("bad".equals(key)) {
                throw new IllegalArgumentException("bad key");
            }
            return props.get(key);
        }

        @Override public void putProperty(String key, String value) { props.put(key, value); }

        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(props); }

        // -----------------------------------------------------------------
        // The remaining methods of the Context interface are not required
        // for the tests – they are implemented as no‑ops or return null.
        // -----------------------------------------------------------------
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public ReentrantLock getConfigurationLock() { return null; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** -----------------------------------------------------------
     *  Helper method that creates a fresh {@link SaxEventInterpretationContext}
     *  with a clean {@link SimpleContext}.  The {@code interpreter}
     *  argument may be {@code null} because the class under test does not
     *  require a non‑null interpreter for any of the exercised behaviour.
     *  ----------------------------------------------------------- */
    private SaxEventInterpretationContext newContext(Context ctx, SaxEventInterpreter interpreter) {
        return new SaxEventInterpretationContext(ctx, interpreter);
    }

    // -----------------------------------------------------------------
    // 1. Constructor & basic getters
    // -----------------------------------------------------------------
    @Test
    public void constructor_initialisesFields() {
        SimpleContext ctx = new SimpleContext();
        SaxEventInterpretationContext ictx = newContext(ctx, null);
        assertSame("Context should be stored", ctx, ictx.getContext());
        assertNull("Interpreter was passed as null", ictx.getSaxEventInterpreter());
    }

    // -----------------------------------------------------------------
    // 2. getSaxEventInterpreter – null & non‑null scenarios
    // -----------------------------------------------------------------
    @Test
    public void getSaxEventInterpreter_returnsSameInstance() {
        SimpleContext ctx = new SimpleContext();
        // Minimal concrete subclass – we never invoke its behaviour.
        SaxEventInterpreter dummy = new SaxEventInterpreter(null, null, null, null) {};
        SaxEventInterpretationContext ictx = newContext(ctx, dummy);
        assertSame("Should return the interpreter supplied at construction", dummy,
                ictx.getSaxEventInterpreter());
    }

    // -----------------------------------------------------------------
    // 3. Model stack handling
    // -----------------------------------------------------------------
    @Test
    public void peekModel_returnsNullWhenStackEmpty() {
        SaxEventInterpretationContext ictx = newContext(new SimpleContext(), null);
        assertNull("peekModel should return null on empty stack", ictx.peekModel());
    }

    @Test
    public void pushAndPeekModel_workTogether() {
        SaxEventInterpretationContext ictx = newContext(new SimpleContext(), null);
        Model m = new Model();
        ictx.pushModel(m);
        assertSame("peekModel should return the model that was pushed", m, ictx.peekModel());
    }

    @Test
    public void isModelStackEmpty_reflectsStackState() {
        SaxEventInterpretationContext ictx = newContext(new SimpleContext(), null);
        assertTrue("Stack should be empty initially", ictx.isModelStackEmpty());
        ictx.pushModel(new Model());
        assertFalse("Stack should not be empty after push", ictx.isModelStackEmpty());
    }

    @Test
    public void popModel_returnsPushedModel() {
        SaxEventInterpretationContext ictx = newContext(new SimpleContext(), null);
        Model m = new Model();
        ictx.pushModel(m);
        Model popped = ictx.popModel();
        assertSame("popModel should return the same instance that was pushed", m, popped);
        assertTrue("Stack should be empty after pop", ictx.isModelStackEmpty());
    }

    @Test
    public void popModel_onEmptyStack_throwsEmptyStackException() {
        SaxEventInterpretationContext ictx = newContext(new SimpleContext(), null);
        try {
            ictx.popModel();
            fail("Expected EmptyStackException");
        } catch (EmptyStackException expected) {
            // success
        }
    }

    @Test
    public void getCopyOfModelStack_isIndependentFromOriginal() {
        SaxEventInterpretationContext ictx = newContext(new SimpleContext(), null);
        Model m1 = new Model();
        Model m2 = new Model();
        ictx.pushModel(m1);
        ictx.pushModel(m2);
        Stack<Model> copy = ictx.getCopyOfModelStack();
        assertEquals("Copy should have same size", 2, copy.size());
        assertSame("Top element of copy should be m2", m2, copy.peek());
        // mutate copy and verify original unchanged
        copy.pop();
        assertEquals("Original stack size should remain 2 after mutating copy", 2, ictx.getCopyOfModelStack().size());
    }

    // -----------------------------------------------------------------
    // 4. addSubstitutionProperty – unsupported operation
    // -----------------------------------------------------------------
    @Test
    public void addSubstitutionProperty_throwsUnsupportedOperationException() {
        SaxEventInterpretationContext ictx = newContext(new SimpleContext(), null);
        try {
            ictx.addSubstitutionProperty("key", "value");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // success
        }
    }

    // -----------------------------------------------------------------
    // 5. Property handling – delegation to Context
    // -----------------------------------------------------------------
    @Test
    public void getProperty_delegatesToContext() {
        SimpleContext ctx = new SimpleContext();
        ctx.putProperty("myKey", "myValue");
        SaxEventInterpretationContext ictx = newContext(ctx, null);
        assertEquals("Should retrieve property from underlying context", "myValue", ictx.getProperty("myKey"));
        assertNull("Non‑existent key should return null", ictx.getProperty("unknown"));
    }

    @Test
    public void getCopyOfPropertyMap_returnsNullAsImplemented() {
        SaxEventInterpretationContext ictx = newContext(new SimpleContext(), null);
        assertNull("Implementation returns null", ictx.getCopyOfPropertyMap());
    }

    // -----------------------------------------------------------------
    // 6. subst – normal substitution, null handling and exception path
    // -----------------------------------------------------------------
    @Test
    public void subst_returnsNullWhenInputIsNull() {
        SaxEventInterpretationContext ictx = newContext(new SimpleContext(), null);
        assertNull("subst(null) should return null", ictx.subst(null));
    }

    @Test
    public void subst_performsVariableSubstitution() {
        SimpleContext ctx = new SimpleContext();
        ctx.putProperty("name", "World");
        SaxEventInterpretationContext ictx = newContext(ctx, null);
        String result = ictx.subst("Hello ${name}!");
        assertEquals("Variable should be substituted", "Hello World!", result);
    }

    @Test
    public void subst_handlesScanExceptionOrIllegalArgumentExceptionGracefully() {
        SimpleContext ctx = new SimpleContext();
        SaxEventInterpretationContext ictx = newContext(ctx, null);
        // The string contains a variable whose key triggers IllegalArgumentException in SimpleContext
        String input = "Value is ${bad}";
        String result = ictx.subst(input);
        // When an exception occurs, the original value must be returned unchanged
        assertEquals("On substitution error the original value should be returned", input, result);
    }

    // -----------------------------------------------------------------
    // 7. Additional edge case: ensure that getCopyOfModelStack returns a new Stack
    // -----------------------------------------------------------------
    @Test
    public void getCopyOfModelStack_modifyingReturnedStackDoesNotAffectOriginal() {
        SaxEventInterpretationContext ictx = newContext(new SimpleContext(), null);
        Model m = new Model();
        ictx.pushModel(m);
        Stack<Model> copy = ictx.getCopyOfModelStack();
        copy.clear(); // clear the copy
        // Original stack should still contain the model
        assertFalse("Original stack must remain unchanged after clearing the copy", ictx.isModelStackEmpty());
        assertSame("Original stack still holds the original model", m, ictx.peekModel());
    }
}
