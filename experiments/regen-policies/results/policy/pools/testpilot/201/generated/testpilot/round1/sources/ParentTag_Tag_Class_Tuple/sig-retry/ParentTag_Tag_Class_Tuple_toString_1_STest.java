package ch.qos.logback.core.joran.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ParentTag_Tag_Class_Tuple#toString()}.
 */
public class ParentTag_Tag_Class_Tuple_toString_1_STest {

    @Test
    public void testToString() {
        // Arrange: create a tuple with known values
        String parentTag = "parentTagValue";
        String tag = "tagValue";
        Class<?> clazz = String.class;
        // The constructor of ParentTag_Tag_Class_Tuple expects the class name as a String,
        // not a Class object, so we pass the fully‑qualified class name.
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(parentTag, tag, clazz.getName());

        // Act: obtain the string representation
        String result = tuple.toString();

        // Assert: the result is non‑null and contains the supplied values in a readable form
        assertNotNull("toString() should not return null", result);
        assertThat("toString() should contain the parent tag",
                result, Matchers.containsString(parentTag));
        assertThat("toString() should contain the tag",
                result, Matchers.containsString(tag));
        assertThat("toString() should contain the class name",
                result, Matchers.containsString(clazz.getName()));
        // Optionally verify that the class name appears at the beginning (common format)
        assertThat("toString() should start with the class name",
                result, Matchers.startsWith(ParentTag_Tag_Class_Tuple.class.getSimpleName()));
    }
}
