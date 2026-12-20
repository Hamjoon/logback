package ch.qos.logback.core;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.PropertyDefiner;


import ch.qos.logback.core.PropertyDefinerBase;
import org.junit.Test;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class PropertyDefinerBaseTest {

    /**
     * Helper that invokes the protected static {@code booleanAsStr} method via reflection.
     *
     * @param value the boolean value to pass to the method
     * @return the String returned by {@code PropertyDefinerBase.booleanAsStr}
     * @throws Exception if reflection fails
     */
    private static String invokeBooleanAsStr(boolean value) throws Exception {
        Method m = PropertyDefinerBase.class.getDeclaredMethod("booleanAsStr", boolean.class);
        m.setAccessible(true);
        return (String) m.invoke(null, value);
    }

    @Test
    public void testBooleanAsStrTrue() throws Exception {
        String result = invokeBooleanAsStr(true);
        assertEquals("true", result);
        // also verify it is exactly the same object as Boolean.TRUE.toString()
        assertSame(Boolean.TRUE.toString(), result);
    }

    @Test
    public void testBooleanAsStrFalse() throws Exception {
        String result = invokeBooleanAsStr(false);
        assertEquals("false", result);
        // also verify it is exactly the same object as Boolean.FALSE.toString()
        assertSame(Boolean.FALSE.toString(), result);
    }

    @Test
    public void testBooleanAsStrMethodModifiers() throws Exception {
        Method m = PropertyDefinerBase.class.getDeclaredMethod("booleanAsStr", boolean.class);
        int mods = m.getModifiers();

        // The method must be static and protected according to the source code.
        assertTrue("Method should be static", Modifier.isStatic(mods));
        assertTrue("Method should be protected", Modifier.isProtected(mods));
    }

    @Test
    public void testBooleanAsStrConsistencyAcrossCalls() throws Exception {
        // Calling the method multiple times should return the same canonical string instances.
        String firstTrue = invokeBooleanAsStr(true);
        String secondTrue = invokeBooleanAsStr(true);
        assertSame("Repeated true calls should return the same String instance", firstTrue, secondTrue);

        String firstFalse = invokeBooleanAsStr(false);
        String secondFalse = invokeBooleanAsStr(false);
        assertSame("Repeated false calls should return the same String instance", firstFalse, secondFalse);
    }

    @Test
    public void testPropertyDefinerBaseImplementsInterfaces() {
        // Verify that PropertyDefinerBase implements PropertyDefiner (which extends ContextAware)
        assertTrue("PropertyDefinerBase should implement PropertyDefiner",
                PropertyDefiner.class.isAssignableFrom(PropertyDefinerBase.class));

        // Verify that it also extends ContextAwareBase
        assertTrue("PropertyDefinerBase should extend ContextAwareBase",
                ContextAwareBase.class.isAssignableFrom(PropertyDefinerBase.class));
    }
}
