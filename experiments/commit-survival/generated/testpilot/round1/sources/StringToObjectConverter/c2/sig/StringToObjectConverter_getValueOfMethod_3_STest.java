package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.StringToObjectConverter;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class StringToObjectConverter_getValueOfMethod_3_STest {

    // Simple custom class with a static valueOf(String) method
    public static class MyClass {
        private final String value;
        private MyClass(String value) { this.value = value; }
        public static MyClass valueOf(String s) { return new MyClass(s); }
        public String getValue() { return value; }
    }

    @Test
    public void testGetValueOfMethod() throws Exception {
        // 1. Standard wrapper type – Integer
        Method intMethod = StringToObjectConverter.getValueOfMethod(Integer.class);
        assertNotNull("Integer.valueOf(String) should be found", intMethod);
        assertEquals("Method name must be valueOf", "valueOf", intMethod.getName());
        assertEquals("Declaring class must be Integer", Integer.class, intMethod.getDeclaringClass());

        Object intResult = intMethod.invoke(null, "123");
        assertTrue("Result should be an Integer", intResult instanceof Integer);
        assertEquals("Integer conversion must be correct", Integer.valueOf(123), intResult);

        // 2. Custom class with its own static valueOf(String)
        Method myClassMethod = StringToObjectConverter.getValueOfMethod(MyClass.class);
        assertNotNull("MyClass.valueOf(String) should be found", myClassMethod);
        assertEquals("Method name must be valueOf", "valueOf", myClassMethod.getName());
        assertEquals("Declaring class must be MyClass", MyClass.class, myClassMethod.getDeclaringClass());

        Object myClassResult = myClassMethod.invoke(null, "testString");
        assertTrue("Result should be a MyClass instance", myClassResult instanceof MyClass);
        assertEquals("MyClass should retain the supplied string",
                "testString", ((MyClass) myClassResult).getValue());

        // 3. Type without a static valueOf(String) – Object
        Method objectMethod = StringToObjectConverter.getValueOfMethod(Object.class);
        assertNull("Object has no valueOf(String) method, should return null", objectMethod);
    }
}
