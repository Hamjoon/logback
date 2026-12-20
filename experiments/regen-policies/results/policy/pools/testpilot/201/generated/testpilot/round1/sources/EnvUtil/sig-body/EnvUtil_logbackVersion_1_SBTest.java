package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_logbackVersion_1_SBTest {

    @Test
    public void testLogbackVersion() {
        // Invoke the method under test
        String actualVersion = EnvUtil.logbackVersion();

        // Determine the expected value according to the fallback logic in EnvUtil.logbackVersion()
        Package pkg = EnvUtil.class.getPackage();
        String expectedVersion = (pkg == null) ? null : pkg.getImplementationVersion();

        // Verify that the method returns the expected fallback value
        assertEquals("EnvUtil.logbackVersion() should return the package implementation version (or null)", 
                     expectedVersion, actualVersion);
    }
}
