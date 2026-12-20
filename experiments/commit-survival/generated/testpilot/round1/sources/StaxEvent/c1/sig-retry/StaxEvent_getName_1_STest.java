package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.StaxEvent;
import ch.qos.logback.core.joran.spi.Location;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Unit test for {@link StaxEvent#getName()}.
 */
public class StaxEvent_getName_1_STest {

    @Test
    public void testGetName() {
        // Arrange: create a mock Location (the actual values are irrelevant for this test)
        Location mockLocation = Mockito.mock(Location.class);

        // The name we expect the StaxEvent to expose.
        String expectedName = "testElement";

        // Act: construct the StaxEvent with the expected name and the mocked Location.
        StaxEvent staxEvent = new StaxEvent(expectedName, mockLocation);

        // Assert: getName() should return the name supplied to the constructor.
        String actualName = staxEvent.getName();
        assertThat(actualName, is(expectedName));
        assertNotNull(actualName);
    }
}
