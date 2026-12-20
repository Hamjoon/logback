package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.ParentTag_Tag_Class_Tuple;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link ParentTag_Tag_Class_Tuple#toString()}.
 */
public class ParentTag_Tag_Class_Tuple_toString_1_STest {

    @Test
    public void testToString() {
        // Arrange: create a tuple with known values
        String parentTag = "parentTagValue";
        String tag = "tagValue";
        Class<?> clazz = String.class;
        // The constructor expects the class name as a String, not a Class object
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(parentTag, tag, clazz.getName());

        // Act: obtain the string representation
        String result = tuple.toString();

        // Assert: the result should contain the supplied values and not be null
        assertNotNull("toString() should not return null", result);
        assertThat("toString() should contain the parent tag",
                result, Matchers.containsString(parentTag));
        assertThat("toString() should contain the tag",
                result, Matchers.containsString(tag));
        assertThat("toString() should contain the class name",
                result, Matchers.containsString(clazz.getName()));
    }
}
