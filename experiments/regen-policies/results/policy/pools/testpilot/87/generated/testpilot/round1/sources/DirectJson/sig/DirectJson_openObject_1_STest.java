package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link DirectJson#openObject()}.
 */
public class DirectJson_openObject_1_STest {

    @Test
    public void testOpenObject() throws Exception {
        // Arrange: a stream to capture the JSON output
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DirectJson directJson = new DirectJson(baos);

        // Act: open a JSON object
        directJson.openObject();

        // Assert: the underlying output contains exactly the opening brace
        String json = baos.toString(StandardCharsets.UTF_8.name());
        assertEquals("{", json);
    }
}
