package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Tests the behaviour of {@link DirectJson#writeEntrySep()}.
 *
 * The method should write a comma separator only after the first invocation.
 * Subsequent invocations should continue to write commas.
 */
public class DirectJson_writeEntrySep_16_STest {

    @Test
    public void testWriteEntrySep() throws IOException {
        // Arrange: a DirectJson that writes to an in‑memory byte array
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DirectJson directJson = new DirectJson();          // use the no‑arg constructor
        directJson.setOutputStream(baos);                  // configure the output stream

        // Act & Assert: first call – no separator should be written
        directJson.writeEntrySep();
        assertEquals("First call should produce no output",
                "", baos.toString(StandardCharsets.UTF_8.name()));

        // Act & Assert: second call – a single comma should be written
        directJson.writeEntrySep();
        assertEquals("Second call should produce a single comma",
                ",", baos.toString(StandardCharsets.UTF_8.name()));

        // Act & Assert: third call – another comma should be appended
        directJson.writeEntrySep();
        assertEquals("Third call should produce two commas in total",
                ",,", baos.toString(StandardCharsets.UTF_8.name()));
    }
}
