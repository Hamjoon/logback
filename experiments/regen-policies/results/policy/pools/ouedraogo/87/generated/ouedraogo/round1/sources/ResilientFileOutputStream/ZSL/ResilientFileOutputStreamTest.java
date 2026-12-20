package ch.qos.logback.core.recovery;

import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.Context;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.regex.Pattern;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ResilientFileOutputStreamTest {

    private File tempFile;

    @Before
    public void setUp() throws IOException {
        // create a fresh temporary file for each test
        tempFile = File.createTempFile("ResilientFileOutputStreamTest", ".log");
        // ensure the file is empty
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
     * Verify constructor initialises fields correctly and that basic getters work.
     */
    @Test
    public void testConstructorAndBasicGetters() throws Exception {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 1024);

        // getFile should return the same File instance
        assertEquals(tempFile, rfos.getFile());

        // getChannel should be non‑null while the stream is open
        assertNotNull("Channel should be available after construction", rfos.getChannel());

        // description must contain the absolute path of the file
        String description = rfos.getDescription();
        assertTrue("Description should contain file path", description.contains(tempFile.getAbsolutePath()));
        assertEquals("file [" + tempFile + "]", description);
    }

    /**
     * Write some bytes, flush and close. Verify the content is persisted correctly.
     */
    @Test
    public void testWriteFlushClose() throws Exception {
        String message = "Hello ResilientFileOutputStream!";
        byte[] data = message.getBytes("UTF-8");

        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 128);
        rfos.write(data);
        rfos.flush();
        rfos.close();

        // read back the file content
        byte[] read = Files.readAllBytes(tempFile.toPath());
        assertArrayEquals("File content must match what was written", data, read);
    }

    /**
     * Verify that the append flag works – data written after construction should be appended.
     */
    @Test
    public void testAppendMode() throws Exception {
        // write initial content
        Files.write(tempFile.toPath(), "first".getBytes("UTF-8"));

        // open in append mode
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, true, 256);
        rfos.write("second".getBytes("UTF-8"));
        rfos.close();

        String result = new String(Files.readAllBytes(tempFile.toPath()), "UTF-8");
        assertEquals("firstsecond", result);
    }

    /**
     * Directly invoke {@code openNewOutputStream()} and write through the returned stream.
     * The method must open the file in append mode.
     */
    @Test
    public void testOpenNewOutputStreamAppends() throws Exception {
        // prime the file with some data
        Files.write(tempFile.toPath(), "alpha".getBytes("UTF-8"));

        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 512);
        // obtain a fresh OutputStream that should append
        OutputStream newOs = rfos.openNewOutputStream();

        newOs.write("beta".getBytes("UTF-8"));
        newOs.flush();
        newOs.close();

        // the original ResilientFileOutputStream should still be usable
        rfos.write("gamma".getBytes("UTF-8"));
        rfos.close();

        String finalContent = new String(Files.readAllBytes(tempFile.toPath()), "UTF-8");
        assertEquals("alpha" + "beta" + "gamma", finalContent);
    }

    /**
     * After closing the ResilientFileOutputStream the underlying channel should become null.
     */
    @Test
    public void testGetChannelAfterClose() throws Exception {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 64);
        assertNotNull("Channel must be non‑null before close", rfos.getChannel());
        rfos.close();
        assertNull("Channel must be null after close", rfos.getChannel());
    }

    /**
     * Verify the {@code toString()} format contains the fully‑qualified class name
     * and the identity hash code of the instance.
     */
    @Test
    public void testToStringFormat() throws Exception {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 128);
        String s = rfos.toString();

        // Expected pattern: c.q.l.c.recovery.ResilientFileOutputStream@<hexHash>
        Pattern pattern = Pattern.compile("^c\\.q\\.l\\.c\\.recovery\\.ResilientFileOutputStream@([0-9a-fA-F]+)$");
        assertTrue("toString() must match expected pattern", pattern.matcher(s).matches());

        // Extract the hash part and compare with System.identityHashCode
        String hashHex = s.substring(s.lastIndexOf('@') + 1);
        int hashFromString = Integer.parseInt(hashHex, 16);
        assertEquals("Identity hash code part must equal System.identityHashCode()", System.identityHashCode(rfos), hashFromString);
    }

    /**
     * Adding and removing a RecoveryListener should not throw.
     * We use a Mockito mock to verify that the listener can be added and removed without side effects.
     */
    @Test
    public void testRecoveryListenerAddRemove() throws Exception {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 256);
        RecoveryListener listener = Mockito.mock(RecoveryListener.class);

        // add listener – no exception expected
        rfos.addRecoveryListener(listener);
        // remove listener – no exception expected
        rfos.removeRecoveryListener(listener);
    }

    /**
     * Adding a Status object via {@code addStatus} must accept the argument without error.
     */
    @Test
    public void testAddStatus() throws Exception {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 256);
        Status status = Mockito.mock(Status.class);
        rfos.addStatus(status);
        // No observable behaviour; test passes if no exception is thrown.
    }

    /**
     * Setting and getting a Context should work without throwing.
     */
    @Test
    public void testContextSetGet() throws Exception {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 256);
        Context ctx = Mockito.mock(Context.class);
        rfos.setContext(ctx);
        assertEquals("Context retrieved must be the one that was set", ctx, rfos.getContext());
    }

    /**
     * Verify that {@code postIOFailure} does not interfere with normal operation.
     * We deliberately invoke it with a dummy IOException.
     */
    @Test
    public void testPostIOFailureDoesNotBreakStream() throws Exception {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 128);
        IOException dummy = new IOException("simulated failure");
        rfos.postIOFailure(dummy); // should be a no‑op for this concrete class

        // After posting failure we should still be able to write data.
        String payload = "still works";
        rfos.write(payload.getBytes("UTF-8"));
        rfos.close();

        String content = new String(Files.readAllBytes(tempFile.toPath()), "UTF-8");
        assertEquals(payload, content);
    }
}
