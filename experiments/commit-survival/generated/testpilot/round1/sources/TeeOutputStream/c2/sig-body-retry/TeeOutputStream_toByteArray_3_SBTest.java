package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TeeOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link TeeOutputStream#toByteArray()}.
 */
public class TeeOutputStream_toByteArray_3_SBTest {

    @Test
    public void testToByteArray() throws IOException {
        // Arrange: a mock OutputStream wrapped in a PrintStream so that TeeOutputStream can accept it.
        OutputStream mock = Mockito.mock(OutputStream.class);
        PrintStream printStream = new PrintStream(mock, true, StandardCharsets.UTF_8.name());

        TeeOutputStream tee = new TeeOutputStream(printStream);

        byte[] expected = "Hello, Logback TeeOutputStream!".getBytes(StandardCharsets.UTF_8);

        // Act: write the data to the tee stream.
        tee.write(expected);
        tee.flush();

        // Assert: the internal byte array matches what was written.
        byte[] actual = tee.toByteArray();
        assertArrayEquals(
                "The byte array returned by toByteArray() should match the data written",
                expected,
                actual);

        // Verify that the mock received the same data via the bulk write method.
        Mockito.verify(mock).write(Mockito.eq(expected));
        // Optionally verify that the single‑byte write overload was not used.
        Mockito.verify(mock, Mockito.never()).write(Mockito.anyInt());
    }
}
