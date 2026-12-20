package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_getActiveFileName_4_SBDTest {

    @Test
    public void testGetActiveFileName() {
        // Scenario 1: parent raw file property is set
        FixedWindowRollingPolicy policyWithFile = new FixedWindowRollingPolicy();
        String expectedFileName = "logs/app.log";
        policyWithFile.setParentRawFileProperty(expectedFileName);
        assertEquals("Active file name should match the parent raw file property",
                     expectedFileName, policyWithFile.getActiveFileName());

        // Scenario 2: parent raw file property is not set (null)
        FixedWindowRollingPolicy policyWithoutFile = new FixedWindowRollingPolicy();
        assertNull("Active file name should be null when parent raw file property is not set",
                   policyWithoutFile.getActiveFileName());
    }
}
