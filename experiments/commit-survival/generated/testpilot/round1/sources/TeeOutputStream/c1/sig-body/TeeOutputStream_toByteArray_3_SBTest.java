package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TeeOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.IOException;

public class TeeOutputStream_toByteArray_3_SBTest {

    @Test
    public void testToByteArray() throws IOException {
        // Arrange: a real ByteArrayOutputStream to capture data and a mock OutputStream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        OutputStream mockOut = Mockito.mock(OutputStream.class);

        // TeeOutputStream writes to both streams
        TeeOutputStream tee = new TeeOutputStream(baos, mockOut);

        // Act: write a known byte sequence
        byte[] expected = "Hello TeeOutputStream".getBytes("UTF-8");
        tee.write(expected);
        tee.flush();

        // Assert: the internal byte array matches what was written
        byte[] actual = tee.toByteArray();
        assertArrayEquals("Byte array returned by toByteArray() should match written data", expected, actual);

        // Verify that the mock also received the same write call
        Mockito.verify(mockOut).write(expected);
        Mockito.verify(mockOut).flush();
    }
}
