package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.StaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test class for {@link StaxEvent#getName()}.
 */
public class StaxEvent_getName_1_STest {

    @Test
    public void testGetName() {
        // Arrange: create a StaxEvent with a known name.
        String expectedName = "sampleElement";
        StaxEvent event = new StaxEvent(expectedName, StaxEvent.START_ELEMENT);

        // Act: retrieve the name via the getter.
        String actualName = event.getName();

        // Assert: the returned name matches the one supplied at construction.
        assertEquals("The name returned by getName() should match the constructor argument", expectedName, actualName);
        // Additional sanity check using Hamcrest.
        assertThat(actualName, Matchers.is(expectedName));
    }
}
