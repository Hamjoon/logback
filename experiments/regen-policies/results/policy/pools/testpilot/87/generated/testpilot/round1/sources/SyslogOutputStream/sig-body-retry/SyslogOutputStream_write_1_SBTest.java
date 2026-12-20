package ch.qos.logback.core.net;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class SyslogOutputStream_write_1_SBTest {

    @Test
    public void testWrite() throws IOException, NoSuchFieldException, IllegalAccessException {
        // Arrange: create a backing ByteArrayOutputStream that the SyslogOutputStream will write into
        ByteArrayOutputStream backingStream = new ByteArrayOutputStream();

        // SyslogOutputStream does not have a constructor that accepts an OutputStream.
        // We create it with dummy host/port and then replace its internal OutputStream via reflection.
        SyslogOutputStream syslogOut = new SyslogOutputStream("localhost", 0);

        // Replace the private 'out' field with our ByteArrayOutputStream
        Field outField = SyslogOutputStream.class.getDeclaredField("out");
        outField.setAccessible(true);
        outField.set(syslogOut, backingStream);

        // Prepare a source byte array
        byte[] source = "HelloWorld".getBytes(StandardCharsets.UTF_8);
        // We will write from offset 2, length 5 -> expected "lloWo"
        int offset = 2;
        int length = 5;
        byte[] expected = new byte[length];
        System.arraycopy(source, offset, expected, 0, length);

        // Act: invoke the method under test
        syslogOut.write(source, offset, length);
        syslogOut.flush(); // ensure any buffered data is pushed to the backing stream

        // Assert: the backing stream contains exactly the expected bytes
        byte[] actual = backingStream.toByteArray();
        assertArrayEquals("The bytes written to the underlying stream are not as expected", expected, actual);
    }
}
