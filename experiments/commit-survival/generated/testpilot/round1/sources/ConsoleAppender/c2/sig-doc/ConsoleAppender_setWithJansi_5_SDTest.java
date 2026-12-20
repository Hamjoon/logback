package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConsoleAppender_setWithJansi_5_SDTest {

    @Test
    public void testSetWithJansi() {
        // Arrange: create a ConsoleAppender and attach a fresh Context (which holds a StatusManager)
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        ContextBase context = new ContextBase();
        appender.setContext(context);

        // Act: enable JANSI usage
        appender.setWithJansi(true);

        // Assert: the internal flag must be true
        // ConsoleAppender provides a public getter isWithJansi()
        assertTrue("withJansi flag should be true after setWithJansi(true)", appender.isWithJansi());

        // Assert: because the JANSI library is not present in the test class‑path,
        // the appender should have reported a warning via the StatusManager.
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();

        // There must be at least one WarnStatus mentioning JANSI
        assertThat("A WarnStatus about missing JANSI should be present",
                statusList,
                hasItem(allOf(
                        instanceOf(WarnStatus.class),
                        hasProperty("message", containsString("JANSI"))
                )));

        // Additionally, verify that the warning originates from the expected class name
        boolean fromConsoleAppender = statusList.stream()
                .filter(s -> s instanceof WarnStatus)
                .anyMatch(s -> s.getOrigin().contains(ConsoleAppender.class.getName()));
        assertTrue("The warning should originate from ConsoleAppender", fromConsoleAppender);
    }
}
