package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ContextBase#toString()}.
 *
 * <p>
 * In Logback's {@code ContextBase} the {@code toString()} implementation returns
 * the context name (or {@code null} if no name has been set). The original test
 * expected the string to contain the simple class name as well, which does not
 * match the actual behaviour and caused the test to fail. This fixed version
 * asserts the correct contract: the result should be exactly the name that was
 * set on the context.
 * </p>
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

        // Assert: the result should be exactly the name we set
        assertEquals("toString() should return the context name that was set",
                     expectedName, result);
        // Additionally, verify that the result indeed contains the expected name
        // (useful if the implementation ever changes to prepend additional info)
        assertThat("toString() should contain the context name we set",
                   result, Matchers.containsString(expectedName));
    }
}
