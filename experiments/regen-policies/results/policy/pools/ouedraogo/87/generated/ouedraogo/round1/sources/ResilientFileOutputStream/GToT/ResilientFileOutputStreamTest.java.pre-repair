package ch.qos.logback.core.recovery;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.nio.channels.FileChannel;
import java.util.Arrays;

import static org.junit.Assert.*;

public class ResilientFileOutputStreamTest {

    private File tempFile;

    @Before
    public void setUp() throws IOException {
        // Create a fresh temporary file for each test
        tempFile = File.createTempFile("ResilientFileOutputStreamTest", ".log");
        // Ensure the file is empty before each test
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.getChannel().truncate(0);
        }
    }

    @After
    public void tearDown() {
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

    /**
     * Basic functionality: write bytes, flush and close, then verify the file content.
     */
    @Test
    public void testWriteFlushClose() throws IOException {
        byte[] data = "Hello Resilient!".getBytes("UTF-8");
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 8192);
        rfos.write(data);
        rfos.flush();
        rfos.close();

        byte[] fileContent = readAllBytes(tempFile);
        assertArrayEquals("File should contain exactly the written bytes", data, fileContent);
    }

    /**
     * Verify that the stream appends correctly when the append flag is true.
     */
    @Test
    public void testAppendMode() throws IOException {
        // Write initial content
        byte[] first = "First".getBytes("UTF-8");
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(first);
        }

        // Append new content using ResilientFileOutputStream
        byte[] second = "Second".getBytes("UTF-8");
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, true, 8192);
        rfos.write(second);
        rfos.close();

        byte[] expected = concatenate(first, second);
        byte[] actual = readAllBytes(tempFile);
        assertArrayEquals("Content should be first + second", expected, actual);
    }

    /**
     * The getChannel() method should return a non‑null channel while the stream is open.
     */
    @Test
    public void testGetChannelWhileOpen() throws IOException {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 8192);
        FileChannel channel = rfos.getChannel();
        assertNotNull("Channel should be non‑null while stream is open", channel);
        rfos.close();
    }

    /**
     * After the stream is closed, getChannel() must return null.
     */
    @Test
    public void testGetChannelAfterClose() throws IOException {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 8192);
        rfos.close();
        assertNull("Channel should be null after close", rfos.getChannel());
    }

    /**
     * Ensure that writing after the stream has been closed throws an IOException.
     */
    @Test(expected = IOException.class)
    public void testWriteAfterCloseThrows() throws IOException {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 8192);
        rfos.close();
        rfos.write('a'); // should throw
    }

    /**
     * Verify that toString() contains the class name and the identity hash code.
     */
    @Test
    public void testToStringFormat() throws IOException {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 8192);
        String s = rfos.toString();
        assertTrue("toString should contain class name", s.startsWith("c.q.l.c.recovery.ResilientFileOutputStream@"));
        // The hash part should be numeric; we just check that something follows '@'
        assertTrue("toString should contain a hash after '@'", s.length() > "c.q.l.c.recovery.ResilientFileOutputStream@".length());
        rfos.close();
    }

    /**
     * Passing a null File to the constructor should result in a NullPointerException.
     */
    @Test(expected = NullPointerException.class)
    public void testConstructorNullFile() throws FileNotFoundException {
        new ResilientFileOutputStream(null, false, 8192);
    }

    /**
     * A bufferSize of zero is illegal for BufferedOutputStream and must throw IllegalArgumentException.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testConstructorZeroBufferSize() throws FileNotFoundException {
        new ResilientFileOutputStream(tempFile, false, 0);
    }

    // -------------------------------------------------------------------------
    // Helper methods
    // -------------------------------------------------------------------------

    private static byte[] readAllBytes(File file) throws IOException {
        try (FileInputStream fis = new FileInputStream(file)) {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buf = new byte[1024];
            int n;
            while ((n = fis.read(buf)) != -1) {
                baos.write(buf, 0, n);
            }
            return baos.toByteArray();
        }
    }

    private static byte[] concatenate(byte[] a, byte[] b) {
        byte[] result = Arrays.copyOf(a, a.length + b.length);
        System.arraycopy(b, 0, result, a.length, b.length);
        return result;
    }
}
