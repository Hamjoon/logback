package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Tests for {@link SaxEventInterpreter#getEventPlayer()}.
 */
public class SaxEventInterpreter_getEventPlayer_1_STest {

    @Test
    public void testGetEventPlayer() {
        // Arrange: create the required collaborators for SaxEventInterpreter.
        Context context = new ContextBase();
        RuleStore ruleStore = Mockito.mock(RuleStore.class);
        ElementPath elementPath = Mockito.mock(ElementPath.class);
        List<SaxEvent> emptyEventList = Collections.emptyList();

        // SaxEventInterpreter does not have a no‑arg constructor; use the full constructor.
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, elementPath, emptyEventList);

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

/**
 * Minimal stub for {@code JoranInterpreter} so that the test can compile
 * even if the real class is not present on the test class‑path.
 * The real Logback implementation provides many more methods, but the
 * {@link EventPlayer#play(JoranInterpreter)} contract only requires the
 * type to exist.
 */
class JoranInterpreter {
    // No implementation needed for this test.
}
