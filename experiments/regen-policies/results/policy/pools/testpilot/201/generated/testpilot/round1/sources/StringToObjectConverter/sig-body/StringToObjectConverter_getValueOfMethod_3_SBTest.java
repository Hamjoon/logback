package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class StringToObjectConverter_getValueOfMethod_3_SBTest {

    // a simple custom type with a static valueOf(String) method
    public static class Custom {
        private final String value;

        private Custom(String value) {
            this.value = value;
        }

        public static Custom valueOf(String s) {
            return new Custom(s);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Custom)) return false;
            Custom other = (Custom) o;
            return value.equals(other.value);
        }

        @Override
        public int hashCode() {
            return value.hashCode();
        }
    }

    @Test
    public void testGetValueOfMethod() throws Exception {
        // 1. Standard JDK type that defines valueOf(String)
        Method intMethod = StringToObjectConverter.getValueOfMethod(Integer.class);
        assertNotNull("Integer.valueOf(String) should be found", intMethod);
        assertEquals("Method name must be 'valueOf'", CoreConstants.VALUE_OF, intMethod.getName());
        assertArrayEquals(new Class<?>[]{String.class}, intMethod.getParameterTypes());
        // invoke to verify it works
        Object intResult = intMethod.invoke(null, "42");
        assertEquals("Invoked Integer.valueOf should return Integer 42", Integer.valueOf(42), intResult);

        // 2. Custom class defined in this test file
        Method customMethod = StringToObjectConverter.getValueOfMethod(Custom.class);
        assertNotNull("Custom.valueOf(String) should be found", customMethod);
        assertEquals("Method name must be 'valueOf'", CoreConstants.VALUE_OF, customMethod.getName());
        // invoke to verify it works
        Object customResult = customMethod.invoke(null, "hello");
        assertEquals("Invoked Custom.valueOf should return Custom instance with same value",
                new Custom("hello"), customResult);

        // 3. Class without a valueOf(String) method – should return null
        Method sbMethod = StringToObjectConverter.getValueOfMethod(StringBuilder.class);
        assertNull("StringBuilder has no valueOf(String) method, should return null", sbMethod);
    }
}
