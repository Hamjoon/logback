package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.ArrayList;

public class OptionHelper_instantiateByClassName_3_STest {

    @Test
    public void testInstantiateByClassName() {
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
        } catch (OptionHelper.DynamicClassLoadingException e) {
            // expected
            assertEquals("non.existent.ClassXYZ", e.getClassName());
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }

        // ---- Incompatible class -> IncompatibleClassException ----
        try {
            OptionHelper.instantiateByClassName(
                    "java.lang.String",
                    List.class,
                    cl);
            fail("Expected IncompatibleClassException for incompatible class");
        } catch (OptionHelper.IncompatibleClassException e) {
            // expected
            assertEquals("java.lang.String", e.getClassName());
            assertEquals(List.class, e.getSuperClass());
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }
}
