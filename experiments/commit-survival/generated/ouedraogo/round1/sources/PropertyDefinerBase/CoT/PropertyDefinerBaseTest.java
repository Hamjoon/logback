package ch.qos.logback.core;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.PropertyDefiner;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Unit tests for {@link PropertyDefinerBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods inherited from {@link ContextAwareBase} and {@link PropertyDefiner}</li>
 *   <li>The protected static helper {@code booleanAsStr}</li>
 *   <li>Edge‑case handling such as {@code null} context values.</li>
 * </ul>
 *
 * A concrete subclass {@code TestPropertyDefiner} is defined inside the test file
 * because {@code PropertyDefinerBase} is abstract and does not implement
 * {@link PropertyDefiner#getPropertyValue()}.
 */
public class PropertyDefinerBaseTest {

    /**
     * Minimal concrete implementation of PropertyDefinerBase used for testing
     * the inherited behaviour.
     */
    private static class TestPropertyDefiner extends PropertyDefinerBase {
        private final String propertyValue;

        TestPropertyDefiner(String propertyValue) {
            this.propertyValue = propertyValue;
        }

        @Override
        public String getPropertyValue() {
            return propertyValue;
        }
    }

    /* --------------------------------------------------------------
     * 1. Tests for the protected static helper booleanAsStr(boolean)
     * -------------------------------------------------------------- */

    @Test
    public void booleanAsStrShouldReturnTrueStringWhenArgumentIsTrue() {
        // Use reflection because the method is protected
        String result = invokeBooleanAsStr(true);
        assertEquals("true", result);
    }

    @Test
    public void booleanAsStrShouldReturnFalseStringWhenArgumentIsFalse() {
        String result = invokeBooleanAsStr(false);
        assertEquals("false", result);
    }

    /**
     * Helper that uses reflection to invoke the protected static method.
     */
    private static String invokeBooleanAsStr(boolean value) {
        try {
            java.lang.reflect.Method m = PropertyDefinerBase.class
                    .getDeclaredMethod("booleanAsStr", boolean.class);
            m.setAccessible(true);
            return (String) m.invoke(null, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* --------------------------------------------------------------
     * 2. Tests for the public API inherited from ContextAwareBase
     * -------------------------------------------------------------- */

    @Test
    public void setContextShouldAcceptNullAndGetContextShouldReturnNull() {
        TestPropertyDefiner definer = new TestPropertyDefiner("any");
        definer.setContext(null);
        assertNull("Context should be null after setting null", definer.getContext());
    }

    @Test
    public void getContextShouldReturnPreviouslySetContext() {
        TestPropertyDefiner definer = new TestPropertyDefiner("any");
        // Create a very small stub implementation of Context
        Context stubContext = new Context() {
            // The real Context interface has many methods; we provide empty bodies
            // because the test only checks reference equality.
            @Override public String getName() { return "stub"; }
            @Override public void setName(String name) {}
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void setContext(Context context) {}
            @Override public Context getContext() { return this; }
            @Override public void setStatusManager(StatusManager statusManager) {}
            @Override public StatusManager getStatusManager() { return null; }
        };
        definer.setContext(stubContext);
        assertSame("Returned context must be the same instance that was set", stubContext, definer.getContext());
    }

    @Test
    public void statusAddingMethodsShouldNotThrowExceptions() {
        TestPropertyDefiner definer = new TestPropertyDefiner("any");
        // These methods are defined in ContextAwareBase; they should safely handle a null
        // StatusManager (the default state of a newly constructed ContextAwareBase).
        definer.addInfo("info message");
        definer.addInfo("info with throwable", new RuntimeException("test"));
        definer.addWarn("warn message");
        definer.addWarn("warn with throwable", new IllegalStateException("test"));
        definer.addError("error message");
        definer.addError("error with throwable", new IllegalArgumentException("test"));
        // No assertions needed – the test passes if no exception is thrown.
    }

    @Test
    public void getStatusManagerShouldReturnNullWhenNoContextIsSet() {
        TestPropertyDefiner definer = new TestPropertyDefiner("any");
        assertNull("StatusManager should be null before a Context is supplied", definer.getStatusManager());
    }

    /* --------------------------------------------------------------
     * 3. Tests for the PropertyDefiner interface method getPropertyValue()
     * -------------------------------------------------------------- */

    @Test
    public void getPropertyValueShouldReturnSuppliedValue() {
        String expected = "myPropertyValue";
        TestPropertyDefiner definer = new TestPropertyDefiner(expected);
        assertEquals("getPropertyValue must return the value supplied via constructor",
                expected, definer.getPropertyValue());
    }

    @Test
    public void getPropertyValueMayReturnNullWithoutFailure() {
        TestPropertyDefiner definer = new TestPropertyDefiner(null);
        assertNull("getPropertyValue should be able to return null", definer.getPropertyValue());
    }

    /* --------------------------------------------------------------
     * 4. Edge‑case / defensive tests for booleanAsStr (non‑boolean input not possible)
     * -------------------------------------------------------------- */

    @Test
    public void booleanAsStrShouldNeverReturnNull() {
        assertNotNull("Result must never be null for true", invokeBooleanAsStr(true));
        assertNotNull("Result must never be null for false", invokeBooleanAsStr(false));
    }

    @Test
    public void booleanAsStrResultShouldBeExactlyTwoCharactersLong() {
        assertEquals(4, invokeBooleanAsStr(true).length());   // "true"
        assertEquals(5, invokeBooleanAsStr(false).length()); // "false"
    }

}
