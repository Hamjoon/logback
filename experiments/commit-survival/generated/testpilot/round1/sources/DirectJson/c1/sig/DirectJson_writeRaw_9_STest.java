package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Test for {@link DirectJson#writeRaw(byte[])}.
 */
public class DirectJson_writeRaw_9_STest {

    @Test
    public void testWriteRaw() {
        // Arrange: create a DirectJson instance and a raw byte array.
        DirectJson directJson = new DirectJson();
        byte[] rawBytes = " \"key\": \"value\" ".getBytes(StandardCharsets.UTF_8);

        // Act: write the raw bytes to the DirectJson instance.
        directJson.writeRaw(rawBytes);

        // Assert: the internal representation (toString) must contain exactly the raw data.
        String actual = directJson.toString();
        assertEquals(" \"key\": \"value\" ", actual);
    }
}
