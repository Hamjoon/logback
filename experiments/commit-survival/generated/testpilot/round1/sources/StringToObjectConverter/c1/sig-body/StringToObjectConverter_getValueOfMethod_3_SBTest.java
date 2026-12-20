package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class StringToObjectConverter_getValueOfMethod_3_SBTest {

    @Test
    public void testGetValueOfMethod() {
        // Positive case: java.lang.Integer has a public static valueOf(String) method
        Method intMethod = StringToObjectConverter.getValueOfMethod(Integer.class);
        assertNotNull("Expected a Method for Integer.valueOf(String)", intMethod);
        assertEquals("Method name should be 'valueOf'", CoreConstants.VALUE_OF, intMethod.getName());
        assertArrayEquals("Parameter types should be a single String", new Class<?>[]{String.class}, intMethod.getParameterTypes());
        assertEquals("Return type should be Integer", Integer.class, intMethod.getReturnType());
        // Verify that the method is static
        assertTrue("Method should be static", java.lang.reflect.Modifier.isStatic(intMethod.getModifiers()));

        // Negative case: java.lang.Object does not have a valueOf(String) method
        Method objMethod = StringToObjectConverter.getValueOfMethod(Object.class);
        assertNull("Expected null for Object.class which lacks valueOf(String)", objMethod);

        // Additional negative case: java.lang.String has valueOf overloads but none with a single String argument
        Method strMethod = StringToObjectConverter.getValueOfMethod(String.class);
        assertNull("Expected null for String.class which lacks valueOf(String)", strMethod);
    }
}
