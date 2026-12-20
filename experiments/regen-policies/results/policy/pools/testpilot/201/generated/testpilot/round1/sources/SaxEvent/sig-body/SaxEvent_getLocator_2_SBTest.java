package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.xml.sax.Locator;

public class SaxEvent_getLocator_2_SBTest {

    @Test
    public void testGetLocator() {
        // Create a SaxEvent instance
        SaxEvent event = new SaxEvent();

        // Initially the locator should be null
        assertNull("Locator should be null before it is set", event.getLocator());

        // Create a mock Locator
        Locator mockLocator = Mockito.mock(Locator.class);

        // Set the mock locator on the event
        event.setLocator(mockLocator);

        // Retrieve the locator and verify it is the same instance we set
        Locator retrieved = event.getLocator();
        assertSame("Retrieved locator should be the same instance that was set", mockLocator, retrieved);
    }
}
