package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.Location;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BodyEvent#getText()}.
 *
 * The {@link BodyEvent} constructor requires a {@link Location} argument,
 * therefore a mock {@code Location} is supplied for the purpose of these
 * unit tests.
 */
public class BodyEvent_getText_1_STest {

    @Test
    public void testGetText() {
        // Arrange – a mock Location (its behaviour is irrelevant for this test)
        Location mockLocation = Mockito.mock(Location.class);

        // Normal non‑null text
        String expected = "sample text";
        BodyEvent event = new BodyEvent(expected, mockLocation);
        assertEquals(
                "The text returned should match the one supplied to the constructor",
                expected,
                event.getText()
        );

        // Null text handling
        BodyEvent nullEvent = new BodyEvent(null, mockLocation);
        assertNull(
                "getText() should return null when the BodyEvent was constructed with null",
                nullEvent.getText()
        );
    }
}
