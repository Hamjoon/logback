package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;
import java.util.List;
import java.util.ArrayList;

public class OptionHelper_instantiateByClassName_3_STest {

    @Test
    public void testInstantiateByClassName() throws Exception {
        ClassLoader cl = this.getClass().getClassLoader();

        // ---- Successful instantiation ----
        Object obj = OptionHelper.instantiateByClassName(
                "java.util.ArrayList",
                List.class,
                cl);
        assertNotNull("Object should not be null", obj);
        assertTrue("Object should be an instance of ArrayList", obj instanceof ArrayList);
        assertTrue("Object should be assignable to List", obj instanceof List);

        // ---- Class not found -> DynamicClassLoadingException ----
        try {
            OptionHelper.instantiateByClassName(
                    "non.existent.ClassXYZ",
                    Object.class,
                    cl);
            fail("Expected DynamicClassLoadingException for a non‑existent class");
        } catch (Exception e) {
            // The concrete exception type may be package‑private; verify by name.
            assertEquals("DynamicClassLoadingException", e.getClass().getSimpleName());

            // Verify that the exception carries the class name we passed.
            Method getClassName = e.getClass().getMethod("getClassName");
            String className = (String) getClassName.invoke(e);
            assertEquals("non.existent.ClassXYZ", className);
        }

        // ---- Incompatible class -> IncompatibleClassException ----
        try {
            OptionHelper.instantiateByClassName(
                    "java.lang.String",
                    List.class,
                    cl);
            fail("Expected IncompatibleClassException for incompatible class");
        } catch (Exception e) {
            // The concrete exception type may be package‑private; verify by name.
            assertEquals("IncompatibleClassException", e.getClass().getSimpleName());

            // Verify that the exception carries the offending class name.
            Method getClassName = e.getClass().getMethod("getClassName");
            String className = (String) getClassName.invoke(e);
            assertEquals("java.lang.String", className);

            // Verify that the exception carries the expected super‑class.
            Method getSuperClass = e.getClass().getMethod("getSuperClass");
            Class<?> superClass = (Class<?>) getSuperClass.invoke(e);
            assertEquals(List.class, superClass);
        }
    }
}
