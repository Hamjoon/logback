package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

/**
 * Test class for {@link SaxEvent#getLocator()}.
 */
public class SaxEvent_getLocator_2_STest {

    @Test
    public void testGetLocator() {
        // Arrange: create mocks for the dependencies required by SaxEvent
        Locator mockLocator = Mockito.mock(Locator.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        String elementName = "sampleElement";

        // Act: instantiate SaxEvent with the mocked Locator
        SaxEvent saxEvent = new SaxEvent(mockLocator, elementName, mockAttributes);

        // Assert: the locator returned by getLocator() must be the same instance that was supplied
        assertThat(saxEvent.getLocator(), Matchers.sameInstance(mockLocator));
    }
}
