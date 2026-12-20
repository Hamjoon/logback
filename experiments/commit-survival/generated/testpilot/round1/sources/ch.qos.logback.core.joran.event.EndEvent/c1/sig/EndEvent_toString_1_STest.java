package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.EndEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class EndEvent_toString_1_STest {

    @Test
    public void testToString() {
        // Arrange
        String elementName = "sampleElement";
        int depth = 3;
        EndEvent event = new EndEvent(elementName, depth);

        // Act
        String result = event.toString();

        // Assert
        assertNotNull("toString should not return null", result);
        // The string representation should contain both the element name and the depth value.
        assertThat(result, Matchers.allOf(
                Matchers.containsString(elementName),
                Matchers.containsString(Integer.toString(depth))
        ));
    }
}
