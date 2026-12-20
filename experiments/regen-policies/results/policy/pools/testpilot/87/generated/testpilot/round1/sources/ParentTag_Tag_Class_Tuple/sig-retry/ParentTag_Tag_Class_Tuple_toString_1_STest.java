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
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(
                "parentTagValue",
                "tagValue",
                java.lang.String.class.getName()   // pass the class name as a String
        );

        // Act: obtain the string representation
        String result = tuple.toString();

        // Assert: the result should contain the three components in a readable form
        assertThat("toString() should contain the parent tag",
                result, Matchers.containsString("parentTagValue"));
        assertThat("toString() should contain the tag",
                result, Matchers.containsString("tagValue"));
        assertThat("toString() should contain the class name",
                result, Matchers.containsString(java.lang.String.class.getName()));

        // Additionally, verify that the representation starts with the class name of the tuple
        assertThat("toString() should start with the tuple class name",
                result, Matchers.startsWith(ParentTag_Tag_Class_Tuple.class.getSimpleName()));
    }
}
