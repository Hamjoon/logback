package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_instantiateByClassNameAndParameter_4_STest {

    // Simple class used for the test. It has a single‑arg constructor that matches the
    // type and parameter we will pass to OptionHelper.instantiateByClassNameAndParameter.
    public static class TestClass {
        public final String value;

        public TestClass(String value) {
            this.value = value;
        }
    }

    @Test
    public void testInstantiateByClassNameAndParameter() throws Exception {
        // Arrange
        String expected = "hello‑world";
        String className = TestClass.class.getName();
        Class<?> superClass = Object.class;                     // any super type that TestClass extends
        ClassLoader classLoader = this.getClass().getClassLoader();
        Class<?> paramType = String.class;
        Object param = expected;

        // Act
        Object result = OptionHelper.instantiateByClassNameAndParameter(
                className,
                superClass,
                classLoader,
                paramType,
                param);

        // Assert
        assertNotNull("Result should not be null", result);
        assertTrue("Result should be an instance of TestClass", result instanceof TestClass);
        assertEquals("Constructor argument should be stored correctly",
                expected,
                ((TestClass) result).value);
    }
}
