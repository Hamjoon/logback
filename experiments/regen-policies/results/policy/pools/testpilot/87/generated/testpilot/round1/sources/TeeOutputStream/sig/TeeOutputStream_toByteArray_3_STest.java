package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TeeOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link TeeOutputStream#toByteArray()}.
 */
public class TeeOutputStream_toByteArray_3_STest {

    @Test
    public void testToByteArray() throws Exception {
        // Arrange: a mock delegate stream and the tee stream under test
        OutputStream mockDelegate = Mockito.mock(OutputStream.class);
        TeeOutputStream tee = new TeeOutputStream(mockDelegate);

        // Act: write a known byte sequence and flush
        byte[] expected = "Logback TeeOutputStream test".getBytes(StandardCharsets.UTF_8);
        tee.write(expected);
        tee.flush();

        // Assert: the internal buffer returns exactly what was written
        byte[] actual = tee.toByteArray();
        assertArrayEquals("The byte array returned by toByteArray() must match the data written",
                expected, actual);

        // Verify that the delegate received the same data and was flushed
        Mockito.verify(mockDelegate).write(expected);
        Mockito.verify(mockDelegate).flush();
    }
}
