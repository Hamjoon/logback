package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.StringToObjectConverter;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class StringToObjectConverter_getValueOfMethod_3_SBTest {

    @Test
    public void testGetValueOfMethod() {
        // Positive case: Integer has a static valueOf(String) method
        Method intMethod = StringToObjectConverter.getValueOfMethod(Integer.class);
        assertNotNull("Expected non‑null Method for Integer.valueOf(String)", intMethod);
        assertEquals("Method name should be 'valueOf'", CoreConstants.VALUE_OF, intMethod.getName());
        Class<?>[] intParams = intMethod.getParameterTypes();
        assertEquals("Method should have exactly one parameter", 1, intParams.length);
        assertEquals("Parameter type should be String", String.class, intParams[0]);
        assertEquals("Return type should be Integer", Integer.class, intMethod.getReturnType());

        // Positive case: Boolean also defines valueOf(String)
        Method boolMethod = StringToObjectConverter.getValueOfMethod(Boolean.class);
        assertNotNull("Expected non‑null Method for Boolean.valueOf(String)", boolMethod);
        assertEquals("Method name should be 'valueOf'", CoreConstants.VALUE_OF, boolMethod.getName());
        Class<?>[] boolParams = boolMethod.getParameterTypes();
        assertEquals("Method should have exactly one parameter", 1, boolParams.length);
        assertEquals("Parameter type should be String", String.class, boolParams[0]);
        assertEquals("Return type should be Boolean", Boolean.class, boolMethod.getReturnType());

        // Negative case: java.util.Date does NOT have a valueOf(String) method
        Method dateMethod = StringToObjectConverter.getValueOfMethod(java.util.Date.class);
        assertNull("Expected null for Date (no valueOf(String) method)", dateMethod);
    }
}
