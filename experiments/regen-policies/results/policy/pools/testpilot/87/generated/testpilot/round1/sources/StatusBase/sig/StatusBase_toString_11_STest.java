package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

/**
 * Tests for {@link StatusBase#toString()}.
 */
public class StatusBase_toString_11_STest {

    @Test
    public void testToString() {
        // --------------------------------------------------------------------
        // Scenario 1 – a status that carries a throwable
        // --------------------------------------------------------------------
        IllegalArgumentException exception = new IllegalArgumentException("bad");
        StatusBase statusWithThrowable = new StatusBase(Status.ERROR, "Something went wrong", exception) {
            // No additional behaviour required for the test
        };

        String withThrowableStr = statusWithThrowable.toString();

        // The string must contain the level name, the message and details about the throwable
        assertThat(withThrowableStr, Matchers.allOf(
                Matchers.containsString("ERROR"),
                Matchers.containsString("Something went wrong"),
                Matchers.containsString(IllegalArgumentException.class.getSimpleName()),
                Matchers.containsString("bad")
        ));

        // --------------------------------------------------------------------
        // Scenario 2 – a status without a throwable
        // --------------------------------------------------------------------
        StatusBase statusWithoutThrowable = new StatusBase(Status.INFO, "simple message", null) {
            // No additional behaviour required for the test
        };

        String withoutThrowableStr = statusWithoutThrowable.toString();

        // The string must contain the level name and the message, but must not mention any throwable
        assertThat(withoutThrowableStr, Matchers.allOf(
                Matchers.containsString("INFO"),
                Matchers.containsString("simple message")
        ));
        assertThat(withoutThrowableStr, Matchers.not(Matchers.containsString(IllegalArgumentException.class.getSimpleName())));
    }
}
