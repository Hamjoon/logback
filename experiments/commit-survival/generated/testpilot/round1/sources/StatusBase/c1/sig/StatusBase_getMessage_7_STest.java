package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link StatusBase#getMessage()}.
 */
public class StatusBase_getMessage_7_STest {

    @Test
    public void testGetMessage() {
        // Normal, non‑null message
        StatusBase statusWithMessage = new StatusBase(0, "expected message", null) {
            // No additional behaviour needed
        };
        assertEquals("The message should be returned unchanged", "expected message", statusWithMessage.getMessage());

        // Null message should be returned as null (no NPE)
        StatusBase statusWithNullMessage = new StatusBase(0, null, null) {
            // No additional behaviour needed
        };
        assertNull("The message should be null when constructed with a null value", statusWithNullMessage.getMessage());
    }
}
