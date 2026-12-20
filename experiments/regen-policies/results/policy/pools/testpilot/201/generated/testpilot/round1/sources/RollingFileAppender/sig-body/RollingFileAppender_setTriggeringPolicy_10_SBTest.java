package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link RollingFileAppender#setTriggeringPolicy(TriggeringPolicy)}.
 */
public class RollingFileAppender_setTriggeringPolicy_10_SBTest {

    @Test
    public void testSetTriggeringPolicy() throws Exception {
        // -----------------------------------------------------------------
        // 1) Simple TriggeringPolicy (does NOT implement RollingPolicy)
        // -----------------------------------------------------------------
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        // a context is required for internal initialisation
        appender.setContext(ContextUtil.getContext());

        @SuppressWarnings("unchecked")
        TriggeringPolicy<Object> simplePolicy = Mockito.mock(TriggeringPolicy.class);
        appender.setTriggeringPolicy(simplePolicy);

        // use reflection to inspect the private fields
        Field triggeringField = RollingFileAppender.class.getDeclaredField("triggeringPolicy");
        triggeringField.setAccessible(true);
        Field rollingField = RollingFileAppender.class.getDeclaredField("rollingPolicy");
        rollingField.setAccessible(true);

        assertSame("triggeringPolicy should be the one we set", simplePolicy, triggeringField.get(appender));
        assertNull("rollingPolicy must stay null when the policy is not a RollingPolicy", rollingField.get(appender));

        // -----------------------------------------------------------------
        // 2) TriggeringPolicy that also implements RollingPolicy
        // -----------------------------------------------------------------
        // Spy the appender so we can verify protected addWarn calls
        RollingFileAppender<Object> spyAppender = Mockito.spy(new RollingFileAppender<>());
        spyAppender.setContext(ContextUtil.getContext());

        // Create a mock that implements both TriggeringPolicy and RollingPolicy
        @SuppressWarnings("unchecked")
        TriggeringPolicy<Object> dualPolicy = (TriggeringPolicy<Object>) Mockito.mock(
                TriggeringPolicy.class,
                Mockito.withSettings().extraInterfaces(RollingPolicy.class));

        // invoke the method under test
        spyAppender.setTriggeringPolicy(dualPolicy);

        // Verify that three warnings were issued (the exact messages contain known substrings)
        Mockito.verify(spyAppender, Mockito.times(1))
                .addWarn(Mockito.argThat(Matchers.containsString("A triggering policy of type")));
        Mockito.verify(spyAppender, Mockito.times(1))
                .addWarn(Mockito.argThat(Matchers.containsString("Note that")));
        Mockito.verify(spyAppender, Mockito.times(1))
                .addWarn(Mockito.argThat(Matchers.containsString("See also")));

        // Verify that both fields now point to the same instance
        assertSame("triggeringPolicy should be set to the dual policy", dualPolicy, triggeringField.get(spyAppender));
        assertSame("rollingPolicy should be set to the dual policy because it implements RollingPolicy",
                dualPolicy, rollingField.get(spyAppender));
    }
}
