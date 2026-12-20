// Use this package and copy the imports your test needs.
package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.ConsoleTarget;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test class for {@link ConsoleAppender#start()}.
 */
public class ConsoleAppender_start_3_STest {

    @Test
    public void testStart() {
        // ---------- case 1: normal start with a valid target ----------
        ConsoleAppender<ILoggingEvent> appender = new ConsoleAppender<>();
        appender.setContext(new ContextBase());               // provide a context for status handling
        appender.setTarget(ConsoleTarget.SystemOut);          // explicit, valid target
        appender.start();

        // the output stream should be System.out
        assertSame("OutputStream should be System.out when target is SystemOut",
                System.out, appender.getOutputStream());

        // there must be no WarnStatus in the status list
        boolean hasWarn = appender.getStatusManager()
                .getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s instanceof WarnStatus);
        assertFalse("No WarnStatus should be present for a valid target", hasWarn);

        // ---------- case 2: start with a null target ----------
        ConsoleAppender<ILoggingEvent> appenderNull = new ConsoleAppender<>();
        appenderNull.setContext(new ContextBase());
        appenderNull.setTarget(null);                         // illegal configuration
        appenderNull.start();

        // output stream should be null because the target could not be resolved
        assertNull("OutputStream must be null when target is null", appenderNull.getOutputStream());

        // a WarnStatus must have been added to the status manager
        assertThat("A WarnStatus should be recorded for null target",
                appenderNull.getStatusManager().getCopyOfStatusList(),
                Matchers.hasItem(Matchers.instanceOf(WarnStatus.class)));
    }
}
