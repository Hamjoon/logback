package ch.qos.logback.core.joran.event.stax;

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

        // The current Logback implementation uses an {@code EventType} enum
        // to represent the type of a StaxEvent.  Use the enum constant for a
        // start‑element event.
        StaxEvent.EventType startElement = StaxEvent.EventType.START_ELEMENT;
        StaxEvent event = new StaxEvent(expectedName, startElement);

        // Act: retrieve the name via the getter.
        String actualName = event.getName();

        // Assert: the returned name matches the one supplied at construction.
        assertEquals("The name returned by getName() should match the constructor argument",
                     expectedName, actualName);
        // Additional sanity check using Hamcrest.
        assertThat(actualName, Matchers.is(expectedName));
    }
}
