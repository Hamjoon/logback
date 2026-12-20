package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.ContextBase;               // <-- added
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link RollingFileAppender#setRollingPolicy(RollingPolicy)}.
 */
public class RollingFileAppender_setRollingPolicy_9_SBTest {

    @Test
    public void testSetRollingPolicy() throws Exception {
        // Create the appender and give it a context so that a StatusManager is available.
        RollingFileAppender<String> appender = new RollingFileAppender<>();
        // ContextUtil.getContextBase() no longer exists; use a fresh ContextBase instance instead.
        appender.setContext(new ContextBase());

        // --------------------------------------------------------------------
        // 1. Set a RollingPolicy that also implements TriggeringPolicy.
        //    After the call the internal triggeringPolicy field must reference it.
        // --------------------------------------------------------------------
        RollingPolicy tpPolicy = Mockito.mock(RollingPolicy.class,
                Mockito.withSettings().extraInterfaces(TriggeringPolicy.class));
        appender.setRollingPolicy(tpPolicy);

        // Verify that the triggeringPolicy field was set to the same instance.
        Field tpField = RollingFileAppender.class.getDeclaredField("triggeringPolicy");
        tpField.setAccessible(true);
        Object triggeringPolicyValue = tpField.get(appender);
        assertSame("triggeringPolicy should be set to the supplied TriggeringPolicy",
                tpPolicy, triggeringPolicyValue);

        // --------------------------------------------------------------------
        // 2. Set a new RollingPolicy when a TriggeringPolicy is already present.
        //    According to the source three warning messages must be emitted.
        // --------------------------------------------------------------------
        RollingPolicy newPolicy = Mockito.mock(RollingPolicy.class);
        appender.setRollingPolicy(newPolicy);

        // Retrieve the warnings recorded by the appender's StatusManager.
        StatusManager sm = appender.getStatusManager();
        List<Status> statusList = sm.getCopyOfStatusList();

        // Filter only WARN level messages.
        List<Status> warnList = new java.util.ArrayList<>();
        for (Status s : statusList) {
            if (s.getLevel() == Status.WARN) {
                warnList.add(s);
            }
        }

        // Expect exactly three warnings.
        assertThat("Three warning messages should be logged", warnList, Matchers.hasSize(3));

        // Verify the content of the warnings (order is not important).
        assertThat(warnList.get(0).getMessage(),
                Matchers.containsString("A rolling policy of type"));
        assertThat(warnList.get(1).getMessage(),
                Matchers.containsString("Note that"));
        assertThat(warnList.get(2).getMessage(),
                Matchers.containsString("See also"));

        // --------------------------------------------------------------------
        // 3. After the second call the rollingPolicy field must be the new one,
        //    and because the new policy does NOT implement TriggeringPolicy,
        //    the triggeringPolicy field must stay unchanged (still tpPolicy).
        // --------------------------------------------------------------------
        Field rpField = RollingFileAppender.class.getDeclaredField("rollingPolicy");
        rpField.setAccessible(true);
        Object rollingPolicyValue = rpField.get(appender);
        assertSame("rollingPolicy should be replaced by the new policy", newPolicy, rollingPolicyValue);

        // triggeringPolicy should still be the original tpPolicy.
        Object triggeringPolicyAfterSecond = tpField.get(appender);
        assertSame("triggeringPolicy should remain the original TriggeringPolicy",
                tpPolicy, triggeringPolicyAfterSecond);
    }
}
