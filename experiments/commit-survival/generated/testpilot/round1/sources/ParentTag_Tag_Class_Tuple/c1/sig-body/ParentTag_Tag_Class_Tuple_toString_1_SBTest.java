package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.ParentTag_Tag_Class_Tuple;
import org.junit.Test;
import static org.junit.Assert.*;

public class ParentTag_Tag_Class_Tuple_toString_1_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a tuple with known values
        String parentTag = "parentTagValue";
        String tag = "tagValue";
        String className = "com.example.MyClass";

        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(parentTag, tag, className);

        // Act: invoke toString()
        String result = tuple.toString();

        // Assert: verify the format matches the implementation contract
        String expected = "ParentTag_Tag_Class_Tuple [parentTag=" + parentTag
                        + ", tag=" + tag
                        + ", className=" + className + "]";
        assertEquals("toString() should return the expected formatted string", expected, result);
    }
}
