package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.recovery.ResilientOutputStreamBase;
import ch.qos.logback.core.recovery.RecoveryListener;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.Context;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import java.io.*;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.util.Arrays;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ResilientFileOutputStreamTest {

    private File tempFile;
    private static final long BUFFER_SIZE = 1024L;

    @Before
    public void setUp() throws IOException {
        // create a temporary file that will be deleted after the test run
        tempFile = File.createTempFile("resilient", ".log");
        // ensure the file is empty before each test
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

    /*** Constructor tests ***/
    @Test
    public void constructorCreatesValidStream() throws Exception {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, BUFFER_SIZE);
        assertNotNull("Underlying OutputStream should be created", rfos);
        assertEquals("getFile() must return the file supplied to the ctor", tempFile, rfos.getFile());
        assertNotNull("Channel should be non‑null while stream is open", rfos.getChannel());

        // write a byte and verify it is persisted
        rfos.write('A');
        rfos.flush(); // force buffer to write
        rfos.close();

        byte[] content = Files.readAllBytes(tempFile.toPath());
        assertArrayEquals("File should contain the written byte", new byte[]{'A'}, content);
    }

    @Test(expected = FileNotFoundException.class)
    public void constructorThrowsWhenFileCannotBeCreated() throws Exception {
        // try to create a stream on a directory (cannot open as FileOutputStream)
        File dir = new File(tempFile.getParentFile(), "nonexistentDir");
        dir.mkdir();
        File illegal = new File(dir, "subdir");
        // illegal is a directory, not a regular file
        new ResilientFileOutputStream(illegal, false, BUFFER_SIZE);
    }

    /*** getFile() ***/
    @Test
    public void getFileReturnsExactReference() throws Exception {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, true, BUFFER_SIZE);
        assertSame("Returned File object must be the same instance passed to ctor", tempFile, rfos.getFile());
    }

    /*** getChannel() ***/
    @Test
    public void getChannelReturnsNonNullWhenOpen() throws Exception {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, true, BUFFER_SIZE);
        FileChannel channel = rfos.getChannel();
        assertNotNull("Channel must be non‑null while stream is open", channel);
        // verify that the channel is writable
        channel.write(java.nio.ByteBuffer.wrap(new byte[]{'X'}));
        rfos.close();

        // after close the channel should be null (implementation sets os to null)
        assertNull("Channel should be null after stream is closed", rfos.getChannel());
    }

    /*** getDescription() ***/
    @Test
    public void descriptionReflectsFile() throws Exception {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, BUFFER_SIZE);
        String desc = rfos.getDescription();
        assertThat(desc, startsWith("file ["));
        assertThat(desc, containsString(tempFile.toString()));
        assertThat(desc, endsWith("]"));
    }

    /*** openNewOutputStream() ***/
    @Test
    public void openNewOutputStreamCreatesAppendableBufferedStream() throws Exception {
        // write initial content
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write("first".getBytes());
        }

        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, true, BUFFER_SIZE);
        OutputStream newOs = rfos.openNewOutputStream();
        assertTrue("Returned stream should be a BufferedOutputStream", newOs instanceof BufferedOutputStream);
        // write additional content
        newOs.write("second".getBytes());
        newOs.flush();
        newOs.close();

        String fileContent = new String(Files.readAllBytes(tempFile.toPath()), "UTF-8");
        assertEquals("Content must be appended, preserving original data", "firstsecond", fileContent);
    }

    /*** toString() format ***/
    @Test
    public void toStringContainsClassNameAndIdentityHashCode() throws Exception {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, BUFFER_SIZE);
        String s = rfos.toString();
        assertThat(s, startsWith("c.q.l.c.recovery.ResilientFileOutputStream@"));
        // extract the hash part and verify it matches System.identityHashCode
        String hashPart = s.substring(s.indexOf('@') + 1);
        int reportedHash = Integer.parseInt(hashPart);
        assertEquals("Identity hash code must match System.identityHashCode()", System.identityHashCode(rfos), reportedHash);
    }

    /*** Write/flush/close behaviour inherited from ResilientOutputStreamBase ***/
    @Test
    public void writeByteArrayAndFlushPersistsData() throws Exception {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, BUFFER_SIZE);
        byte[] payload = "payload".getBytes("UTF-8");
        rfos.write(payload, 0, payload.length);
        // not flushing yet -> file should still be empty because of buffering
        assertEquals("File should be empty before flush", 0, Files.readAllBytes(tempFile.toPath()).length);
        rfos.flush();
        rfos.close();

        byte[] stored = Files.readAllBytes(tempFile.toPath());
        assertArrayEquals("After flush and close the file must contain the payload", payload, stored);
    }

    /*** RecoveryListener registration (no‑op verification) ***/
    @Test
    public void addAndRemoveRecoveryListenerDoesNotThrow() throws Exception {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, BUFFER_SIZE);
        RecoveryListener listener = new RecoveryListener() {
            @Override public void recoveryStarted() {}
            @Override public void recoveryFinished() {}
        };
        // the base class only stores listeners; we verify that the calls do not throw
        rfos.addRecoveryListener(listener);
        rfos.removeRecoveryListener(listener);
        // close the stream to ensure normal cleanup
        rfos.close();
    }

    /*** postIOFailure should not corrupt internal state ***/
    @Test
    public void postIOFailureDoesNotBreakSubsequentWrites() throws Exception {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, BUFFER_SIZE);
        // Simulate an I/O failure by closing the underlying FileOutputStream directly
        // (this will cause subsequent writes to throw, which postIOFailure should handle)
        rfos.close();

        // call postIOFailure with a dummy IOException
        rfos.postIOFailure(new IOException("simulated failure"));

        // after posting the failure we should be able to reopen and write again
        // openNewOutputStream is the recovery path used by the base class
        OutputStream recovered = rfos.openNewOutputStream();
        recovered.write("recovered".getBytes("UTF-8"));
        recovered.flush();
        recovered.close();

        String content = new String(Files.readAllBytes(tempFile.toPath()), "UTF-8");
        assertEquals("File should contain data written after recovery", "recovered", content);
    }
}
