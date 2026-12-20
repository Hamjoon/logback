package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.StringToObjectConverter;
import org.junit.Test;
import java.lang.reflect.Method;
import java.util.Date;
import static org.junit.Assert.*;

public class StringToObjectConverter_getValueOfMethod_3_STest {

    @Test
    public void testGetValueOfMethod() throws Exception {
        // Class that defines a public static valueOf(String) method (Integer)
        Method intMethodFirstCall = StringToObjectConverter.getValueOfMethod(Integer.class);
        assertNotNull("Integer should have a valueOf(String) method", intMethodFirstCall);
        assertEquals("Method name must be valueOf", "valueOf", intMethodFirstCall.getName());
        assertArrayEquals(new Class<?>[]{String.class}, intMethodFirstCall.getParameterTypes());
        assertEquals(Integer.class, intMethodFirstCall.getReturnType());

        // Call again to verify caching – the same Method instance should be returned
        Method intMethodSecondCall = StringToObjectConverter.getValueOfMethod(Integer.class);
        assertSame("Subsequent calls should return the cached Method instance", intMethodFirstCall, intMethodSecondCall);

        // Class that does NOT define a public static valueOf(String) method (Date)
        Method dateMethod = StringToObjectConverter.getValueOfMethod(Date.class);
        assertNull("Date does not have a valueOf(String) method, should return null", dateMethod);

        // Another class without valueOf, e.g., Object
        Method objectMethod = StringToObjectConverter.getValueOfMethod(Object.class);
        assertNull("Object does not have a valueOf(String) method, should return null", objectMethod);
    }
}
