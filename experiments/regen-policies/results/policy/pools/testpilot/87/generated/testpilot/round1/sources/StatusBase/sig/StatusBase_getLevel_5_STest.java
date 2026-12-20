package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StatusBase_getLevel_5_STest {

    @Test
    public void testGetLevel() {
        // INFO level
        StatusBase infoStatus = new StatusBase(Status.INFO, "info message");
        assertEquals(Status.INFO, infoStatus.getLevel());

        // WARN level
        StatusBase warnStatus = new StatusBase(Status.WARN, "warn message");
        assertEquals(Status.WARN, warnStatus.getLevel());

        // ERROR level with a throwable
        Exception cause = new RuntimeException("boom");
        StatusBase errorStatus = new StatusBase(Status.ERROR, "error message", cause);
        assertEquals(Status.ERROR, errorStatus.getLevel());

        // Arbitrary custom level
        int customLevel = 42;
        StatusBase customStatus = new StatusBase(customLevel, "custom level message");
        assertThat(customStatus.getLevel(), Matchers.is(customLevel));
    }
}
