package ch.qos.logback.core;

import ch.qos.logback.core.PropertyDefinerBase;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class PropertyDefinerBaseTest {

    /**
     * Helper that invokes the protected static {@code booleanAsStr} method via reflection.
     *
     * @param value the boolean value to pass to the method
     * @return the string returned by {@code PropertyDefinerBase.booleanAsStr}
     * @throws Exception if reflection fails
     */
    private static String invokeBooleanAsStr(boolean value) throws Exception {
        Method m = PropertyDefinerBase.class.getDeclaredMethod("booleanAsStr", boolean.class);
        m.setAccessible(true);
        // static method, so the first argument (instance) is ignored and can be null
        return (String) m.invoke(null, value);
    }

    @Test
    public void booleanAsStr_returnsTrueString_forTrue() throws Exception {
        String result = invokeBooleanAsStr(true);
        assertEquals("true", result);
        // also verify that it is exactly the same as Boolean.TRUE.toString()
        assertSame(Boolean.TRUE.toString(), result);
    }

    @Test
    public void booleanAsStr_returnsFalseString_forFalse() throws Exception {
        String result = invokeBooleanAsStr(false);
        assertEquals("false", result);
        // also verify that it is exactly the same as Boolean.FALSE.toString()
        assertSame(Boolean.FALSE.toString(), result);
    }

    @Test
    public void booleanAsStr_isStaticAndProtected() throws Exception {
        Method method = PropertyDefinerBase.class.getDeclaredMethod("booleanAsStr", boolean.class);
        // check modifiers: should be static and protected
        int modifiers = method.getModifiers();
        assertTrue(java.lang.reflect.Modifier.isStatic(modifiers));
        assertTrue(java.lang.reflect.Modifier.isProtected(modifiers));
    }
}
