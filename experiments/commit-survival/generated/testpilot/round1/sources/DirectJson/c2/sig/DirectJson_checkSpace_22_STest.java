package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;
import java.lang.reflect.Array;

public class DirectJson_checkSpace_22_STest {

    @Test
    public void testCheckSpace() throws Exception {
        // Create a DirectJson instance using the default constructor
        DirectJson directJson = new DirectJson();

        // Access the private buffer field (named "buf") via reflection
        Field bufField = DirectJson.class.getDeclaredField("buf");
        bufField.setAccessible(true);
        Object initialBuf = bufField.get(directJson);
        int initialCapacity = Array.getLength(initialBuf);

        // Request more space than currently available to force an expansion
        int requestSize = initialCapacity + 5;
        directJson.checkSpace(requestSize);

        // Verify that the internal buffer has grown
        Object expandedBuf = bufField.get(directJson);
        int expandedCapacity = Array.getLength(expandedBuf);
        assertThat(expandedCapacity, Matchers.greaterThan(initialCapacity));

        // Now request a small amount of space that should already be available
        int beforeNoChange = expandedCapacity;
        directJson.checkSpace(1);

        // Verify that the buffer size remains unchanged
        int afterNoChange = Array.getLength(bufField.get(directJson));
        assertThat(afterNoChange, Matchers.equalTo(beforeNoChange));
    }
}
