package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.util.OptionHelper.DynamicClassLoadingException;
import ch.qos.logback.core.util.OptionHelper.IncompatibleClassException;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class OptionHelper_instantiateByClassName_3_STest {

    @Test
    public void testInstantiateByClassName() {
        // -----------------------------------------------------------------
        // 1. Successful instantiation: ArrayList is a List, should succeed.
        // -----------------------------------------------------------------
        try {
            Object obj = OptionHelper.instantiateByClassName(
                    "java.util.ArrayList",
                    List.class,
                    OptionHelper.class.getClassLoader());

            assertNotNull("Object should not be null", obj);
            assertTrue("Object should be an instance of List", obj instanceof List);
            assertTrue("Object should be an instance of ArrayList", obj instanceof ArrayList);
        } catch (Exception e) {
            fail("Unexpected exception for a valid class: " + e);
        }

        // -----------------------------------------------------------------
        // 2. Incompatible class: Map is not a List, should throw IncompatibleClassException.
        // -----------------------------------------------------------------
        try {
            OptionHelper.instantiateByClassName(
                    "java.util.HashMap",
                    List.class,
                    OptionHelper.class.getClassLoader());
            fail("Expected IncompatibleClassException was not thrown");
        } catch (IncompatibleClassException e) {
            // Expected path
            assertEquals("java.util.HashMap", e.getClassName());
        } catch (Exception e) {
            fail("Expected IncompatibleClassException but got: " + e);
        }

        // -----------------------------------------------------------------
        // 3. Non‑existent class: should throw DynamicClassLoadingException.
        // -----------------------------------------------------------------
        try {
            OptionHelper.instantiateByClassName(
                    "non.existent.FooBarBaz",
                    Object.class,
                    OptionHelper.class.getClassLoader());
            fail("Expected DynamicClassLoadingException was not thrown");
        } catch (DynamicClassLoadingException e) {
            // Expected path
            assertTrue(e.getMessage().contains("non.existent.FooBarBaz"));
        } catch (Exception e) {
            fail("Expected DynamicClassLoadingException but got: " + e);
        }
    }
}
