package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_closeArray_6_STest {

    @Test
    public void testCloseArray() {
        // Arrange: a StringBuilder to capture the JSON output
        StringBuilder sb = new StringBuilder();
        DirectJson directJson = new DirectJson(sb);

        // Act: open an array and then close it
        directJson.openArray();
        directJson.closeArray();

        // Assert: the output should be an empty JSON array "[]"
        assertEquals("[]", sb.toString());
    }
}
