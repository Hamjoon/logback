package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.IncompatibleClassException;
import ch.qos.logback.core.spi.DynamicClassLoadingException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link OptionHelper#instantiateByClassNameAndParameter(String, Class, Context, Class, Object)}.
 */
public class OptionHelper_instantiateByClassNameAndParameter_2_STest {

    /**
     * Verify that a class can be instantiated via its single‑argument constructor,
     * that the created instance is assignable to the supplied super‑type,
     * and that a {@link ContextAware} implementation receives the supplied {@link Context}.
     */
    @Test
    public void testInstantiateByClassNameAndParameter() throws IncompatibleClassException, DynamicClassLoadingException {
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        // Mock a Context – we only need to verify that it is passed through.
        Context mockContext = Mockito.mock(Context.class);

        // Fully‑qualified name of the inner test class (static nested class).
        String className = OptionHelper_instantiateByClassNameAndParameter_2_STest.Dummy.class.getName();

        // The super‑type we expect the loaded class to implement/extend.
        Class<?> superClass = ContextAware.class;

        // The constructor argument type and value.
        Class<?> paramType = String.class;
        String paramValue = "testParam";

        // ------------------------------------------------------------
        // Act
        // ------------------------------------------------------------
        Object result = OptionHelper.instantiateByClassNameAndParameter(
                className,
                superClass,
                mockContext,
                paramType,
                paramValue
        );

        // ------------------------------------------------------------
        // Assert
        // ------------------------------------------------------------
        // The returned object must be an instance of Dummy.
        assertThat(result, Matchers.instanceOf(Dummy.class));

        Dummy dummy = (Dummy) result;

        // The constructor argument must have been stored correctly.
        assertEquals(paramValue, dummy.getParam());

        // Because Dummy implements ContextAware, the supplied Context must have been injected.
        assertSame(mockContext, dummy.getContext());
    }

    // ------------------------------------------------------------------------
    // Helper class used by the test.
    // ------------------------------------------------------------------------
    /**
     * Simple {@link ContextAware} implementation with a single‑argument constructor.
     */
    public static class Dummy implements ContextAware {

        private final String param;
        private Context context;

        public Dummy(String param) {
            this.param = param;
        }

        public String getParam() {
            return param;
        }

        // --------------------------------------------------------------------
        // ContextAware contract – only the methods needed for the test are
        // meaningfully implemented; the rest are no‑ops.
        // --------------------------------------------------------------------
        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return this.context;
        }

        @Override
        public void addError(String msg) {
            // no‑op for test
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op for test
        }

        @Override
        public void addInfo(String msg) {
            // no‑op for test
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op for test
        }

        @Override
        public void addWarn(String msg) {
            // no‑op for test
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op for test
        }
    }
}
