package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import static org.junit.Assert.assertSame;
import static org.junit.Assert.fail;

public class SaxEvent_getLocator_2_SBTest {

    @Test
    public void testGetLocator() {
        // Arrange: create a mock Locator and a SaxEvent instance
        Locator mockLocator = Mockito.mock(Locator.class);
        SaxEvent event = new SaxEvent();

        // Use reflection to inject the mock Locator into the private 'locator' field
        try {
            java.lang.reflect.Field locatorField = SaxEvent.class.getDeclaredField("locator");
            locatorField.setAccessible(true);
            locatorField.set(event, mockLocator);
        } catch (Exception e) {
            fail("Failed to set locator via reflection: " + e);
        }

        // Act: retrieve the locator via the getter
        Locator returnedLocator = event.getLocator();

        // Assert: the returned locator should be the same instance that was injected
        assertSame("SaxEvent#getLocator() should return the locator that was set", mockLocator, returnedLocator);
    }
}
