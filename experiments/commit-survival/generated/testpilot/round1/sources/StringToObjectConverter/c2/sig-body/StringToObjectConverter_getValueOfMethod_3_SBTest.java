package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.StringToObjectConverter;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class StringToObjectConverter_getValueOfMethod_3_SBTest {

    // A public class with a proper public static valueOf(String) method
    public static class Custom {
        public static Custom valueOf(String s) {
            return new Custom();
        }
    }

    // A class with a private static valueOf(String) method – should not be found by getMethod()
    public static class PrivateCustom {
        @SuppressWarnings("unused")
        private static PrivateCustom valueOf(String s) {
            return new PrivateCustom();
        }
    }

    @Test
    public void testGetValueOfMethod() {
        // 1. Standard JDK type that has a public static valueOf(String) method
        Method intMethod = StringToObjectConverter.getValueOfMethod(Integer.class);
        assertNotNull("Integer should have a valueOf method", intMethod);
        assertEquals("Method name should be 'valueOf'", CoreConstants.VALUE_OF, intMethod.getName());
        assertArrayEquals("Parameter type should be a single String", new Class[]{String.class}, intMethod.getParameterTypes());
        assertEquals("Return type should be Integer", Integer.class, intMethod.getReturnType());

        // 2. Custom class with a proper public static valueOf(String) method
        Method customMethod = StringToObjectConverter.getValueOfMethod(Custom.class);
        assertNotNull("Custom should have a valueOf method", customMethod);
        assertEquals("Method name should be 'valueOf'", CoreConstants.VALUE_OF, customMethod.getName());
        assertArrayEquals("Parameter type should be a single String", new Class[]{String.class}, customMethod.getParameterTypes());
        assertEquals("Return type should be Custom", Custom.class, customMethod.getReturnType());

        // 3. Class without any valueOf(String) method
        Method objectMethod = StringToObjectConverter.getValueOfMethod(Object.class);
        assertNull("Object does not have a valueOf method", objectMethod);

        // 4. Class with a private static valueOf(String) method – should not be visible via getMethod()
        Method privateMethod = StringToObjectConverter.getValueOfMethod(PrivateCustom.class);
        assertNull("PrivateCustom's valueOf is private and should not be found", privateMethod);
    }
}
