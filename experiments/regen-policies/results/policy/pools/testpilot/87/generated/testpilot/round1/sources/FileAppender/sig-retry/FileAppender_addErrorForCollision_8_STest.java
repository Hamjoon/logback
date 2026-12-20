package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the protected {@code addErrorForCollision} method of {@link FileAppender}.
 * The method is invoked via reflection and the generated error status is verified.
 */
public class FileAppender_addErrorForCollision_8_STest {

    /**
     * Simple {@link StatusListener} implementation that records all received {@link Status}
     * objects into a list for later inspection.
     */
    private static class CollectingStatusListener implements StatusListener {
        private final List<Status> statuses = new ArrayList<>();

        @Override
        public void addStatusEvent(Status status) {
            statuses.add(status);
        }

        public List<Status> getStatuses() {
            return statuses;
        }
    }

    @Test
    public void testAddErrorForCollision() throws Exception {
        // Arrange – create a context and attach a CollectingStatusListener to capture statuses
        ContextBase context = new ContextBase();
        CollectingStatusListener listener = new CollectingStatusListener();
        context.getStatusManager().add(listener);

        // Create a FileAppender instance and set its context
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(context);

        // Act – invoke the protected method via reflection
        Method m = FileAppender.class.getDeclaredMethod(
                "addErrorForCollision",
                String.class,
                String.class,
                String.class);
        m.setAccessible(true);
        String optionName = "file";
        String optionValue = "/tmp/log.txt";
        String appenderName = "MyAppender";
        m.invoke(appender, optionName, optionValue, appenderName);

        // Assert – a single error status should have been added containing the supplied values
        List<Status> statuses = listener.getStatuses();
        assertThat("Exactly one status should be recorded", statuses, hasSize(1));

        Status status = statuses.get(0);
        String message = status.getMessage();

        // The message must contain the three arguments; the exact wording is implementation‑dependent
        assertThat(message, allOf(
                containsString(optionName),
                containsString(optionValue),
                containsString(appenderName)
        ));

        // The status level should be ERROR (value 2 in Logback's Status hierarchy)
        assertThat("Status level should be ERROR", status.getLevel(), is(Status.ERROR));
    }
}
