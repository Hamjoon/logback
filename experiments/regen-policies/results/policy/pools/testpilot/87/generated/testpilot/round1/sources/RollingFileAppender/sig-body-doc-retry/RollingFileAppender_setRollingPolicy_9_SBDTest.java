package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class RollingFileAppender_setRollingPolicy_9_SBDTest {

    /**
     * A thin concrete subclass that exposes the protected fields of
     * {@link RollingFileAppender} for verification in the test.
     */
    private static class TestRollingFileAppender extends RollingFileAppender<Object> {
        /** Expose the rolling policy (must be public to match the superclass visibility). */
        @Override
        public RollingPolicy getRollingPolicy() {
            return this.rollingPolicy;
        }

        /** Expose the triggering policy (must be public to match the superclass visibility). */
        @Override
        @SuppressWarnings("unchecked")
        public TriggeringPolicy<Object> getTriggeringPolicy() {
            return (TriggeringPolicy<Object>) this.triggeringPolicy;
        }
    }

    @Test
    public void testSetRollingPolicy() {
        // -----------------------------------------------------------------
        // 1. Prepare a first rolling policy that also implements TriggeringPolicy.
        //    This will cause the appender to emit warnings when we replace it.
        // -----------------------------------------------------------------
        RollingPolicy firstPolicy = Mockito.mock(
                RollingPolicy.class,
                Mockito.withSettings().extraInterfaces(TriggeringPolicy.class));

        // -----------------------------------------------------------------
        // 2. Create a spy of the concrete appender so we can verify protected
        //    addWarn(String) calls.
        // -----------------------------------------------------------------
        TestRollingFileAppender appender = Mockito.spy(new TestRollingFileAppender());

        // -----------------------------------------------------------------
        // 3. Set the first policy – it should become both the rolling and the
        //    triggering policy (no warnings yet because there was no previous
        //    policy).
        // -----------------------------------------------------------------
        appender.setRollingPolicy(firstPolicy);
        assertSame("rollingPolicy should be the first policy", firstPolicy, appender.getRollingPolicy());
        assertSame("triggeringPolicy should be the first policy (as TriggeringPolicy)",
                firstPolicy, appender.getTriggeringPolicy());

        // -----------------------------------------------------------------
        // 4. Prepare a second policy that does NOT implement TriggeringPolicy.
        //    Re‑setting the policy should trigger the three warning messages
        //    because the *current* rollingPolicy (firstPolicy) implements
        //    TriggeringPolicy.
        // -----------------------------------------------------------------
        RollingPolicy secondPolicy = Mockito.mock(RollingPolicy.class);
        appender.setRollingPolicy(secondPolicy);

        // Verify that the three expected warnings have been emitted.
        Mockito.verify(appender, Mockito.times(1))
                .addWarn(Mockito.contains("already set"));
        Mockito.verify(appender, Mockito.times(1))
                .addWarn(Mockito.contains("doubles as a TriggeringPolicy"));
        Mockito.verify(appender, Mockito.times(1))
                .addWarn(Mockito.contains("RFA_RESET_RP_OR_TP"));

        // Verify that the new policy is now active and that the triggering
        // policy has NOT been changed (because secondPolicy is not a
        // TriggeringPolicy).
        assertSame("rollingPolicy should be replaced by secondPolicy", secondPolicy, appender.getRollingPolicy());
        assertSame("triggeringPolicy should remain the firstPolicy", firstPolicy, appender.getTriggeringPolicy());

        // -----------------------------------------------------------------
        // 5. Finally, replace the policy with a third one that also implements
        //    TriggeringPolicy.  Because the *current* rollingPolicy (secondPolicy)
        //    does NOT implement TriggeringPolicy, no warnings should be emitted.
        //    The triggeringPolicy field should be updated to the new policy.
        // -----------------------------------------------------------------
        RollingPolicy thirdPolicy = Mockito.mock(
                RollingPolicy.class,
                Mockito.withSettings().extraInterfaces(TriggeringPolicy.class));

        // Reset the invocation counters for addWarn before the next call.
        Mockito.reset(appender);
        appender.setRollingPolicy(thirdPolicy);

        // No warnings expected this time.
        Mockito.verify(appender, Mockito.never()).addWarn(Mockito.anyString());

        // Verify that both fields now point to the third policy.
        assertSame("rollingPolicy should be thirdPolicy", thirdPolicy, appender.getRollingPolicy());
        assertSame("triggeringPolicy should be updated to thirdPolicy",
                thirdPolicy, appender.getTriggeringPolicy());
    }
}
