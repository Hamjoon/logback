package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringWriter;

/**
 * Tests for {@link DirectJson#writeEntrySep()}.
 */
public class DirectJson_writeEntrySep_16_STest {

    @Test
    public void testWriteEntrySep() throws Exception {
        // Arrange: a DirectJson that writes into a StringWriter
        StringWriter writer = new StringWriter();
        DirectJson directJson = new DirectJson();   // use the no‑arg constructor
        directJson.setWriter(writer);               // configure the writer

        // Act & Assert: first call should not emit a separator
        directJson.writeEntrySep();
        assertEquals("First call should produce no output", "", writer.toString());

        // Act & Assert: second call should emit a single comma
        directJson.writeEntrySep();
        assertEquals("Second call should produce a single comma", ",", writer.toString());

        // Act & Assert: third call should add another comma
        directJson.writeEntrySep();
        assertEquals("Third call should produce two commas", ",,", writer.toString());
    }
}
