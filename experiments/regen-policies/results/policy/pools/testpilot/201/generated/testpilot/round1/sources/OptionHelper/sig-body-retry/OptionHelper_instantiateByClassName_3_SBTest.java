package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_instantiateByClassName_3_SBTest {

    @Test
    public void testInstantiateByClassName() throws Exception {
        // -----------------------------------------------------------------
        // Successful instantiation: ArrayList implements List, should succeed.
        // -----------------------------------------------------------------
        Object instance = OptionHelper.instantiateByClassName(
                "java.util.ArrayList",
                java.util.List.class,
                this.getClass().getClassLoader());

        assertTrue("Instance should be an ArrayList", instance instanceof java.util.ArrayList);
        assertTrue("Instance should be assignable to List", instance instanceof java.util.List);

        // -----------------------------------------------------------------
        // Failure case 1: class exists but does not extend/implement the
        //                 required superClass – expect an exception.
        // -----------------------------------------------------------------
        try {
            OptionHelper.instantiateByClassName(
                    "java.lang.String",
                    java.util.List.class,
                    this.getClass().getClassLoader());
            fail("Expected an exception because String is not a List");
        } catch (Exception e) {
            // The exact exception type may vary between Logback versions.
            // We only need to ensure that *some* exception is thrown.
        }

        // -----------------------------------------------------------------
        // Failure case 2: class name cannot be found – expect an exception.
        // -----------------------------------------------------------------
        try {
            OptionHelper.instantiateByClassName(
                    "non.existent.ClassXYZ",
                    java.lang.Object.class,
                    this.getClass().getClassLoader());
            fail("Expected an exception because class does not exist");
        } catch (Exception e) {
            // The exact exception type may vary between Logback versions.
            // We only need to ensure that *some* exception is thrown.
        }
    }
}
