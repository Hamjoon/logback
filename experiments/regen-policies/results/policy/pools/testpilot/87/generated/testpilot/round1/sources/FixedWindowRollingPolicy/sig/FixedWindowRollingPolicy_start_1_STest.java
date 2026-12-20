package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link FixedWindowRollingPolicy#start()}.
 */
public class FixedWindowRollingPolicy_start_1_STest {

    @Test
    public void testStart() {
        // -----------------------------------------------------------------
        // 1) Normal configuration – a pattern that contains the %i token.
        // -----------------------------------------------------------------
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
        Context context = Mockito.mock(Context.class);
        policy.setContext(context);
        // pattern with the required %i token
        FileNamePattern goodPattern = new FileNamePattern("logs/app.%i.log", null);
        policy.setFileNamePattern(goodPattern);

        boolean started = policy.start();

        // the policy should start successfully
        assertTrue("Policy should start with a valid pattern", started);
        // default values defined by FixedWindowRollingPolicy
        assertEquals("Default maxIndex should be 7", 7, policy.getMaxIndex());
        assertEquals("Default minIndex should be 1", 1, policy.getMinIndex());
        assertEquals("Default compression mode should be NONE",
                CompressionMode.NONE, policy.getCompressionMode());

        // -----------------------------------------------------------------
        // 2) Mis‑configuration – a pattern that does NOT contain the %i token.
        // -----------------------------------------------------------------
        FixedWindowRollingPolicy badPolicy = new FixedWindowRollingPolicy();
        badPolicy.setContext(context);
        // pattern without %i – this must cause start() to fail
        FileNamePattern badPattern = new FileNamePattern("logs/app.log", null);
        badPolicy.setFileNamePattern(badPattern);

        boolean badStarted = badPolicy.start();

        // the policy must refuse to start
        assertFalse("Policy should NOT start when pattern lacks %i token", badStarted);
    }
}
