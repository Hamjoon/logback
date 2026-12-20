package ch.qos.logback.core;

import ch.qos.logback.core.PropertyDefinerBase;
import org.junit.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class PropertyDefinerBaseTest {

    /**
     * Helper that uses reflection to invoke the protected static method
     * {@code PropertyDefinerBase.booleanAsStr(boolean)}.
     *
     * @param value the boolean value to pass to the method
     * @return the string returned by the method
     * @throws Exception if reflection fails
     */
    private static String invokeBooleanAsStr(boolean value) throws Exception {
        Method m = PropertyDefinerBase.class.getDeclaredMethod("booleanAsStr", boolean.class);
        m.setAccessible(true);
        // static method – the first argument (instance) is ignored, pass null
        return (String) m.invoke(null, value);
    }

    @Test
    public void testBooleanAsStrTrue() throws Exception {
        String result = invokeBooleanAsStr(true);
        assertEquals("true", result);
    }

    @Test
    public void testBooleanAsStrFalse() throws Exception {
        String result = invokeBooleanAsStr(false);
        assertEquals("false", result);
    }

    @Test
    public void testBooleanAsStrMatchesBooleanToString() throws Exception {
        String trueResult = invokeBooleanAsStr(true);
        String falseResult = invokeBooleanAsStr(false);
        assertEquals(Boolean.TRUE.toString(), trueResult);
        assertEquals(Boolean.FALSE.toString(), falseResult);
    }

    @Test
    public void testBooleanAsStrMethodIsStaticAndProtected() throws Exception {
        Method m = PropertyDefinerBase.class.getDeclaredMethod("booleanAsStr", boolean.class);
        int mods = m.getModifiers();
        assertTrue("Method should be static", Modifier.isStatic(mods));
        assertTrue("Method should be protected", Modifier.isProtected(mods));
    }
}
