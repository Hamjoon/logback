package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.EventPlayer;
import ch.qos.logback.core.joran.spi.JoranInterpreter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpreter#getEventPlayer()}.
 */
public class SaxEventInterpreter_getEventPlayer_1_STest {

    @Test
    public void testGetEventPlayer() {
        // Arrange: create a SaxEventInterpreter with a simple context.
        Context context = new ContextBase();
        SaxEventInterpreter interpreter = new SaxEventInterpreter();
        interpreter.setContext(context);

        // Act: obtain the EventPlayer.
        EventPlayer player = interpreter.getEventPlayer();

        // Assert: the player must be non‑null and of the correct type.
        assertNotNull("EventPlayer should not be null", player);
        assertTrue("Returned object should implement EventPlayer", player instanceof EventPlayer);

        // Act & Assert: playing the events on a mock JoranInterpreter must not throw.
        JoranInterpreter mockInterpreter = Mockito.mock(JoranInterpreter.class);
        try {
            player.play(mockInterpreter);
        } catch (Exception e) {
            fail("Calling play on the EventPlayer should not throw, but got: " + e);
        }

        // No specific interactions are required for this simple test, but we verify that
        // the mock was not interacted with (i.e., an empty event list is handled gracefully).
        Mockito.verifyNoInteractions(mockInterpreter);
    }
}
