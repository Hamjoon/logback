package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;

public class TeeOutputStream_toString_2_STest {

    @Test
    public void testToString() throws IOException, UnsupportedEncodingException {
        // Arrange: two underlying streams, one will capture the data
        ByteArrayOutputStream capture = new ByteArrayOutputStream();
        ByteArrayOutputStream other = new ByteArrayOutputStream();

        // TeeOutputStream expects PrintStream arguments, so wrap the ByteArrayOutputStreams
        PrintStream psCapture = new PrintStream(capture, true, "UTF-8");
        PrintStream psOther   = new PrintStream(other,   true, "UTF-8");

        TeeOutputStream tee = new TeeOutputStream(psCapture, psOther);

        // Act: write a known string
        String expected = "Hello TeeOutputStream!";
        tee.write(expected.getBytes("UTF-8"));
        tee.flush();

        // Assert: TeeOutputStream#toString() should return the captured content
        assertEquals("toString() should return the data written to the first stream",
                expected, tee.toString());

        // Additionally verify that both underlying streams received the same data
        assertEquals("First underlying stream should contain the data",
                expected, capture.toString("UTF-8"));
        assertEquals("Second underlying stream should contain the data",
                expected, other.toString("UTF-8"));
    }
}
