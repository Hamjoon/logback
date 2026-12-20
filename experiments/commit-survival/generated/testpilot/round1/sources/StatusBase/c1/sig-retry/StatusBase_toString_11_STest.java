package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Fixed test for {@link StatusBase#toString()}.
 * <p>
 * {@code StatusBase} is abstract, so we use a concrete subclass
 * ({@link ErrorStatus}) to create an instance.
 */
public class StatusBase_toString_11_STest {

    @Test
    public void testToString() {
        // Arrange: create a concrete StatusBase instance with known values
        int level = Status.ERROR;               // corresponds to the integer 2
        String message = "sample message";
        String origin = "myOrigin";

        // ErrorStatus sets the level to Status.ERROR internally
        StatusBase status = new ErrorStatus(message, origin);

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
