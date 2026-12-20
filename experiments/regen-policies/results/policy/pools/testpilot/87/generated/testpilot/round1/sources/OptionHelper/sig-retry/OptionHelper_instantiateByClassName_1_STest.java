package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link OptionHelper#instantiateByClassName(String, Class, Context)}.
 */
public class OptionHelper_instantiateByClassName_1_STest {

    /**
     * Verifies that a class can be instantiated, that the returned object is of the expected type,
     * that the supplied {@link Context} is injected when the instance implements {@link ContextAware},
     * and that the method correctly throws the expected exceptions for error conditions.
     */
    @Test
    public void testInstantiateByClassName() throws Exception {
        // ----- successful instantiation & context injection -----
        Context mockContext = Mockito.mock(Context.class);
        String className = TestComponent.class.getName();

        Object result = OptionHelper.instantiateByClassName(className,
                ContextAware.class,
                mockContext);

        assertTrue("Result should be an instance of TestComponent", result instanceof TestComponent);
        TestComponent component = (TestComponent) result;
        assertSame("Context should have been injected into the component", mockContext, component.getContext());

        // ----- class not found -> DynamicClassLoadingException -----
        try {
            // cast null to Context to disambiguate the overload
            OptionHelper.instantiateByClassName("non.existent.FooBar", Object.class, (Context) null);
            fail("Expected DynamicClassLoadingException for a non‑existent class");
        } catch (Exception e) {
            // we cannot import the concrete exception type, so verify by name
            assertEquals("DynamicClassLoadingException", e.getClass().getSimpleName());
        }

        // ----- incompatible type -> IncompatibleClassException -----
        try {
            // cast null to Context to disambiguate the overload
            OptionHelper.instantiateByClassName(SimpleClass.class.getName(),
                    ContextAware.class,
                    (Context) null);
            fail("Expected IncompatibleClassException for a class not assignable to the superClass");
        } catch (Exception e) {
            assertEquals("IncompatibleClassException", e.getClass().getSimpleName());
        }
    }

    // -----------------------------------------------------------------
    // Helper classes used by the test
    // -----------------------------------------------------------------

    /**
     * Simple component that implements {@link ContextAware} so that the
     * {@code OptionHelper} can inject the supplied {@link Context}.
     */
    public static class TestComponent implements ContextAware {
        private Context context;

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return this.context;
        }

        // The remaining ContextAware methods are not needed for this test.
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
    }

    /**
     * A class that does **not** implement {@link ContextAware}. Used to trigger
     * {@link IncompatibleClassException}.
     */
    public static class SimpleClass {
        // empty – only the type matters for the incompatibility test
    }
}
