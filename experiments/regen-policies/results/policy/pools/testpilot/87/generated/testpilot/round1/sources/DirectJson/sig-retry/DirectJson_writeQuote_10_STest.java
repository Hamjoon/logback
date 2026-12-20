package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringWriter;
import java.io.IOException;
import java.lang.reflect.Field;

/**
 * Tests for {@link DirectJson#writeQuote()}.
 */
public class DirectJson_writeQuote_10_STest {

    @Test
    public void testWriteQuote() throws IOException, ReflectiveOperationException {
        // Arrange: a StringWriter to capture the output of DirectJson
        StringWriter sw = new StringWriter();

        // DirectJson only provides a no‑arg constructor in this version.
        // Use reflection to inject the StringWriter into the private 'writer' field.
        DirectJson dj = new DirectJson();
        Field writerField = DirectJson.class.getDeclaredField("writer");
        writerField.setAccessible(true);
        writerField.set(dj, sw);

        // Act: write a quote twice
        dj.writeQuote();
        dj.writeQuote();

        // Assert: the underlying writer should contain exactly two double‑quote characters
        String expected = "\"\"";
        assertEquals("DirectJson.writeQuote() should write a double quote character",
                     expected, sw.toString());
    }
}
