package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the {@link StatusBase#toString()} implementation.
 */
public class StatusBase_toString_11_STest {

    @Test
    public void testToString() {
        // Create a concrete instance of StatusBase (it is not abstract in Logback)
        StatusBase status = new StatusBase();

        // Prepare test data
        String testMessage = "sample message";
        String testOrigin = "originObject";
        RuntimeException testException = new RuntimeException("boom");

        // Populate the status object
        status.setLevel(Status.ERROR);          // level 2 → "ERROR"
        status.setMessage(testMessage);
        status.setOrigin(testOrigin);
        status.setThrowable(testException);

        // Invoke toString()
        String result = status.toString();

        // Verify that the string contains the expected fragments
        assertThat(result, Matchers.containsString("ERROR"));
        assertThat(result, Matchers.containsString(testMessage));
        assertThat(result, Matchers.containsString(testOrigin));
        // The throwable is rendered via its toString(), which for RuntimeException includes the class name and message
        assertThat(result, Matchers.containsString(RuntimeException.class.getSimpleName()));
        assertThat(result, Matchers.containsString("boom"));
    }
}
