package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link DirectJson#writeEntrySep()}.
 *
 * The contract of {@code writeEntrySep()} in Logback's {@code DirectJson}
 * is to emit a comma separator only after the first call. Subsequent calls
 * should continue to emit a comma, allowing callers to separate JSON entries.
 */
public class DirectJson_writeEntrySep_16_STest {

    @Test
    public void testWriteEntrySep() {
        // Arrange: a DirectJson instance that writes to an internal buffer
        DirectJson directJson = new DirectJson();

        // Act & Assert: first call – no separator should be written
        directJson.writeEntrySep();
        assertEquals("No separator should be written on the first call", "", directJson.toString());

        // Act & Assert: second call – a single comma should be written
        directJson.writeEntrySep();
        assertEquals("A single comma should be written on the second call", ",", directJson.toString());

        // Act & Assert: third call – another comma should be appended
        directJson.writeEntrySep();
        assertEquals("Two commas should be present after three calls", ",,", directJson.toString());

        // Additional sanity check: a fourth call adds yet another comma
        directJson.writeEntrySep();
        assertEquals("Three commas should be present after four calls", ",,,", directJson.toString());
    }
}
