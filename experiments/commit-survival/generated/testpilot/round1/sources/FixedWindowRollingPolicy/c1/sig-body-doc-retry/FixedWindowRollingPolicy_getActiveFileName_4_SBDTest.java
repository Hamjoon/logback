package ch.qos.logback.core.rolling;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_getActiveFileName_4_SBDTest {

    @Test
    public void testGetActiveFileName() throws Exception {
        // Scenario 1: parent raw file property is set via reflection (the setter is not public)
        FixedWindowRollingPolicy policyWithFile = new FixedWindowRollingPolicy();

        // The field is declared in the superclass RollingPolicyBase
        Field parentRawFilePropertyField = RollingPolicyBase.class
                .getDeclaredField("parentRawFileProperty");
        parentRawFilePropertyField.setAccessible(true);
        String expectedFileName = "logs/app.log";
        parentRawFilePropertyField.set(policyWithFile, expectedFileName);

        assertEquals("Active file name should match the parent raw file property",
                expectedFileName, policyWithFile.getActiveFileName());

        // Scenario 2: parent raw file property is not set (null by default)
        FixedWindowRollingPolicy policyWithoutFile = new FixedWindowRollingPolicy();
        assertNull("Active file name should be null when parent raw file property is not set",
                policyWithoutFile.getActiveFileName());
    }
}
