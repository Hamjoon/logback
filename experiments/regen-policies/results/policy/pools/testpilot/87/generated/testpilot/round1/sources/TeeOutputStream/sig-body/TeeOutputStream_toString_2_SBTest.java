package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TeeOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@link TeeOutputStream#toString()} method.
 */
public class TeeOutputStream_toString_2_SBTest {

    @Test
    public void testToString() throws IOException {
        // Arrange: two underlying streams and the TeeOutputStream under test
        ByteArrayOutputStream primary = new ByteArrayOutputStream();
        ByteArrayOutputStream copy = new ByteArrayOutputStream();
        TeeOutputStream tee = new TeeOutputStream(primary, copy);

        // Act: write a known string to the tee stream
        String expected = "Hello TeeOutputStream!";
        byte[] data = expected.getBytes(StandardCharsets.UTF_8);
        tee.write(data);
        tee.flush(); // ensure all data is propagated

        // Assert: the TeeOutputStream's toString reflects the written data
        assertEquals("toString() should return the accumulated output",
                     expected, tee.toString());

        // Also verify that both underlying streams received the same bytes
        assertArrayEquals("Primary stream should contain the written bytes", data, primary.toByteArray());
        assertArrayEquals("Copy stream should contain the written bytes", data, copy.toByteArray());
    }
}
