package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class OptionHelper_instantiateByClassName_1_SBTest {

    /**
     * Tests the {@link OptionHelper#instantiateByClassName(String, Class, Context)} method.
     *
     * <ul>
     *   <li>Successful instantiation of a class that implements {@link ContextAware}
     *       and verification that the supplied {@link Context} is injected.</li>
     *   <li>Verification that an {@code IncompatibleClassException} is thrown
     *       when the loaded class does not extend/implement the required super‑type.</li>
     *   <li>Verification that a {@code DynamicClassLoadingException} is thrown
     *       when the class name cannot be resolved.</li>
     * </ul>
     */
    @Test
    public void testInstantiateByClassName() throws Exception {
        // --------------------------------------------------------------------
        // 1. Successful instantiation and context injection
        // --------------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);

        Object instance = OptionHelper.instantiateByClassName(
                DummyComponent.class.getName(),
                ContextAware.class,
                mockContext);

        assertTrue("Returned object should be a DummyComponent", instance instanceof DummyComponent);
        DummyComponent component = (DummyComponent) instance;
        assertSame("Context should be injected into the component", mockContext, component.getContext());

        // --------------------------------------------------------------------
        // 2. IncompatibleClassException – class does not implement the required super type
        // --------------------------------------------------------------------
        try {
            OptionHelper.instantiateByClassName(
                    String.class.getName(),          // String does NOT implement ContextAware
                    ContextAware.class,
                    mockContext);
            fail("Expected an IncompatibleClassException because String does not implement ContextAware");
        } catch (Exception e) {
            // The concrete exception type may differ between Logback versions.
            // We only require that the thrown exception's simple name contains the expected text.
            assertTrue("Expected IncompatibleClassException",
                    e.getClass().getSimpleName().contains("IncompatibleClassException"));
        }

        // --------------------------------------------------------------------
        // 3. DynamicClassLoadingException – class name cannot be found
        // --------------------------------------------------------------------
        try {
            OptionHelper.instantiateByClassName(
                    "non.existent.ClassName",
                    Object.class,
                    mockContext);
            fail("Expected a DynamicClassLoadingException because the class name does not exist");
        } catch (Exception e) {
            // As above, we verify the exception by its name to stay compatible with different Logback releases.
            assertTrue("Expected DynamicClassLoadingException",
                    e.getClass().getSimpleName().contains("DynamicClassLoadingException"));
        }
    }

    /**
     * Simple component used for testing. Implements {@link ContextAware} so that
     * {@link OptionHelper#instantiateByClassName(String, Class, Context)} will
     * inject the supplied {@link Context}.
     */
    public static class DummyComponent implements ContextAware {

        private Context context;

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return this.context;
        }

        // No‑op implementations of the remaining ContextAware methods.
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addInfo(String msg) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
    }
}
