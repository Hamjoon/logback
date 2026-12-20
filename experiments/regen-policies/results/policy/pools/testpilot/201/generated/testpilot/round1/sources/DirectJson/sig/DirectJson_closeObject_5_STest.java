package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;

public class DirectJson_closeObject_5_STest {

    @Test
    public void testCloseObject() throws Exception {
        // Arrange: a writer to capture the JSON output
        StringWriter writer = new StringWriter();
        DirectJson json = new DirectJson(writer);

        // Act: open an object and then close it
        json.openObject();
        json.closeObject();

        // Assert: the output should be a minimal JSON object "{}"
        assertEquals("{}", writer.toString());
    }
}
