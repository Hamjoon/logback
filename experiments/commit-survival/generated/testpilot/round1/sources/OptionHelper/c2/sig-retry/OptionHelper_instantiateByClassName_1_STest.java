package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class OptionHelper_instantiateByClassName_1_STest {

    /**
     * Simple {@link ContextAware} implementation that records the {@link Context}
     * passed to {@link #setContext(Context)} so that the test can verify that
     * {@link OptionHelper#instantiateByClassName(String, Class, Context)} correctly
     * injects the context into the newly created instance.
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
        @Override public void addStatus(Status status) {}
    }

    @Test
    public void testInstantiateByClassName() throws Exception {
        // --------------------------------------------------------------------
        // Successful instantiation and context injection
        // --------------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        String className = TestComponent.class.getName();

        Object instance = OptionHelper.instantiateByClassName(
                className,
                ContextAware.class,
                mockContext);

        assertTrue("Returned object should be a TestComponent", instance instanceof TestComponent);
        TestComponent component = (TestComponent) instance;
        assertSame("Context should have been injected", mockContext, component.getContext());

        // --------------------------------------------------------------------
        // IncompatibleClassException when the created object does not implement
        // the requested super class/interface
        // --------------------------------------------------------------------
        try {
            OptionHelper.instantiateByClassName(
                    className,
                    PropertyContainer.class,   // TestComponent does NOT implement this
                    mockContext);
            fail("Expected OptionHelper.IncompatibleClassException");
        } catch (OptionHelper.IncompatibleClassException e) {
            // expected – nothing to do
        }

        // --------------------------------------------------------------------
        // DynamicClassLoadingException when the class name cannot be found
        // --------------------------------------------------------------------
        try {
            OptionHelper.instantiateByClassName(
                    "non.existent.FooBarBaz",
                    Object.class,
                    mockContext);
            fail("Expected OptionHelper.DynamicClassLoadingException");
        } catch (OptionHelper.DynamicClassLoadingException e) {
            // expected – nothing to do
        }
    }
}
