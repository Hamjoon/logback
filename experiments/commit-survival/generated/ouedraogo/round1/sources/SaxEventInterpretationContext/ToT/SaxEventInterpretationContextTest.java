package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Before;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SaxEventInterpretationContext}.
 *
 * The tests cover:
 * <ul>
 *   <li>basic accessor methods</li>
 *   <li>model‑stack manipulation (push / pop / peek / copy)</li>
 *   <li>property delegation to the {@link Context}</li>
 *   <li>the {@code subst} helper, including null handling, successful substitution,
 *       and error handling when variable substitution fails.</li>
 * </ul>
 *
 * No external libraries are used apart from JUnit‑4; all required collaborators
 * are lightweight concrete implementations created inside the test class.
 */
public class SaxEventInterpretationContextTest {

    /** Simple in‑memory {@link Context} implementation used for the tests. */
    private static class SimpleContext implements Context {
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }

        @Override public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(propertyMap);
        }

        // The remaining Context methods are not needed for the current test suite.
        // They are implemented as no‑ops or returning null / dummy values.
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getName() { return "simple-context"; }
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

    /** Minimal concrete {@link SaxEventInterpreter} – we only need the constructor. */
    private static class DummySaxEventInterpreter extends SaxEventInterpreter {
        DummySaxEventInterpreter(Context context) {
            super(context, null, null, null);
        }
    }

    private SimpleContext context;
    private DummySaxEventInterpreter interpreter;
    private SaxEventInterpretationContext ic;

    @Before
    public void setUp() {
        context = new SimpleContext();
        interpreter = new DummySaxEventInterpreter(context);
        ic = new SaxEventInterpretationContext(context, interpreter);
    }

    /* --------------------------------------------------------------------- */
    /*  Accessor Tests                                                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void getSaxEventInterpreter_returnsConstructorArgument() {
        assertSame("The interpreter returned by getSaxEventInterpreter() must be the same instance passed to the constructor",
                interpreter, ic.getSaxEventInterpreter());
    }

    @Test
    public void getProperty_delegatesToContext() {
        context.putProperty("myKey", "myValue");
        assertEquals("myValue", ic.getProperty("myKey"));
    }

    @Test
    public void getCopyOfPropertyMap_isAlwaysNull_perImplementation() {
        assertNull("The implementation deliberately returns null", ic.getCopyOfPropertyMap());
    }

    /* --------------------------------------------------------------------- */
    /*  Model‑stack manipulation tests                                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void peekModel_returnsNullWhenStackIsEmpty() {
        assertNull("Empty stack should yield null on peek", ic.peekModel());
    }

    @Test
    public void pushAndPeekModel_workCorrectly() {
        Model m = new Model();
        ic.pushModel(m);
        assertSame("peekModel should return the model that was just pushed", m, ic.peekModel());
    }

    @Test
    public void isModelStackEmpty_reflectsCurrentState() {
        assertTrue("Stack should be empty initially", ic.isModelStackEmpty());
        ic.pushModel(new Model());
        assertFalse("Stack should not be empty after a push", ic.isModelStackEmpty());
        ic.popModel();
        assertTrue("Stack should be empty again after pop", ic.isModelStackEmpty());
    }

    @Test
    public void popModel_returnsTopAndRemovesIt() {
        Model first = new Model();
        Model second = new Model();
        ic.pushModel(first);
        ic.pushModel(second);
        assertSame("popModel should return the most recent model", second, ic.popModel());
        assertSame("Now the top of the stack should be the first model", first, ic.peekModel());
    }

    @Test
    public void getCopyOfModelStack_returnsIndependentCopy() {
        Model m1 = new Model();
        Model m2 = new Model();
        ic.pushModel(m1);
        ic.pushModel(m2);

        Stack<Model> copy = ic.getCopyOfModelStack();
        assertEquals("Copy should have same size as original stack", 2, copy.size());
        assertSame("Top element of copy must match top of original", m2, copy.peek());

        // Mutate original and ensure copy is unaffected
        ic.popModel(); // removes m2 from original
        assertEquals("Copy size must remain unchanged after original is mutated", 2, copy.size());
        assertSame("Copy still contains the original top element", m2, copy.peek());
    }

    /* --------------------------------------------------------------------- */
    /*  subst(...) tests                                                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void subst_returnsNullWhenInputIsNull() {
        assertNull("subst(null) must return null", ic.subst(null));
    }

    @Test
    public void subst_successfulVariableSubstitution() {
        // Prepare a property that OptionHelper will substitute
        context.putProperty("app.name", "TestApp");
        String input = "Running ${app.name}";
        String expected = "Running TestApp";

        String result = ic.subst(input);
        assertEquals("Variable should be substituted with the context property value", expected, result);
    }

    @Test
    public void subst_returnsOriginalWhenSubstitutionFails_dueToMalformedVariable() {
        // Malformed variable syntax – OptionHelper will throw ScanException
        String malformed = "Value with ${unclosed";
        String result = ic.subst(malformed);
        assertEquals("When substitution fails, the original string should be returned", malformed, result);
        // No exception should propagate out of subst()
    }

    @Test
    public void subst_returnsOriginalWhenIllegalArgumentExceptionIsThrown() {
        // OptionHelper throws IllegalArgumentException for a null property container,
        // but our implementation never does that. To simulate, we pass a value that
        // triggers an IllegalArgumentException inside OptionHelper (e.g., a null key
        // inside the placeholder). The exact trigger is implementation‑specific,
        // however "${null}" works because the lookup returns null and the
        // substitution logic treats it as an error.
        String problematic = "Problem ${null}";
        String result = ic.subst(problematic);
        assertEquals("When IllegalArgumentException occurs, the original string should be returned", problematic, result);
    }
}
