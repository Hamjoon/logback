package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TeeOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.io.PrintStream;
import java.io.IOException;

/**
 * Tests for {@link TeeOutputStream#toByteArray()}.
 */
public class TeeOutputStream_toByteArray_3_SBTest {

    @Test
    public void testToByteArray() throws IOException {
        // Arrange: a mock OutputStream to verify that TeeOutputStream forwards writes,
        // and a TeeOutputStream that records everything internally.
        OutputStream mockOut = Mockito.mock(OutputStream.class);
        TeeOutputStream tee = new TeeOutputStream(new PrintStream(mockOut));

        // Act: write a byte array and a single byte, then flush.
        byte[] payload = "Hello Tee".getBytes("UTF-8");
        tee.write(payload);
        tee.write('!');
        tee.flush();

        // Assert: the mock OutputStream received the same data.
        Mockito.verify(mockOut).write(payload);
        Mockito.verify(mockOut).write('!');
        Mockito.verify(mockOut).flush();

        // Assert: the internal ByteArrayOutputStream contains exactly the bytes written.
        byte[] expected = new byte[payload.length + 1];
        System.arraycopy(payload, 0, expected, 0, payload.length);
        expected[expected.length - 1] = (byte) '!';

        assertArrayEquals(
                "The byte array returned by toByteArray() should match the data written",
                expected,
                tee.toByteArray()
        );
    }
}
