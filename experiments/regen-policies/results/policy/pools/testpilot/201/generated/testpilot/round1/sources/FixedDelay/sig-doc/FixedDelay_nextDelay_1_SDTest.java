package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;
import static org.junit.Assert.*;

public class FixedDelay_nextDelay_1_SDTest {

    @Test
    public void testNextDelay() {
        // Arrange: create a FixedDelay instance and set an initial delay
        FixedDelay fixedDelay = new FixedDelay();
        long initialDelay = 1234L;
        fixedDelay.setDelay(initialDelay);

        // Act & Assert: nextDelay should consistently return the initially set value
        for (int i = 0; i < 5; i++) {
            assertEquals("nextDelay should return the initially configured delay",
                         initialDelay, fixedDelay.nextDelay());
        }

        // Change the delay to a different value
        long newDelay = 5678L;
        fixedDelay.setDelay(newDelay);

        // Act & Assert: nextDelay should now return the updated value
        for (int i = 0; i < 5; i++) {
            assertEquals("nextDelay should reflect the updated delay",
                         newDelay, fixedDelay.nextDelay());
        }
    }
}
