package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StatusBase_hashCode_13_SBTest {

    @Test
    public void testHashCode() {
        // Create first StatusBase instance with specific state
        StatusBase statusA = new StatusBase() {};
        statusA.setLevel(Status.Level.ERROR);
        statusA.setMessage("same message");
        statusA.setTimestamp(1_600_000_000L);

        // Create second instance with identical state
        StatusBase statusB = new StatusBase() {};
        statusB.setLevel(Status.Level.ERROR);
        statusB.setMessage("same message");
        statusB.setTimestamp(1_600_000_000L);

        // Hash codes must be equal because the contributing fields are equal
        assertThat(statusA.hashCode(), is(statusB.hashCode()));

        // Change one field (message) and verify hash code changes
        StatusBase statusC = new StatusBase() {};
        statusC.setLevel(Status.Level.ERROR);
        statusC.setMessage("different message");
        statusC.setTimestamp(1_600_000_000L);

        // It is highly unlikely that the hash codes collide after the change
        assertThat(statusA.hashCode(), not(is(statusC.hashCode())));

        // Change another field (level) and verify hash code changes again
        StatusBase statusD = new StatusBase() {};
        statusD.setLevel(Status.Level.WARN);
        statusD.setMessage("same message");
        statusD.setTimestamp(1_600_000_000L);

        assertThat(statusA.hashCode(), not(is(statusD.hashCode())));

        // Change timestamp and verify hash code changes
        StatusBase statusE = new StatusBase() {};
        statusE.setLevel(Status.Level.ERROR);
        statusE.setMessage("same message");
        statusE.setTimestamp(1_600_000_001L);

        assertThat(statusA.hashCode(), not(is(statusE.hashCode())));
    }
}
