package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_setMaxHistory_11_SBTest {

    @Test
    public void testSetMaxHistory() {
        // Create the object under test
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover();

        // Verify the default value (unbounded history)
        assertEquals("Default maxHistory should be UNBOUNDED_HISTORY",
                CoreConstants.UNBOUNDED_HISTORY, remover.getMaxHistory());

        // Set a positive maxHistory and verify the change
        int newHistory = 7;
        remover.setMaxHistory(newHistory);
        assertEquals("maxHistory should be updated to the value passed to setMaxHistory",
                newHistory, remover.getMaxHistory());

        // Set zero and verify (zero is a valid value meaning no history retained)
        remover.setMaxHistory(0);
        assertEquals("maxHistory should accept zero", 0, remover.getMaxHistory());

        // Set a negative value other than UNBOUNDED_HISTORY and verify it is stored as‑is
        int negativeHistory = -5;
        remover.setMaxHistory(negativeHistory);
        assertEquals("maxHistory should store arbitrary negative values as‑is",
                negativeHistory, remover.getMaxHistory());
    }
}
