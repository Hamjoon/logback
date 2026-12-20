package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TeeOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link TeeOutputStream#toByteArray()}.
 */
public class TeeOutputStream_toByteArray_3_SBTest {

    @Test
    public void testToByteArray() throws IOException {
        // Arrange: a mock output stream to verify that TeeOutputStream forwards data,
        // and a TeeOutputStream that captures everything internally.
        OutputStream mock = Mockito.mock(OutputStream.class);
        TeeOutputStream tee = new TeeOutputStream(mock);

        byte[] expected = "Hello, Logback TeeOutputStream!".getBytes(StandardCharsets.UTF_8);

        // Act: write the data to the tee stream.
        tee.write(expected);
        tee.flush();

        // Assert: the internal byte array matches what was written.
        byte[] actual = tee.toByteArray();
        assertArrayEquals("The byte array returned by toByteArray() should match the data written",
                expected, actual);

        // Additionally verify that the mock received the same data.
        Mockito.verify(mock, Mockito.times(expected.length)).write(Mockito.anyInt());
        // Verify that the bulk write method was also invoked (optional, depends on implementation).
        Mockito.verify(mock).write(expected);
    }
}
