package ch.qos.logback.core.joran.util;

// ch.qos.logback.core.joran.util.StringToObjectConverter
// static public Method getValueOfMethod(Class<?> type)
import ch.qos.logback.core.joran.util.StringToObjectConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.Date;

public class StringToObjectConverter_getValueOfMethod_3_STest {

    // A class that defines a private static valueOf(String) – should be ignored by the converter.
    static class PrivateValueOf {
        @SuppressWarnings("unused")
        private static PrivateValueOf valueOf(String s) {
            return new PrivateValueOf();
        }
    }

    @Test
    public void testGetValueOfMethod() {
        // 1. Standard wrapper class – should find the public static valueOf(String) method.
        Method intMethod = StringToObjectConverter.getValueOfMethod(Integer.class);
        assertNotNull("Integer should have a valueOf(String) method", intMethod);
        assertEquals("Method name must be valueOf", "valueOf", intMethod.getName());
        assertArrayEquals("Parameter type must be String", new Class[]{String.class}, intMethod.getParameterTypes());
        assertEquals("Return type must be Integer", Integer.class, intMethod.getReturnType());

        // 2. Boolean has overloaded valueOf methods – the one with a String argument should be returned.
        Method boolMethod = StringToObjectConverter.getValueOfMethod(Boolean.class);
        assertNotNull("Boolean should have a valueOf(String) method", boolMethod);
        assertEquals("Method name must be valueOf", "valueOf", boolMethod.getName());
        assertArrayEquals("Parameter type must be String", new Class[]{String.class}, boolMethod.getParameterTypes());
        assertEquals("Return type must be Boolean", Boolean.class, boolMethod.getReturnType());

        // 3. Class without a public static valueOf(String) – should return null.
        Method dateMethod = StringToObjectConverter.getValueOfMethod(Date.class);
        assertNull("Date does not define a public static valueOf(String) method", dateMethod);

        // 4. Class that defines a private static valueOf(String) – should be ignored and return null.
        Method privateMethod = StringToObjectConverter.getValueOfMethod(PrivateValueOf.class);
        assertNull("Private static valueOf(String) should not be considered", privateMethod);
    }
}
