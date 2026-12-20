package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.EndEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class EndEvent_toString_1_STest {

    @Test
    public void testToString() {
        // Arrange
        String elementName = "sampleElement";
        EndEvent event = new EndEvent(elementName);

        // Act
        String result = event.toString();

        // Assert
        assertThat("toString should contain the element name", result,
                Matchers.containsString(elementName));
        assertThat("toString should start with the class name", result,
                Matchers.startsWith("EndEvent"));
    }
}
