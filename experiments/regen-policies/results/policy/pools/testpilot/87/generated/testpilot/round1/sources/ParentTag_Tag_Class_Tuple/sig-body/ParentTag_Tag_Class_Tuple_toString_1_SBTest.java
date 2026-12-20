package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.ParentTag_Tag_Class_Tuple;
import org.junit.Test;
import static org.junit.Assert.*;

public class ParentTag_Tag_Class_Tuple_toString_1_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a tuple with known values
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(
                "parentTagValue",
                "tagValue",
                "classNameValue"
        );

        // Act: invoke toString()
        String actual = tuple.toString();

        // Assert: verify the string matches the expected format
        String expected = "ParentTag_Tag_Class_Tuple [parentTag=parentTagValue, tag=tagValue, className=classNameValue]";
        assertEquals("toString() should return the correctly formatted representation", expected, actual);
    }
}
