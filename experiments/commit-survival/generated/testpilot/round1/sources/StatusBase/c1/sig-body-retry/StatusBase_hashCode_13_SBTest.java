package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Objects;

/**
 * Tests for {@link StatusBase#hashCode()}.
 */
public class StatusBase_hashCode_13_SBTest {

    @Test
    public void testHashCode() {
        // Create a concrete instance of the abstract StatusBase via an anonymous subclass.
        // Use a null level because the test environment does not provide the
        // ch.qos.logback.classic.Level class.
        StatusBase status = new StatusBase(null, "Test message", null) {};

        // Compute the expected hash code using the same logic as the implementation.
        int expectedHash = Objects.hash(status.getLevel(), status.getMessage(), status.getTimestamp());

        // Verify that the hashCode method returns the expected value.
        assertEquals("hashCode should be based on level, message and timestamp",
                     expectedHash, status.hashCode());
    }
}
