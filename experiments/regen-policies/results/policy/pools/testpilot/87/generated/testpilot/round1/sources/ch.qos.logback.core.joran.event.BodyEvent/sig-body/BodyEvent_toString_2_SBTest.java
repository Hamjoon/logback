package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.BodyEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.xml.sax.Locator;

public class BodyEvent_toString_2_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a mock Locator with known line/column numbers
        Locator locatorMock = Mockito.mock(Locator.class);
        Mockito.when(locatorMock.getLineNumber()).thenReturn(10);
        Mockito.when(locatorMock.getColumnNumber()).thenReturn(20);

        // BodyEvent with sample text and the mocked locator
        String sampleText = "sample body text";
        BodyEvent event = new BodyEvent(sampleText, locatorMock);

        // Act: invoke toString()
        String result = event.toString();

        // Assert: verify the format matches the implementation contract
        String expected = "BodyEvent(" + sampleText + ")" + 10 + "," + 20;
        assertEquals("BodyEvent.toString() should format text and locator correctly", expected, result);
    }
}
