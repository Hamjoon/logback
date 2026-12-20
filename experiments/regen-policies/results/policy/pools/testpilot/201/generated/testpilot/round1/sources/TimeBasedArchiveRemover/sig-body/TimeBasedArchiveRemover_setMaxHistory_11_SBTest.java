package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_setMaxHistory_11_SBTest {

    @Test
    public void testSetMaxHistory() {
        // Arrange: create a new remover instance
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover();

        // The default maxHistory should be UNBOUNDED_HISTORY as defined by CoreConstants
        assertEquals(CoreConstants.UNBOUNDED_HISTORY, remover.getMaxHistory());

        // Act & Assert: set a positive maxHistory value and verify it is stored correctly
        remover.setMaxHistory(7);
        assertEquals(7, remover.getMaxHistory());

        // Act & Assert: set zero (meaning no history) and verify
        remover.setMaxHistory(0);
        assertEquals(0, remover.getMaxHistory());

        // Act & Assert: set a negative value (the method does not guard against it,
        // so the internal state should reflect the exact value passed)
        remover.setMaxHistory(-3);
        assertEquals(-3, remover.getMaxHistory());
    }
}
