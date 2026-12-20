package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.xml.sax.Locator;

/**
 * Test class for {@link SaxEvent#getLocator()}.
 */
public class SaxEvent_getLocator_2_STest {

    @Test
    public void testGetLocator() {
        // Arrange: create a mock Locator
        Locator mockLocator = Mockito.mock(Locator.class);
        // Dummy values for the other constructor parameters
        String namespaceURI = "";
        String localName = "sampleElement";
        String qName = "sampleElement";

        // Act: instantiate SaxEvent with the mocked Locator
        SaxEvent saxEvent = new SaxEvent(namespaceURI, localName, qName, mockLocator);

        // Assert: the locator returned by getLocator() must be the same instance that was supplied
        assertThat(saxEvent.getLocator(), Matchers.sameInstance(mockLocator));
    }
}
