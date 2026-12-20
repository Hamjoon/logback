package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link DirectJson#closeObject()}.
 */
public class DirectJson_closeObject_5_STest {

    @Test
    public void testCloseObject() throws Exception {
        // Arrange: create a DirectJson that writes to an in‑memory stream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DirectJson directJson = new DirectJson(baos);

        // Act: start an object and then close it
        directJson.startObject();   // writes '{'
        directJson.closeObject();   // should write '}'

        // Assert: the resulting JSON must be exactly "{}"
        String result = baos.toString(StandardCharsets.UTF_8.name());
        assertEquals("{}", result);
    }
}
