package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.ConsoleTarget;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

public class ConsoleAppender_setTarget_1_SBDTest {

    @Test
    public void testSetTarget() {
        // create and initialise the appender
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        appender.setContext(new ContextBase());
        appender.start();

        // recognised value "System.out"
        appender.setTarget("System.out");
        assertEquals(ConsoleTarget.SystemOut, appender.getTarget());

        // recognised value "System.err"
        appender.setTarget("System.err");
        assertEquals(ConsoleTarget.SystemErr, appender.getTarget());

        // unrecognised value should generate a WarnStatus
        String invalid = "fooBar";
        appender.setTarget(invalid);

        List<Status> statusList = appender.getStatusManager().getCopyOfStatusList();
        boolean warnFound = statusList.stream()
                .filter(s -> s instanceof WarnStatus)
                .anyMatch(s -> s.getMessage().contains(invalid));

        assertTrue("A WarnStatus containing the invalid target should be recorded", warnFound);
    }
}
