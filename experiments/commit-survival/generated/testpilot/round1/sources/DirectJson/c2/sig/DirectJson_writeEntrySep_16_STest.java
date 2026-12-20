package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;
import java.io.IOException;

/**
 * Tests for {@link DirectJson#writeEntrySep()}.
 *
 * The contract of {@code writeEntrySep()} in Logback's {@code DirectJson}
 * is to emit a comma separator only after the first call. Subsequent calls
 * should continue to emit a comma, allowing callers to separate JSON entries.
 */
public class DirectJson_writeEntrySep_16_STest {

    @Test
    public void testWriteEntrySep() throws IOException {
        // Arrange: a StringWriter to capture the JSON output
        StringWriter sw = new StringWriter();
        DirectJson directJson = new DirectJson(sw);

        // Act & Assert: first call – no separator should be written
        directJson.writeEntrySep();
        assertEquals("No separator should be written on the first call", "", sw.toString());

        // Act & Assert: second call – a single comma should be written
        directJson.writeEntrySep();
        assertEquals("A single comma should be written on the second call", ",", sw.toString());

        // Act & Assert: third call – another comma should be appended
        directJson.writeEntrySep();
        assertEquals("Two commas should be present after three calls", ",,", sw.toString());

        // Additional sanity check: a fourth call adds yet another comma
        directJson.writeEntrySep();
        assertEquals("Three commas should be present after four calls", ",,,", sw.toString());
    }
}
