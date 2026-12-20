package ch.qos.logback.core;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.PropertyDefiner;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class PropertyDefinerBaseTest {

    /**
     * Concrete subclass used only for testing the protected static method
     * {@code booleanAsStr}.  It also provides a minimal implementation of the
     * {@link PropertyDefiner} contract so that we can instantiate the abstract
     * base class.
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

        // Expose the protected static method for the test suite.
        static String boolToString(boolean b) {
            return PropertyDefinerBase.booleanAsStr(b);
        }
    }

    /* -------------------------------------------------------------
     *  Tests for the booleanAsStr utility method
     * ------------------------------------------------------------- */

    @Test
    public void booleanAsStr_returnsTrueString_whenInputIsTrue() {
        // direct call via the public wrapper in the test subclass
        String result = TestPropertyDefiner.boolToString(true);
        assertThat("booleanAsStr(true) should return \"true\"", result, is("true"));
    }

    @Test
    public void booleanAsStr_returnsFalseString_whenInputIsFalse() {
        String result = TestPropertyDefiner.boolToString(false);
        assertThat("booleanAsStr(false) should return \"false\"", result, is("false"));
    }

    @Test
    public void booleanAsStr_isConsistentWithBooleanToString() {
        // Loop over both possible boolean values and compare with Boolean.toString()
        for (boolean b : new boolean[]{true, false}) {
            String expected = Boolean.valueOf(b).toString();
            String actual = TestPropertyDefiner.boolToString(b);
            assertEquals("booleanAsStr should match Boolean.toString()", expected, actual);
        }
    }

    /* -------------------------------------------------------------
     *  Tests that a concrete subclass can be instantiated and that the
     *  PropertyDefiner contract works.
     * ------------------------------------------------------------- */

    @Test
    public void concreteSubclass_returnsSuppliedPropertyValue() {
        String expected = "my-test-value";
        TestPropertyDefiner definer = new TestPropertyDefiner(expected);
        assertThat(definer.getPropertyValue(), is(expected));
    }

    /* -------------------------------------------------------------
     *  Minimal sanity checks for the ContextAwareBase behaviour that
     *  PropertyDefinerBase inherits.
     * ------------------------------------------------------------- */

    @Test
    public void setContext_and_getContext_work() {
        TestPropertyDefiner definer = new TestPropertyDefiner("dummy");
        // Context is an interface; the library provides a concrete implementation
        // called ch.qos.logback.core.ContextBase.  It has a public no‑arg constructor.
        Context context = new ch.qos.logback.core.ContextBase();
        definer.setContext(context);
        assertSame("The context returned should be the one that was set", context, definer.getContext());
    }

    @Test
    public void statusMethods_doNotThrowEvenWhenContextIsNull() {
        TestPropertyDefiner definer = new TestPropertyDefiner("dummy");
        // No context is set – the base class must guard against NPEs.
        // The methods are void; we only verify that they complete without exception.
        definer.addInfo("info message");
        definer.addWarn("warn message");
        definer.addError("error message");

        // Also test the overloaded versions with a Throwable.
        Throwable t = new RuntimeException("test exception");
        definer.addInfo("info with exception", t);
        definer.addWarn("warn with exception", t);
        definer.addError("error with exception", t);
    }

    @Test
    public void addStatus_acceptsStatusObjectWithoutException() {
        TestPropertyDefiner definer = new TestPropertyDefiner("dummy");
        // Status is an abstract class in the library; a concrete implementation
        // called ch.qos.logback.core.status.ErrorStatus exists with a public ctor.
        // We use it to create a real Status instance.
        Status status = new ch.qos.logback.core.status.ErrorStatus(
                "test status", definer, new IllegalStateException("test"));
        // The call should not throw, regardless of whether a context is present.
        definer.addStatus(status);
    }
}
