package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;
import java.io.IOException;

/**
 * Tests for {@link DirectJson#writeSep()}.
 */
public class DirectJson_writeSep_12_STest {

    @Test
    public void testWriteSep() throws IOException {
        // Arrange: a StringWriter to capture the output of DirectJson
        StringWriter sw = new StringWriter();
        DirectJson directJson = new DirectJson();

        // DirectJson uses an Appendable internally; provide the StringWriter.
        // The current Logback API exposes a setter for this purpose.
        directJson.setWriter(sw);

        // Act & Assert: first call should NOT write a separator
        directJson.writeSep();
        assertEquals("First call to writeSep() should produce no output", "", sw.toString());

        // Act & Assert: second call should write a single comma separator
        directJson.writeSep();
        assertEquals("Second call to writeSep() should produce a comma", ",", sw.toString());

        // Act & Assert: third call should append another comma (separator after each element)
        directJson.writeSep();
        assertEquals("Third call to writeSep() should produce two commas", ",,", sw.toString());
    }
}
