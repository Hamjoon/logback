package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Fixed test for {@link StatusBase#getLevel()}.
 *
 * <p>
 * {@code StatusBase} is abstract, therefore it cannot be instantiated directly.
 * The test now uses a simple concrete subclass defined inside the test class.
 * This subclass merely forwards the protected constructors of {@code StatusBase}
 * and does not add any extra behaviour.
 * </p>
 */
public class StatusBase_getLevel_5_STest {

    /** Simple concrete implementation of {@link StatusBase} for testing purposes. */
    private static final class TestStatus extends StatusBase {
        TestStatus(int level, String message) {
            super(level, message);
        }

        TestStatus(int level, String message, Throwable t) {
            super(level, message, t);
        }
    }

    @Test
    public void testGetLevel() {
        // INFO level
        StatusBase infoStatus = new TestStatus(Status.INFO, "info message");
        assertEquals(Status.INFO, infoStatus.getLevel());

        // WARN level
        StatusBase warnStatus = new TestStatus(Status.WARN, "warn message");
        assertEquals(Status.WARN, warnStatus.getLevel());

        // ERROR level with a throwable
        Exception cause = new RuntimeException("boom");
        StatusBase errorStatus = new TestStatus(Status.ERROR, "error message", cause);
        assertEquals(Status.ERROR, errorStatus.getLevel());

        // Arbitrary custom level
        int customLevel = 42;
        StatusBase customStatus = new TestStatus(customLevel, "custom level message");
        assertThat(customStatus.getLevel(), Matchers.is(customLevel));
    }
}
