package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_closeArray_6_STest {

    @Test
    public void testCloseArray() {
        // Arrange: create a DirectJson instance (it manages its own StringBuilder)
        DirectJson directJson = new DirectJson();

        // Act: open an array and then close it
        directJson.openArray();
        directJson.closeArray();

        // Assert: the output should be an empty JSON array "[]"
        assertEquals("[]", directJson.toString());
    }
}
