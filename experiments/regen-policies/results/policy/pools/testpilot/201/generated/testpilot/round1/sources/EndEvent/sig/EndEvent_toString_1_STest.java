package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.EndEvent;
import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EndEvent_toString_1_STest {

    @Test
    public void testToString() {
        // Arrange: create an EndEvent with known values
        EndEvent event = new EndEvent("myElement", 42, 7);

        // Act: obtain its string representation
        String result = event.toString();

        // Assert: the string must contain the element name and the line/column numbers
        assertThat(result, allOf(
                containsString("myElement"),
                containsString("42"),
                containsString("7")
        ));
    }
}
