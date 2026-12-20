package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;

/**
 * Tests for {@link DirectJson#openArray()}.
 */
public class DirectJson_openArray_2_STest {

    @Test
    public void testOpenArray() {
        // Arrange: a DirectJson that writes to an in‑memory StringWriter
        StringWriter writer = new StringWriter();
        DirectJson directJson = new DirectJson(writer);

        // Act & Assert: first call to openArray writes a single '['
        directJson.openArray();
        assertEquals("[", writer.toString());

        // Act & Assert: a second nested call writes another '[' (i.e. "[[")
        directJson.openArray();
        assertEquals("[[", writer.toString());
    }
}
