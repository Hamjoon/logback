package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.BasicStatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link RollingFileAppender#setTriggeringPolicy(TriggeringPolicy)}.
 */
public class RollingFileAppender_setTriggeringPolicy_10_SBTest {

    @Test
    public void testSetTriggeringPolicy() throws Exception {
        // -----------------------------------------------------------------
        // Prepare a RollingFileAppender instance with a context so that a
        // StatusManager is available for capturing warnings.
        // -----------------------------------------------------------------
        RollingFileAppender<String> appender = new RollingFileAppender<>();
        // ContextUtil#getContext() is an instance method in this version of Logback
        appender.setContext(new ContextUtil().getContext());

        // -----------------------------------------------------------------
        // Helper to read the protected fields via reflection.
        // -----------------------------------------------------------------
        Field triggeringField = RollingFileAppender.class.getDeclaredField("triggeringPolicy");
        triggeringField.setAccessible(true);
        Field rollingField = RollingFileAppender.class.getDeclaredField("rollingPolicy");
        rollingField.setAccessible(true);
        StatusManager sm = appender.getStatusManager();

        // -----------------------------------------------------------------
        // 1) Policy that implements BOTH TriggeringPolicy and RollingPolicy.
        //    The method should log three WARN messages and set both fields.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        TriggeringPolicy<String> bothPolicy = (TriggeringPolicy<String>) Mockito.mock(
                TriggeringPolicy.class,
                Mockito.withSettings().extraInterfaces(RollingPolicy.class));

        // clear any previous status entries
        if (sm instanceof BasicStatusManager) {
            ((BasicStatusManager) sm).clear();
        }

        appender.setTriggeringPolicy(bothPolicy);

        // Verify that the internal fields point to the same mock instance
        assertSame("triggeringPolicy should be set to the supplied policy",
                bothPolicy, triggeringField.get(appender));
        assertSame("rollingPolicy should be set when policy also implements RollingPolicy",
                bothPolicy, rollingField.get(appender));

        // Verify that exactly three WARN statuses were added
        List<Status> warnStatuses = sm.getCopyOfStatusList();
        assertEquals("Three WARN messages are expected when the policy also implements RollingPolicy",
                3, warnStatuses.size());
        for (Status s : warnStatuses) {
            assertEquals("All messages must be WARN level", Status.WARN, s.getLevel());
            assertThat(s.getMessage(), Matchers.containsString("A triggering policy of type"));
        }

        // -----------------------------------------------------------------
        // 2) Policy that implements ONLY TriggeringPolicy.
        //    No WARN messages should be emitted and only the triggeringPolicy
        //    field should be updated.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        TriggeringPolicy<String> tpOnly = (TriggeringPolicy<String>) Mockito.mock(TriggeringPolicy.class);

        if (sm instanceof BasicStatusManager) {
            ((BasicStatusManager) sm).clear(); // reset status manager
        }
        appender.setTriggeringPolicy(tpOnly);

        // triggeringPolicy must now point to tpOnly
        assertSame("triggeringPolicy should be updated to the new policy",
                tpOnly, triggeringField.get(appender));

        // rollingPolicy must remain the previous value (bothPolicy) because the new
        // policy does NOT implement RollingPolicy
        assertSame("rollingPolicy must stay unchanged when the new policy is not a RollingPolicy",
                bothPolicy, rollingField.get(appender));

        // No WARN messages should have been added
        assertTrue("No WARN messages should be emitted for a plain TriggeringPolicy",
                sm.getCopyOfStatusList().isEmpty());
    }
}
