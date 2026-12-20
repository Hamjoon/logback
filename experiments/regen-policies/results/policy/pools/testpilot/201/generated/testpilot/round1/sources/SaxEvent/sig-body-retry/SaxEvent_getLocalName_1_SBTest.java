package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.xml.sax.Locator;
import org.mockito.Mockito;

/**
 * Test class for {@link SaxEvent#getLocalName()}.
 */
public class SaxEvent_getLocalName_1_SBTest {

    @Test
    public void testGetLocalName() {
        // Arrange
        String expectedLocalName = "testElement";
        String uri = "http://example.com";
        String qName = "prefix:testElement";

        // SaxEvent expects a Locator, not an Attributes instance.
        Locator locator = Mockito.mock(Locator.class);
        // (Optional) stub line number if needed elsewhere:
        // Mockito.when(locator.getLineNumber()).thenReturn(42);

        SaxEvent saxEvent = new SaxEvent(uri, expectedLocalName, qName, locator);

        // Act
        String actualLocalName = saxEvent.getLocalName();

        // Assert
        assertEquals(
                "The local name returned by getLocalName() should match the value supplied to the constructor.",
                expectedLocalName,
                actualLocalName);
    }
}
