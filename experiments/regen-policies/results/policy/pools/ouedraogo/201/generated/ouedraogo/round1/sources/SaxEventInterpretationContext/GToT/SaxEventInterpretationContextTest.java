package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SaxEventInterpretationContext}.
 *
 * The tests cover:
 *   – basic behaviour of every public method,
 *   – normal use cases,
 *   – edge cases (empty stacks, null arguments, exception paths),
 *   – verification that the class delegates to the supplied {@link Context}
 *     where appropriate.
 *
 * No external mocking frameworks are used – all collaborators are real,
 * lightweight stub implementations created inside the test class.
 */
public class SaxEventInterpretationContextTest {

    /* --------------------------------------------------------------------- */
    /*  Simple stub implementation of the Context interface                  */
    /* --------------------------------------------------------------------- */
    private static class DummyContext implements Context {

        private final Map<String, String> propertyMap = new HashMap<>();

        @Override
        public String getProperty(String key) {
            return propertyMap.get(key);
        }

        @Override
        public void putProperty(String key, String value) {
            propertyMap.put(key, value);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(propertyMap);
        }

        /* -----  The remaining Context methods are not needed for the tests  ----- */
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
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

        /* -----  PropertyContainer default method (addSubstitutionProperties) ----- */
        @Override
        public void addSubstitutionProperty(String key, String value) {
            putProperty(key, value);
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Helper to create a minimal SaxEventInterpretationContext instance    */
    /* --------------------------------------------------------------------- */
    private SaxEventInterpretationContext createContext(DummyContext ctx, SaxEventInterpreter interpreter) {
        return new SaxEventInterpretationContext(ctx, interpreter);
    }

    /* --------------------------------------------------------------------- */
    /*  1. Constructor & getSaxEventInterpreter()                              */
    /* --------------------------------------------------------------------- */
    @Test
    public void testConstructorAndGetter() {
        DummyContext dc = new DummyContext();
        // Passing null for the interpreter is allowed – the class only stores the reference.
        SaxEventInterpretationContext ictx = createContext(dc, null);
        assertNull("Interpreter should be null when constructed with null", ictx.getSaxEventInterpreter());
    }

    /* --------------------------------------------------------------------- */
    /*  2. Model‑stack basic operations                                        */
    /* --------------------------------------------------------------------- */
    @Test
    public void testModelStackPushPeekPop() {
        DummyContext dc = new DummyContext();
        SaxEventInterpretationContext ictx = createContext(dc, null);

        Model m = new Model();
        m.setTag("testTag");

        // initially empty
        assertTrue("Stack should be empty initially", ictx.isModelStackEmpty());
        assertNull("peekModel on empty stack must return null", ictx.peekModel());

        // push
        ictx.pushModel(m);
        assertFalse("Stack must not be empty after push", ictx.isModelStackEmpty());

        // peek
        Model peeked = ictx.peekModel();
        assertSame("peekModel must return the same instance that was pushed", m, peeked);
        assertEquals("peeked model tag must match", "testTag", peeked.getTag());

        // pop
        Model popped = ictx.popModel();
        assertSame("popModel must return the same instance that was pushed", m, popped);
        assertTrue("Stack must be empty after pop", ictx.isModelStackEmpty());
    }

    @Test(expected = java.util.EmptyStackException.class)
    public void testPopModelOnEmptyStackThrows() {
        DummyContext dc = new DummyContext();
        SaxEventInterpretationContext ictx = createContext(dc, null);
        // Should throw EmptyStackException
        ictx.popModel();
    }

    /* --------------------------------------------------------------------- */
    /*  3. getCopyOfModelStack() – defensive copy                              */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetCopyOfModelStackIsDefensive() {
        DummyContext dc = new DummyContext();
        SaxEventInterpretationContext ictx = createContext(dc, null);

        Model m1 = new Model();
        Model m2 = new Model();
        ictx.pushModel(m1);
        ictx.pushModel(m2);

        Stack<Model> copy = ictx.getCopyOfModelStack();

        // The copy must contain the same elements in the same order …
        assertEquals(2, copy.size());
        assertSame(m1, copy.get(0));
        assertSame(m2, copy.get(1));

        // … but must be a different object
        assertNotSame("Returned stack must be a new instance", copy, getInternalStack(ictx));

        // Modifying the copy must not affect the original stack
        copy.pop();
        assertEquals("Original stack size must stay unchanged", 2, getInternalStack(ictx).size());
    }

    // Reflection helper to obtain the private field for verification purposes.
    @SuppressWarnings("unchecked")
    private Stack<Model> getInternalStack(SaxEventInterpretationContext ctx) {
        try {
            java.lang.reflect.Field f = SaxEventInterpretationContext.class.getDeclaredField("modelStack");
            f.setAccessible(true);
            return (Stack<Model>) f.get(ctx);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* --------------------------------------------------------------------- */
    /*  4. addSubstitutionProperty – unsupported operation                     */
    /* --------------------------------------------------------------------- */
    @Test(expected = UnsupportedOperationException.class)
    public void testAddSubstitutionPropertyThrows() {
        DummyContext dc = new DummyContext();
        SaxEventInterpretationContext ictx = createContext(dc, null);
        ictx.addSubstitutionProperty("key", "value");
    }

    /* --------------------------------------------------------------------- */
    /*  5. getProperty – delegation to the underlying Context                 */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetPropertyDelegatesToContext() {
        DummyContext dc = new DummyContext();
        dc.putProperty("myKey", "myValue");

        SaxEventInterpretationContext ictx = createContext(dc, null);
        assertEquals("myValue", ictx.getProperty("myKey"));
    }

    /* --------------------------------------------------------------------- */
    /*  6. getCopyOfPropertyMap – returns null as per current implementation   */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetCopyOfPropertyMapReturnsNull() {
        DummyContext dc = new DummyContext();
        SaxEventInterpretationContext ictx = createContext(dc, null);
        assertNull("Method is specified to return null", ictx.getCopyOfPropertyMap());
    }

    /* --------------------------------------------------------------------- */
    /*  7. subst – normal substitution                                         */
    /* --------------------------------------------------------------------- */
    @Test
    public void testSubstReplacesVariables() {
        DummyContext dc = new DummyContext();
        dc.putProperty("host", "localhost");
        dc.putProperty("port", "8080");

        SaxEventInterpretationContext ictx = createContext(dc, null);
        String raw = "http://${host}:${port}/path";
        String expected = "http://localhost:8080/path";

        String result = ictx.subst(raw);
        assertEquals("Variable substitution must be performed", expected, result);
    }

    /* --------------------------------------------------------------------- */
    /*  8. subst – null input returns null                                      */
    /* --------------------------------------------------------------------- */
    @Test
    public void testSubstWithNullReturnsNull() {
        DummyContext dc = new DummyContext();
        SaxEventInterpretationContext ictx = createContext(dc, null);
        assertNull("subst(null) must return null", ictx.subst(null));
    }

    /* --------------------------------------------------------------------- */
    /*  9. subst – handling of ScanException / IllegalArgumentException       */
    /* --------------------------------------------------------------------- */
    @Test
    public void testSubstWhenOptionHelperThrowsReturnsOriginal() {
        // Create a Context that deliberately throws IllegalArgumentException
        // when a specific property is looked up. OptionHelper will catch the
        // exception and return the original string.
        DummyContext dc = new DummyContext() {
            @Override
            public String getProperty(String key) {
                if ("bad".equals(key)) {
                    throw new IllegalArgumentException("bad key");
                }
                return super.getProperty(key);
            }
        };
        dc.putProperty("good", "ok");

        SaxEventInterpretationContext ictx = createContext(dc, null);
        // The malformed variable syntax will trigger OptionHelper to look up
        // "bad" and consequently throw IllegalArgumentException.
        String raw = "value=${bad}";
        String result = ictx.subst(raw);

        // According to the implementation, the original value should be returned.
        assertEquals("When substitution fails, the original string must be returned", raw, result);
    }

    /* --------------------------------------------------------------------- */
    /*  10. peekModel on empty stack returns null                               */
    /* --------------------------------------------------------------------- */
    @Test
    public void testPeekModelOnEmptyStackReturnsNull() {
        DummyContext dc = new DummyContext();
        SaxEventInterpretationContext ictx = createContext(dc, null);
        assertNull("peekModel must return null when the stack is empty", ictx.peekModel());
    }
}
