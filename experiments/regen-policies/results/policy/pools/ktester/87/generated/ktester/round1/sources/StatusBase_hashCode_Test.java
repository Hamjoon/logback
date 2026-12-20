package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import java.util.Objects;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StatusBase_hashCode_Test {

    private static final String MESSAGE = "test-message";

    private static final Object ORIGIN = new Object();

    /**
     * Verify that {@code hashCode()} returns the same value as
     * {@code Objects.hash(level, message, timestamp)} for a freshly
     * created status object.
     */
    @Test
    void hashCodeMatchesObjectsHash() {
        // Use a concrete subclass (InfoStatus) – it delegates to the
        // protected constructor of StatusBase.
        InfoStatus status = new InfoStatus(MESSAGE, ORIGIN);
        int expected = Objects.hash(status.getLevel(), status.getMessage(), status.getTimestamp());
        Assertions.assertEquals(expected, status.hashCode(), "hashCode() does not match Objects.hash(level, message, timestamp)");
    }

    /**
     * Two different {@code StatusBase} instances that differ in at least
     * one of the fields used for hash calculation must produce different
     * hash codes.
     */
    @Test
    void hashCodeDiffersWhenFieldsDiffer() {
        // First status – INFO level
        InfoStatus status1 = new InfoStatus(MESSAGE, ORIGIN);
        // Second status – WARN level (different level)
        WarnStatus status2 = new WarnStatus(MESSAGE, ORIGIN);
        // It is possible (though highly unlikely) for two different
        // objects to have the same hash code, but for the purpose of this
        // unit test we assert inequality to catch obvious implementation
        // errors.
        Assertions.assertNotEquals(status1.hashCode(), status2.hashCode(), "hashCode() should differ when the level differs");
        // Third status – same level as status1 but different message
        InfoStatus status3 = new InfoStatus("different-message", ORIGIN);
        Assertions.assertNotEquals(status1.hashCode(), status3.hashCode(), "hashCode() should differ when the message differs");
        // Fourth status – same level and message but we artificially
        // modify the timestamp to a different value.
        InfoStatus status4 = new InfoStatus(MESSAGE, ORIGIN);
        // Force a different timestamp (sleep ensures the system clock moves)
        try {
            Thread.sleep(1);
        } catch (InterruptedException ignored) {
        }
        // Re‑create to get a later timestamp
        InfoStatus status5 = new InfoStatus(MESSAGE, ORIGIN);
        Assertions.assertNotEquals(status4.hashCode(), status5.hashCode(), "hashCode() should differ when the timestamp differs");
    }
}
