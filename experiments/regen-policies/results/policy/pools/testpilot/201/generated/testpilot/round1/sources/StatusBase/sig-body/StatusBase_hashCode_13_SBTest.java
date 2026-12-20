package ch.qos.logback.core.status;

import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_hashCode_13_SBTest {

    @Test
    public void testHashCode() {
        // Arrange: create two status objects with identical level, message and timestamp
        InfoStatus statusA = new InfoStatus("same message", this);
        InfoStatus statusB = new InfoStatus("same message", this);
        long fixedTimestamp = 1_617_000_000_000L; // arbitrary fixed point in time
        statusA.setTimestamp(fixedTimestamp);
        statusB.setTimestamp(fixedTimestamp);

        // Act & Assert: hashCodes must be equal because all contributing fields are equal
        assertEquals("Hash codes should be equal for identical state", statusA.hashCode(), statusB.hashCode());

        // Arrange: create a status with a different level but same message and timestamp
        WarnStatus statusC = new WarnStatus("same message", this);
        statusC.setTimestamp(fixedTimestamp);

        // Act & Assert: hashCode should differ because the level field is part of the hash computation
        assertNotEquals("Hash codes should differ when level differs", statusA.hashCode(), statusC.hashCode());

        // Arrange: create a status with a different message but same level and timestamp
        InfoStatus statusD = new InfoStatus("different message", this);
        statusD.setTimestamp(fixedTimestamp);

        // Act & Assert: hashCode should differ because the message field is part of the hash computation
        assertNotEquals("Hash codes should differ when message differs", statusA.hashCode(), statusD.hashCode());

        // Arrange: create a status with a different timestamp but same level and message
        InfoStatus statusE = new InfoStatus("same message", this);
        statusE.setTimestamp(fixedTimestamp + 1);

        // Act & Assert: hashCode should differ because the timestamp field is part of the hash computation
        assertNotEquals("Hash codes should differ when timestamp differs", statusA.hashCode(), statusE.hashCode());
    }
}
