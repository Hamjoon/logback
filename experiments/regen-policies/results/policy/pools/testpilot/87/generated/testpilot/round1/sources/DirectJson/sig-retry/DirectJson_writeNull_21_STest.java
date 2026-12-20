package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;

/**
 * Test for {@link DirectJson#writeNull()}.
 */
public class DirectJson_writeNull_21_STest {

    @Test
    public void testWriteNull() throws Exception {
        // Arrange: a writer to capture the JSON output
        StringWriter stringWriter = new StringWriter();
        DirectJson directJson = new DirectJson();   // use the no‑arg constructor
        directJson.setWriter(stringWriter);        // attach the writer

        // Act: write a JSON null value
        directJson.writeNull();

        // Assert: the writer should contain exactly the literal "null"
        assertEquals("null", stringWriter.toString());
    }
}
