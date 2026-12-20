package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.EndEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Locator;

public class EndEvent_toString_1_SBTest {

    @Test
    public void testToString() {
        // Arrange: mock a Locator that returns known line/column numbers
        Locator locator = Mockito.mock(Locator.class);
        Mockito.when(locator.getLineNumber()).thenReturn(42);
        Mockito.when(locator.getColumnNumber()).thenReturn(7);

        // Act: create the EndEvent and obtain its string representation
        // The EndEvent constructor expects three String arguments before the Locator.
        // Provide dummy (empty) strings for the additional parameters that are not
        // relevant to the toString output we are testing.
        EndEvent event = new EndEvent("testTag", "", "", locator);
        String actual = event.toString();

        // Assert: verify the format matches the implementation contract
        String expected = "  EndEvent(testTag)  [42,7]";
        assertEquals(expected, actual);
    }
}
