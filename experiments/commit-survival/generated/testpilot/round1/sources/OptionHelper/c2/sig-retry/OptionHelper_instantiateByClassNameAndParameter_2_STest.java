package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link OptionHelper#instantiateByClassNameAndParameter(String, Class, Context, Class, Object)}.
 */
public class OptionHelper_instantiateByClassNameAndParameter_2_STest {

    /**
     * Simple class used for the test. It extends {@link ContextAwareBase} so that the required
     * {@link ch.qos.logback.core.spi.ContextAware} contract is satisfied without having to implement
     * all of the logging‑related methods manually.
     */
    public static class TestTarget extends ContextAwareBase {
        private final String value;

        public TestTarget(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    @Test
    public void testInstantiateByClassNameAndParameter() throws Exception {
        // Arrange
        String className = TestTarget.class.getName();
        Class<?> superClass = Object.class;               // TestTarget extends Object
        Context mockContext = Mockito.mock(Context.class);
        Class<?> paramType = String.class;
        String param = "expectedValue";

        // Act
        Object result = OptionHelper.instantiateByClassNameAndParameter(
                className,
                superClass,
                mockContext,
                paramType,
                param
        );

        // Assert
        assertTrue("Result should be an instance of TestTarget", result instanceof TestTarget);
        TestTarget target = (TestTarget) result;
        assertEquals("Constructor parameter should be stored", param, target.getValue());
        assertSame("Context should be injected via ContextAware", mockContext, target.getContext());
    }
}
