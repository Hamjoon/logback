package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ContextBase_toString_24_STest {

    @Test
    public void testToString() {
        // Arrange: create a ContextBase and configure it
        ContextBase context = new ContextBase();
        context.setName("TestContext");
        context.putProperty("foo", "bar");
        context.putProperty("baz", "qux");

        // Act: obtain the string representation
        String result = context.toString();

        // Assert: the result should not be null and must contain the name
        assertNotNull("toString() should not return null", result);
        assertThat(result, Matchers.containsString("TestContext"));
        // ContextBase's toString() only returns the context name, not its properties.
        // Therefore we no longer assert that the properties appear in the string.
    }
}
