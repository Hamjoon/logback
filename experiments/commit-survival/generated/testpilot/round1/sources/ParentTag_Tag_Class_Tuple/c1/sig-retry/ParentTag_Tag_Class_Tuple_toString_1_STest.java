package ch.qos.logback.core.joran.util;

// ch.qos.logback.core.joran.util.ParentTag_Tag_Class_Tuple
// public String toString()
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ParentTag_Tag_Class_Tuple_toString_1_STest {

    @Test
    public void testToString() {
        // Arrange: create a tuple with known values
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(
                "parentTagValue",
                "tagValue",
                String.class.getName()   // pass the class name as a String
        );

        // Act: obtain its string representation
        String result = tuple.toString();

        // Assert: the result should contain the supplied values
        assertThat("toString() should include the parent tag",
                result, containsString("parentTagValue"));
        assertThat("toString() should include the tag",
                result, containsString("tagValue"));
        assertThat("toString() should include the class name",
                result, containsString(String.class.getName()));
    }
}
