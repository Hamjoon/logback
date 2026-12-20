package ch.qos.logback.core.joran.event.stax;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Locator;

/**
 * Fixed test for {@link BodyEvent#toString()}.
 *
 * The original test used a constructor that does not exist in the current
 * version of {@code BodyEvent}.  The class now provides a constructor that
 * only takes the body text; the {@link Locator} must be set afterwards via
 * {@code setLocation(Locator)} (inherited from {@code StaxEventBase}).
 *
 * This test creates a mock {@link Locator}, assigns it to the event and
 * verifies that the string representation matches the expected format:
 * {@code BodyEvent(sample)10,20}.
 */
public class BodyEvent_toString_3_SBTest {

    @Test
    public void testToString() {
        // Arrange: mock a Locator with known line/column numbers
        Locator mockLocation = Mockito.mock(Locator.class);
        Mockito.when(mockLocation.getLineNumber()).thenReturn(10);
        Mockito.when(mockLocation.getColumnNumber()).thenReturn(20);

        // BodyEvent with sample text (constructor only takes the text)
        BodyEvent event = new BodyEvent("sample");
        // Set the mocked location on the event
        event.setLocation(mockLocation);

        // Act: obtain the string representation
        String result = event.toString();

        // Assert: verify the format matches the implementation contract
        assertEquals("BodyEvent(sample)10,20", result);
    }
}
