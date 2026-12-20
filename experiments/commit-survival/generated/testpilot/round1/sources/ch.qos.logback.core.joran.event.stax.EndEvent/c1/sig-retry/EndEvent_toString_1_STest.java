package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.EndEvent;
import ch.qos.logback.core.joran.spi.Location;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Fixed test for {@link EndEvent#toString()}.
 *
 * The original test failed because {@link EndEvent} requires a {@link Location}
 * argument in its constructor.  This version supplies a minimal anonymous
 * implementation of {@code Location} that returns dummy values.
 */
public class EndEvent_toString_1_STest {

    @Test
    public void testToString() {
        // Arrange
        String elementName = "sampleElement";

        // Provide a simple stub Location – only the methods required by the
        // constructor are implemented, returning harmless placeholder values.
        Location dummyLocation = new Location() {
            @Override public int getLineNumber()   { return -1; }
            @Override public int getColumnNumber() { return -1; }
            @Override public String getFileName()  { return "dummy.xml"; }
            @Override public String getPackageName() { return ""; }
        };

        EndEvent event = new EndEvent(elementName, dummyLocation);

        // Act
        String result = event.toString();

        // Assert
        assertThat("toString should contain the element name", result,
                Matchers.containsString(elementName));
        assertThat("toString should start with the class name", result,
                Matchers.startsWith("EndEvent"));
    }
}
