package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class DirectJson_writeEntrySep_16_STest {

    @Test
    public void testWriteEntrySep() throws IOException {
        // Arrange: a DirectJson that writes to an in‑memory stream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DirectJson directJson = new DirectJson(baos);

        // Act & Assert: first call must not emit a separator
        directJson.writeEntrySep();
        assertEquals("No separator should be written on the first call", 0, baos.size());

        // Second call must emit a single comma
        directJson.writeEntrySep();
        assertEquals("A separator should be written on the second call", 1, baos.size());
        assertEquals(",", baos.toString(StandardCharsets.UTF_8.name()));

        // Third call must emit another comma, resulting in two commas total
        directJson.writeEntrySep();
        assertEquals("Two separators should be present after three calls", 2, baos.size());
        assertEquals(",,", baos.toString(StandardCharsets.UTF_8.name()));
    }
}
