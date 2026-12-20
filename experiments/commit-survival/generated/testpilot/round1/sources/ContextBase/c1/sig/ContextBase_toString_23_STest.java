package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ContextBase#toString()}.
 */
public class ContextBase_toString_23_STest {

    @Test
    public void testToString() {
        // Arrange: create a ContextBase and give it a distinct name
        ContextBase context = new ContextBase();
        String expectedName = "myTestContext";
        context.setName(expectedName);

        // Act: obtain the string representation
        String result = context.toString();

        // Assert: the result should contain the simple class name and the name we set
        assertThat("toString() should contain the simple class name",
                result, Matchers.containsString(context.getClass().getSimpleName()));
        assertThat("toString() should contain the context name we set",
                result, Matchers.containsString(expectedName));
    }
}
