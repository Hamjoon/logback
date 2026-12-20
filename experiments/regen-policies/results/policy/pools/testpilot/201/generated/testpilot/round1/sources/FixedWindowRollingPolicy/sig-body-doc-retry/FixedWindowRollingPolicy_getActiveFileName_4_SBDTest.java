package ch.qos.logback.core.rolling;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link FixedWindowRollingPolicy#getActiveFileName()}.
 *
 * The original test tried to use a non‑existent {@code setParentRawFileProperty}
 * method.  In the current Logback version the parent raw file property is a
 * private field in {@link RollingPolicyBase} without a public setter.  The test
 * therefore sets the field via reflection.
 */
public class FixedWindowRollingPolicy_getActiveFileName_4_SBDTest {

    /**
     * Helper that injects a value into the {@code parentRawFileProperty}
     * field of a {@link FixedWindowRollingPolicy} instance.
     *
     * @param policy the policy instance to modify
     * @param value  the value to set (may be {@code null})
     * @throws Exception if reflection fails
     */
    private void setParentRawFileProperty(FixedWindowRollingPolicy policy, String value) throws Exception {
        // The field is declared in RollingPolicyBase, which is a superclass of
        // FixedWindowRollingPolicy.  We locate it reflectively and make it
        // accessible.
        Field field = RollingPolicyBase.class.getDeclaredField("parentRawFileProperty");
        field.setAccessible(true);
        field.set(policy, value);
    }

    @Test
    public void testGetActiveFileName() throws Exception {
        // Scenario 1: parent raw file property is set
        FixedWindowRollingPolicy policyWithFile = new FixedWindowRollingPolicy();
        String expectedFileName = "logs/app.log";
        setParentRawFileProperty(policyWithFile, expectedFileName);
        assertEquals("Active file name should match the parent's raw file property",
                     expectedFileName, policyWithFile.getActiveFileName());

        // Scenario 2: parent raw file property is null
        FixedWindowRollingPolicy policyWithNull = new FixedWindowRollingPolicy();
        setParentRawFileProperty(policyWithNull, null);
        assertNull("Active file name should be null when parent's raw file property is null",
                   policyWithNull.getActiveFileName());
    }
}
