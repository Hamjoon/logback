package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StatusBase_toString_11_STest {

    @Test
    public void testToString() {
        // Arrange: create a StatusBase instance with known values
        int level = 2;
        String message = "sample message";
        String origin = "myOrigin";
        StatusBase status = new StatusBase(level, message, origin);

        // Act: obtain the string representation
        String result = status.toString();

        // Assert: the result should contain the level, message and origin
        assertNotNull("toString() should not return null", result);
        assertThat(result, Matchers.allOf(
                Matchers.containsString(Integer.toString(level)),
                Matchers.containsString(message),
                Matchers.containsString(origin)
        ));
    }
}
