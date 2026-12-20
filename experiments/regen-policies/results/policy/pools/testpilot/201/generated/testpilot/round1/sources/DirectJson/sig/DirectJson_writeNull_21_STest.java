package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;

/**
 * Test for {@link DirectJson#writeNull()}.
 */
public class DirectJson_writeNull_21_STest {

    @Test
    public void testWriteNull() throws Exception {
        // Arrange: a StringWriter to capture the output
        StringWriter sw = new StringWriter();
        DirectJson directJson = new DirectJson(sw);

        // Act: invoke the method under test
        directJson.writeNull();

        // Assert: the writer should contain the literal "null"
        assertEquals("null", sw.toString());
    }
}
