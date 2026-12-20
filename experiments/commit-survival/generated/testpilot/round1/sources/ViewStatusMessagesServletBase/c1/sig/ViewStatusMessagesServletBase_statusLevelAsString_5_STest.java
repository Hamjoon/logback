package ch.qos.logback.core.status;

import ch.qos.logback.core.status.ViewStatusMessagesServletBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;

/**
 * Tests the {@code statusLevelAsString(Status)} method of
 * {@link ViewStatusMessagesServletBase}.
 */
public class ViewStatusMessagesServletBase_statusLevelAsString_5_STest {

    /**
     * Verifies that the textual representation of the status level matches the
     * expected strings for the three standard Logback levels (INFO, WARN, ERROR).
     */
    @Test
    public void testStatusLevelAsString() {
        // Create a minimal concrete instance of the abstract servlet base.
        ViewStatusMessagesServletBase servlet = new ViewStatusMessagesServletBase() {
            @Override
            protected StatusManager getStatusManager() {
                // The method is never used in this test, so a mock is sufficient.
                return Mockito.mock(StatusManager.class);
            }
        };

        // INFO level
        Status infoStatus = new Status(Status.INFO, "info message");
        assertThat(servlet.statusLevelAsString(infoStatus), is("INFO"));

        // WARN level
        Status warnStatus = new Status(Status.WARN, "warn message");
        assertThat(servlet.statusLevelAsString(warnStatus), is("WARN"));

        // ERROR level
        Status errorStatus = new Status(Status.ERROR, "error message");
        assertThat(servlet.statusLevelAsString(errorStatus), is("ERROR"));
    }
}
