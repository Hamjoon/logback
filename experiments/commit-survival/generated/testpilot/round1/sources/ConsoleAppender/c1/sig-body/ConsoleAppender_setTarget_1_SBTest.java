package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.ConsoleTarget;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;

/**
 * Tests for {@link ConsoleAppender#setTarget(String)}.
 */
public class ConsoleAppender_setTarget_1_SBTest {

    @Test
    public void testSetTarget() {
        // ---------- valid target ----------
        ContextBase ctxValid = new ContextBase();
        ConsoleAppender<Object> appenderValid = new ConsoleAppender<>();
        appenderValid.setContext(ctxValid);

        // set a known good value
        appenderValid.setTarget("System.out");
        // the target should be updated to the corresponding enum constant
        assertEquals(ConsoleTarget.SystemOut, appenderValid.getTarget());

        // ---------- invalid target ----------
        ContextBase ctxInvalid = new ContextBase();
        ConsoleAppender<Object> appenderInvalid = new ConsoleAppender<>();
        appenderInvalid.setContext(ctxInvalid);

        // remember the default target (ConsoleAppender defaults to SystemOut)
        ConsoleTarget defaultTarget = appenderInvalid.getTarget();

        // set an unknown value – this should trigger a warning status
        String badValue = "not-a-valid-target";
        appenderInvalid.setTarget(badValue);

        // the target must remain unchanged (still the default)
        assertEquals(defaultTarget, appenderInvalid.getTarget());

        // retrieve the statuses recorded by the context
        List<Status> statusList = ctxInvalid.getStatusManager().getCopyOfStatusList();

        // there should be at least one WarnStatus containing the bad value
        boolean foundWarn = false;
        for (Status s : statusList) {
            if (s instanceof WarnStatus && s.getMessage().contains(badValue)) {
                foundWarn = true;
                break;
            }
        }
        assertTrue("A WarnStatus for the invalid target value should be recorded", foundWarn);
    }
}
