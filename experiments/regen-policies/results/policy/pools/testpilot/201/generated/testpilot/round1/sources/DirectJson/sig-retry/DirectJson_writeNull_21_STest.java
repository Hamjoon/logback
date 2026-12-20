package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test for {@link DirectJson#writeNull()}.
 */
public class DirectJson_writeNull_21_STest {

    @Test
    public void testWriteNull() throws Exception {
        // Arrange: create a DirectJson instance using the no‑arg constructor
        DirectJson directJson = new DirectJson();

        // Act: invoke the method under test
        directJson.writeNull();

        // Assert: the internal buffer should contain the literal "null"
        assertEquals("null", directJson.toString());
    }
}
