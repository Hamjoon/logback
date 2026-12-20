package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TeeOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link TeeOutputStream#toByteArray()}.
 */
public class TeeOutputStream_toByteArray_3_STest {

    @Test
    public void testToByteArray() throws IOException {
        // Arrange: a real ByteArrayOutputStream to capture the data,
        // and a mock OutputStream to verify that the tee forwards the bytes.
        ByteArrayOutputStream capture = new ByteArrayOutputStream();
        OutputStream mock = Mockito.mock(OutputStream.class);

        // TeeOutputStream expects PrintStream instances.
        PrintStream psCapture = new PrintStream(capture, true, StandardCharsets.UTF_8.name());
        PrintStream psMock = new PrintStream(mock, true, StandardCharsets.UTF_8.name());

        // TeeOutputStream is expected to accept var‑args PrintStreams.
        TeeOutputStream tee = new TeeOutputStream(psCapture, psMock);

        // Act: write a known byte sequence.
        byte[] data = "logback-test".getBytes(StandardCharsets.UTF_8);
        tee.write(data);
        tee.flush(); // ensure data is propagated

        // Assert: the internal capture contains exactly the written bytes.
        assertArrayEquals("Captured bytes differ from written bytes", data, capture.toByteArray());

        // The toByteArray() method should return the same content.
        assertArrayEquals("toByteArray() did not return the expected data", data, tee.toByteArray());

        // Verify that the mock received the same write calls.
        // PrintStream forwards the whole byte array via write(byte[], int, int).
        Mockito.verify(mock, Mockito.times(1)).write(Mockito.eq(data), Mockito.eq(0), Mockito.eq(data.length));
        Mockito.verify(mock, Mockito.times(1)).flush();

        // No more interactions should have occurred.
        Mockito.verifyNoMoreInteractions(mock);
    }
}
