package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;

/**
 * Tests for {@link DirectJson#openObject()}.
 */
public class DirectJson_openObject_1_STest {

    @Test
    public void testOpenObject() throws Exception {
        // Arrange: a StringWriter to capture the JSON output.
        StringWriter writer = new StringWriter();
        DirectJson directJson = new DirectJson(writer);

        // Act: open a JSON object.
        directJson.openObject();

        // Assert: the writer should contain exactly the opening brace.
        assertEquals("{", writer.toString());

        // Additional sanity check: calling openObject a second time should
        // prepend a comma (the DirectJson implementation inserts commas between
        // sibling elements). This verifies that the internal state is updated
        // correctly after the first call.
        directJson.openObject();
        assertEquals("{,{", writer.toString());
    }
}
