package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeBoolean_20_STest {

    @Test
    public void testWriteBoolean() {
        // Arrange: a StringBuilder to capture the JSON output
        StringBuilder sb = new StringBuilder();
        DirectJson directJson = new DirectJson(sb);

        // Act & Assert: write true
        directJson.writeBoolean(true);
        assertEquals("true", sb.toString());

        // Reset the builder for the next case
        sb.setLength(0);

        // Act & Assert: write false
        directJson.writeBoolean(false);
        assertEquals("false", sb.toString());
    }
}
