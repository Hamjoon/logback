package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;

/**
 * Tests for {@link DirectJson#writeNull()}.
 */
public class DirectJson_writeNull_21_STest {

    @Test
    public void testWriteNull() {
        // Arrange: a StringWriter to capture the JSON output
        StringWriter writer = new StringWriter();
        DirectJson directJson = new DirectJson();   // use the no‑arg constructor
        directJson.setWriter(writer);               // configure the writer

        // Act: write a JSON null value
        directJson.writeNull();

        // Assert: the writer should contain exactly the string "null"
        assertEquals("null", writer.toString());
    }
}
