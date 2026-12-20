package ch.qos.logback.core.status;

import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link StatusBase#toString()} implementation.
 */
public class StatusBase_toString_11_STest {

    /**
     * Concrete implementation of {@link StatusBase} that exposes the protected
     * mutator methods for testing purposes.
     */
    private static class ConcreteStatus extends StatusBase {
        public void setLevelPublic(int level) {
            setLevel(level);
        }

        public void setMessagePublic(String message) {
            setMessage(message);
        }

        public void setOriginPublic(String origin) {
            setOrigin(origin);
        }

        public void setThrowablePublic(Throwable t) {
            setThrowable(t);
        }
    }

    @Test
    public void testToString() {
        // Create a concrete instance of StatusBase
        ConcreteStatus status = new ConcreteStatus();

        // Prepare test data
        String testMessage = "sample message";
        String testOrigin = "originObject";
        RuntimeException testException = new RuntimeException("boom");

        // Populate the status object using the public wrappers
        status.setLevelPublic(Status.ERROR);          // level 2 → "ERROR"
        status.setMessagePublic(testMessage);
        status.setOriginPublic(testOrigin);
        status.setThrowablePublic(testException);

        // Invoke toString()
        String result = status.toString();

        // Verify that the string contains the expected fragments
        assertThat(result, Matchers.containsString("ERROR"));
        assertThat(result, Matchers.containsString(testMessage));
        assertThat(result, Matchers.containsString(testOrigin));
        assertThat(result, Matchers.containsString(RuntimeException.class.getSimpleName()));
        assertThat(result, Matchers.containsString("boom"));
    }
}
