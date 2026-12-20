package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

public class EnvUtil_logbackVersion_1_SBDTest {

    @Test
    public void testLogbackVersion() throws Exception {
        // Obtain the expected value by invoking the private static method directly via reflection.
        Method privateMethod = EnvUtil.class.getDeclaredMethod("logbackVersionByModule");
        privateMethod.setAccessible(true);
        String expected = (String) privateMethod.invoke(null);

        // Call the public method under test.
        String actual = EnvUtil.logbackVersion();

        // Verify that the public method returns exactly the value produced by the private method.
        assertEquals(expected, actual);
    }
}
