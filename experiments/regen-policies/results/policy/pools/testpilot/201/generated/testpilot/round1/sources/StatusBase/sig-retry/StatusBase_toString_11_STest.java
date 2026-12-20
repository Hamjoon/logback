package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link StatusBase#toString()} implementation.
 */
public class StatusBase_toString_11_STest {

    // Simple concrete subclass to allow instantiation of the abstract StatusBase.
    private static class SimpleStatus extends StatusBase {
        SimpleStatus(int level, String message, Throwable t) {
            super(level, message, t);
        }
    }

    @Test
    public void testToString() {
        // ----- case with a throwable -------------------------------------------------
        IllegalArgumentException iae = new IllegalArgumentException("bad argument");
        SimpleStatus withThrowable = new SimpleStatus(Status.ERROR, "Error occurred", iae);
        String s1 = withThrowable.toString();

        // Verify that the level string, message and throwable details are present.
        assertThat(s1, Matchers.containsString("ERROR"));
        assertThat(s1, Matchers.containsString("Error occurred"));
        assertThat(s1, Matchers.containsString(IllegalArgumentException.class.getName()));
        assertThat(s1, Matchers.containsString("bad argument"));
        // The format uses the word “in” (no parentheses) to separate level and throwable.
        assertThat(s1, Matchers.containsString(" in "));
        // No parentheses should appear in the string.
        assertThat(s1, Matchers.not(Matchers.containsString("(")));
        assertThat(s1, Matchers.not(Matchers.containsString(")")));

        // ----- case without a throwable ---------------------------------------------
        SimpleStatus withoutThrowable = new SimpleStatus(Status.WARN, "Watch out", null);
        String s2 = withoutThrowable.toString();

        // Verify that the level string and message are present, but no throwable info.
        assertThat(s2, Matchers.containsString("WARN"));
        assertThat(s2, Matchers.containsString("Watch out"));
        // When there is no throwable the string must not contain the word “in”.
        assertThat(s2, Matchers.not(Matchers.containsString(" in ")));
        // No parentheses should appear either.
        assertThat(s2, Matchers.not(Matchers.containsString("(")));
        assertThat(s2, Matchers.not(Matchers.containsString(")")));
    }
}
