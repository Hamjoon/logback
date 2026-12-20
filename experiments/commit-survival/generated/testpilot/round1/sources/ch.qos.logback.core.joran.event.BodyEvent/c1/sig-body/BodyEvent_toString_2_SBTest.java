package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.BodyEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.xml.sax.Locator;
import org.mockito.Mockito;

public class BodyEvent_toString_2_SBTest {

    @Test
    public void testToString() {
        // Arrange
        String text = "sample body text";
        Locator locator = Mockito.mock(Locator.class);
        Mockito.when(locator.getLineNumber()).thenReturn(123);
        Mockito.when(locator.getColumnNumber()).thenReturn(45);

        BodyEvent event = new BodyEvent(text, locator);

        // Act
        String actual = event.toString();

        // Assert
        String expected = "BodyEvent(" + text + ")" + 123 + "," + 45;
        assertEquals(expected, actual);
    }
}
