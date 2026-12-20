package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@code write(byte[], int, int)} method of {@link SyslogOutputStream}.
 * The test verifies that the method correctly forwards the specified slice of the
 * input byte array to the underlying {@link ByteArrayOutputStream}.
 *
 * <p>
 * {@link SyslogOutputStream} does not provide a public constructor that accepts an
 * {@link java.io.OutputStream}. It only offers a {@code SyslogOutputStream(String host,
 * int port)} constructor that creates a socket internally. To avoid network activity
 * during the test we instantiate the class with dummy parameters and then replace
 * its internal {@code OutputStream} with a {@link ByteArrayOutputStream} via reflection.
 * </p>
 */
public class SyslogOutputStream_write_1_SBTest {

    @Test
    public void testWrite() throws IOException, ReflectiveOperationException {
        // Prepare source data
        byte[] source = "HelloWorld".getBytes(StandardCharsets.UTF_8);

        // Use a ByteArrayOutputStream as the underlying sink so we can inspect the result
        ByteArrayOutputStream underlying = new ByteArrayOutputStream();

        // SyslogOutputStream only has a (String host, int port) constructor.
        // We pass dummy values and then inject our ByteArrayOutputStream.
        SyslogOutputStream syslogOut = new SyslogOutputStream("localhost", 0);

        // The internal field that holds the real OutputStream is named either
        // "outputStream" (as in recent Logback versions) or "out" (older versions).
        // We try both names to stay compatible with different releases.
        Field outputField;
        try {
            outputField = SyslogOutputStream.class.getDeclaredField("outputStream");
        } catch (NoSuchFieldException e) {
            outputField = SyslogOutputStream.class.getDeclaredField("out");
        }
        outputField.setAccessible(true);
        outputField.set(syslogOut, underlying);

        // Write the first part ("Hello")
        syslogOut.write(source, 0, 5);
        // Write the second part ("World") using an offset
        syslogOut.write(source, 5, 5);

        // Verify that the underlying stream received exactly the concatenated bytes
        byte[] expected = "HelloWorld".getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(
                "The bytes written to the underlying stream should match the expected sequence",
                expected,
                underlying.toByteArray()
        );
    }
}
