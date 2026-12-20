package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link ConsoleAppender#setTarget(String)}.
 */
public class ConsoleAppender_setTarget_1_STest {

    @Test
    public void testSetTarget() throws Exception {
        // -----------------------------------------------------------------
        // 1. Verify that a valid target string switches the underlying stream.
        // -----------------------------------------------------------------
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        // a Logback appender needs a Context before it can be started.
        appender.setContext(new ContextBase());
        appender.setTarget("System.err");
        appender.start(); // initialise the outputStream
        OutputStream os = extractOutputStream(appender);
        assertSame("Appender should use System.err after setTarget(\"System.err\")",
                System.err, os);
        appender.stop();

        // -----------------------------------------------------------------
        // 2. Verify that an invalid target string produces a WarnStatus.
        // -----------------------------------------------------------------
        ConsoleAppender<Object> badAppender = new ConsoleAppender<>();
        badAppender.setContext(new ContextBase());
        badAppender.setTarget("invalidTarget");
        badAppender.start(); // this will trigger the warning
        List<Status> statusList = badAppender.getStatusManager().getCopyOfStatusList();

        boolean foundWarn = false;
        for (Status s : statusList) {
            if (s instanceof WarnStatus && s.getMessage().contains("invalidTarget")) {
                foundWarn = true;
                break;
            }
        }
        assertTrue("A WarnStatus should be added for an unexpected target value", foundWarn);
        badAppender.stop();
    }

    /**
     * Uses reflection to obtain the {@code outputStream} field from the
     * {@link ch.qos.logback.core.OutputStreamAppender} superclass.
     */
    private OutputStream extractOutputStream(ConsoleAppender<?> appender) throws Exception {
        // The field is declared in OutputStreamAppender, the direct superclass.
        Field field = ConsoleAppender.class.getSuperclass().getDeclaredField("outputStream");
        field.setAccessible(true);
        return (OutputStream) field.get(appender);
    }
}
