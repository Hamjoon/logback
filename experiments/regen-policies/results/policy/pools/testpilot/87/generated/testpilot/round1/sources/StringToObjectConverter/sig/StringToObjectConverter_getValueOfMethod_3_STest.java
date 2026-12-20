package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.StringToObjectConverter;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class StringToObjectConverter_getValueOfMethod_3_STest {

    // A helper class with multiple valueOf overloads
    public static class MultiValueOf {
        public static MultiValueOf valueOf(String s) {
            return new MultiValueOf();
        }

        public static MultiValueOf valueOf(Integer i) {
            return new MultiValueOf();
        }
    }

    @Test
    public void testGetValueOfMethod() {
        // 1. Standard wrapper class – Integer
        Method intMethod = StringToObjectConverter.getValueOfMethod(Integer.class);
        assertNotNull("Integer.valueOf(String) should be found", intMethod);
        assertEquals("Method name must be valueOf", "valueOf", intMethod.getName());
        assertArrayEquals("Parameter type must be String", new Class[]{String.class}, intMethod.getParameterTypes());
        assertEquals("Return type must be Integer", Integer.class, intMethod.getReturnType());

        // 2. Standard wrapper class – Boolean
        Method boolMethod = StringToObjectConverter.getValueOfMethod(Boolean.class);
        assertNotNull("Boolean.valueOf(String) should be found", boolMethod);
        assertEquals("Method name must be valueOf", "valueOf", boolMethod.getName());
        assertArrayEquals("Parameter type must be String", new Class[]{String.class}, boolMethod.getParameterTypes());
        assertEquals("Return type must be Boolean", Boolean.class, boolMethod.getReturnType());

        // 3. Class without a valueOf(String) method – Object
        Method objectMethod = StringToObjectConverter.getValueOfMethod(Object.class);
        assertNull("Object has no valueOf(String) method, should return null", objectMethod);

        // 4. Class with multiple overloads – should pick the String version
        Method multiMethod = StringToObjectConverter.getValueOfMethod(MultiValueOf.class);
        assertNotNull("MultiValueOf.valueOf(String) should be found", multiMethod);
        assertEquals("Method name must be valueOf", "valueOf", multiMethod.getName());
        assertArrayEquals("Should select the overload that takes a String",
                new Class[]{String.class}, multiMethod.getParameterTypes());
        assertEquals("Return type must be MultiValueOf", MultiValueOf.class, multiMethod.getReturnType());
    }
}
