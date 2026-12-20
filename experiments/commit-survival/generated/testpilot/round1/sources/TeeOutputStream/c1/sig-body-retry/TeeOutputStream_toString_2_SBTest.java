package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TeeOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.IOException;

public class TeeOutputStream_toString_2_SBTest {

    @Test
    public void testToString() throws IOException {
        // Arrange: a mock primary PrintStream and a real ByteArrayOutputStream as the copy.
        PrintStream primary = Mockito.mock(PrintStream.class);
        ByteArrayOutputStream copy = new ByteArrayOutputStream();

        TeeOutputStream tee = new TeeOutputStream(primary, copy);

        String expected = "Hello TeeOutputStream!";
        byte[] data = expected.getBytes("UTF-8");

        // Act: write data through the TeeOutputStream.
        tee.write(data);
        tee.flush();

        // Assert: toString() should return the data written to the internal ByteArrayOutputStream.
        assertEquals(expected, tee.toString());

        // Additional check: writing more data updates the string representation.
        String more = " More data.";
        tee.write(more.getBytes("UTF-8"));
        tee.flush();

        assertEquals(expected + more, tee.toString());
    }
}
