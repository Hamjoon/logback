package ch.qos.logback.core;

import ch.qos.logback.core.PropertyDefinerBase;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class PropertyDefinerBaseTest {

    /**
     * Helper to invoke the protected static method {@code booleanAsStr}
     * via reflection.
     *
     * @param value the boolean value to pass to the method
     * @return the string returned by {@code booleanAsStr}
     * @throws Exception if reflection fails
     */
    private String invokeBooleanAsStr(boolean value) throws Exception {
        Method method = PropertyDefinerBase.class.getDeclaredMethod("booleanAsStr", boolean.class);
        method.setAccessible(true);
        // static method – pass null as the instance
        return (String) method.invoke(null, value);
    }

    @Test
    public void booleanAsStrReturnsTrueString() throws Exception {
        String result = invokeBooleanAsStr(true);
        assertEquals("true", result);
        // also verify it matches Boolean.TRUE.toString()
        assertEquals(Boolean.TRUE.toString(), result);
    }

    @Test
    public void booleanAsStrReturnsFalseString() throws Exception {
        String result = invokeBooleanAsStr(false);
        assertEquals("false", result);
        // also verify it matches Boolean.FALSE.toString()
        assertEquals(Boolean.FALSE.toString(), result);
    }

    @Test
    public void booleanAsStrIsStaticAndConsistent() throws Exception {
        // Call the method multiple times with both true and false
        for (int i = 0; i < 5; i++) {
            assertEquals("true", invokeBooleanAsStr(true));
            assertEquals("false", invokeBooleanAsStr(false));
        }
    }

    @Test
    public void booleanAsStrMethodSignatureIsProtectedStatic() throws Exception {
        Method method = PropertyDefinerBase.class.getDeclaredMethod("booleanAsStr", boolean.class);
        // Verify modifiers: protected and static
        int mods = method.getModifiers();
        assertTrue(java.lang.reflect.Modifier.isProtected(mods));
        assertTrue(java.lang.reflect.Modifier.isStatic(mods));
        // Return type must be String
        assertEquals(String.class, method.getReturnType());
    }
}
