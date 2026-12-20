package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link OptionHelper#instantiateByClassNameAndParameter(String, Class, Context, Class, Object)}.
 */
public class OptionHelper_instantiateByClassNameAndParameter_2_STest {

    /**
     * Verifies that a class can be instantiated via its fully‑qualified name,
     * that the supplied constructor argument is passed correctly, and that a
     * {@link ContextAware} instance receives the provided {@link Context}.
     */
    @Test
    public void testInstantiateByClassNameAndParameter() throws Exception {
        // Arrange
        String param = "expectedParam";
        Context mockContext = Mockito.mock(Context.class);
        String className = TestComponent.class.getName();

        // Act
        Object result = OptionHelper.instantiateByClassNameAndParameter(
                className,
                Object.class,          // any super‑class is acceptable
                mockContext,
                String.class,          // constructor parameter type
                param);                // constructor argument

        // Assert
        assertNotNull("Result should not be null", result);
        assertTrue("Result should be an instance of TestComponent", result instanceof TestComponent);
        TestComponent component = (TestComponent) result;
        assertEquals("Constructor argument should be stored", param, component.getParam());
        assertSame("Context should be injected into ContextAware", mockContext, component.getContext());
    }

    /**
     * Simple test component used for the reflection‑based instantiation.
     * Implements {@link ContextAware} so that {@link OptionHelper} can inject the
     * supplied {@link Context}.
     */
    public static class TestComponent implements ContextAware {
        private Context context;
        private final String param;

        public TestComponent(String param) {
            this.param = param;
        }

        public String getParam() {
            return param;
        }

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return this.context;
        }

        @Override
        public void addError(String msg) { /* no‑op for test */ }

        @Override
        public void addError(String msg, Throwable ex) { /* no‑op for test */ }

        @Override
        public void addInfo(String msg) { /* no‑op for test */ }

        @Override
        public void addInfo(String msg, Throwable ex) { /* no‑op for test */ }

        @Override
        public void addWarn(String msg) { /* no‑op for test */ }

        @Override
        public void addWarn(String msg, Throwable ex) { /* no‑op for test */ }

        // New method required by the current ContextAware interface
        @Override
        public void addStatus(Status status) { /* no‑op for test */ }
    }
}
