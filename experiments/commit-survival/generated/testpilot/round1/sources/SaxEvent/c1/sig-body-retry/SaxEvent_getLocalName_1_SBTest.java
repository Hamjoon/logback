package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

public class SaxEvent_getLocalName_1_SBTest {

    @Test
    public void testGetLocalName() {
        // Arrange: create mocks for the dependencies required by SaxEvent
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        Locator mockLocator = Mockito.mock(Locator.class);
        String expectedLocalName = "myLocalName";

        // Act: instantiate SaxEvent with the expected local name.
        // The SaxEvent constructor expects the QName first and the local name second.
        SaxEvent event = new SaxEvent("myQName", expectedLocalName, mockAttributes, mockLocator);
        String actualLocalName = event.getLocalName();

        // Assert: verify that the getter returns the value supplied to the constructor
        assertEquals(expectedLocalName, actualLocalName);
        assertThat(actualLocalName, Matchers.is(expectedLocalName));
    }
}
