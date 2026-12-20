package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link FixedWindowRollingPolicy#start()}.
 */
public class FixedWindowRollingPolicy_start_1_SBTest {

    @Test
    public void testStart() throws Exception {
        // -------------------------------------------------
        // 1) Normal start – all required properties are set
        // -------------------------------------------------
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
        policy.setContext(new ContextBase());
        // a valid pattern containing an integer token (%i)
        policy.setFileNamePattern("test.%i.log");
        // the parent appender's file property
        policy.setParentFileName("test.log");
        // optional but explicit index bounds
        policy.setMinIndex(1);
        policy.setMaxIndex(3);
        // invoke start()
        policy.start();

        // the policy should be marked as started
        assertTrue("Policy should be started", policy.isStarted());

        // compressor must have been created (default mode = NONE)
        java.lang.reflect.Field compressorField = FixedWindowRollingPolicy.class.getDeclaredField("compressor");
        compressorField.setAccessible(true);
        Object compressor = compressorField.get(policy);
        assertNotNull("Compressor should not be null after start()", compressor);

        // compressionMode should be NONE by default
        java.lang.reflect.Field modeField = FixedWindowRollingPolicy.class.getDeclaredField("compressionMode");
        modeField.setAccessible(true);
        Object mode = modeField.get(policy);
        assertEquals("Default compression mode should be NONE", CompressionMode.NONE, mode);

        // -------------------------------------------------
        // 2) Failure when fileNamePattern is not set
        // -------------------------------------------------
        FixedWindowRollingPolicy badPolicy = new FixedWindowRollingPolicy();
        badPolicy.setContext(new ContextBase());
        // parent file is present, but no fileNamePattern
        badPolicy.setParentFileName("test.log");
        badPolicy.start();

        // the policy should NOT be started
        assertFalse("Policy should not be started when fileNamePattern is missing", badPolicy.isStarted());

        // optionally verify that the internal fileNamePattern field is still null
        java.lang.reflect.Field patternField = FixedWindowRollingPolicy.class.getDeclaredField("fileNamePattern");
        patternField.setAccessible(true);
        Object pattern = patternField.get(badPolicy);
        assertNull("fileNamePattern should be null", pattern);
    }
}
