package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJDK21OrHigher_8_SBDTest {

    @Test
    public void testIsJDK21OrHigher() {
        // Determine the expected result based on the current runtime JDK version.
        int currentFeatureVersion = Runtime.version().feature();
        boolean expected = currentFeatureVersion >= 21;

        // Verify that EnvUtil reports the same result.
        assertEquals("EnvUtil.isJDK21OrHigher() should reflect the current JDK feature version",
                     expected,
                     EnvUtil.isJDK21OrHigher());
    }
}
