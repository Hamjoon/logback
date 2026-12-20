package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class SaxEventInterpreter_getEventPlayer_1_SBTest {

    @Test
    public void testGetEventPlayer() {
        // Arrange: create a minimal, valid interpreter instance.
        // The SaxEventInterpreter constructor accepts a Context and an ActionMap.
        // Passing null for the ActionMap is sufficient for exercising getEventPlayer().
        Context context = new ContextBase();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, null);

        // Act: retrieve the EventPlayer twice.
        Object playerFirstCall = interpreter.getEventPlayer();
        Object playerSecondCall = interpreter.getEventPlayer();

        // Assert: the returned object is non‑null and the same instance each time.
        assertNotNull("EventPlayer should not be null", playerFirstCall);
        assertSame("Subsequent calls must return the same EventPlayer instance",
                playerFirstCall, playerSecondCall);
    }
}
