package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_instantiateByClassNameAndParameter_2_SBTest {

    /**
     * Simple class used for the reflective instantiation test.
     * It has a single‑argument constructor that receives a {@link String}
     * and stores it in a public field for verification.
     */
    public static class TestTarget {
        public final String captured;

        public TestTarget(String captured) {
            this.captured = captured;
        }
    }

    @Test
    public void testInstantiateByClassNameAndParameter() throws Exception {
        // Arrange
        String className = TestTarget.class.getName();
        Class<?> superClass = Object.class;               // any super‑type that TestTarget satisfies
        Context context = new ContextBase();              // real Context implementation
        Class<?> paramType = String.class;
        String paramValue = "expectedValue";

        // Act
        Object result = OptionHelper.instantiateByClassNameAndParameter(
                className,
                superClass,
                context,
                paramType,
                paramValue
        );

        // Assert
        assertNotNull("Result should not be null", result);
        assertTrue("Result should be an instance of TestTarget", result instanceof TestTarget);
        TestTarget instantiated = (TestTarget) result;
        assertEquals("Constructor argument should be passed correctly",
                paramValue, instantiated.captured);
    }
}
