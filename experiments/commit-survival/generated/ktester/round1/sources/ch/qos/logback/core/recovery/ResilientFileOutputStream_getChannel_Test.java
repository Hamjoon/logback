import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.nio.channels.FileChannel;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ResilientFileOutputStream_getChannel_Test {

    private static final long BUFFER_SIZE = 1024L;

    private File tempFile;

//     private ResilientFileOutputStream resilientFOS;

    class FaultyFosFileOutputStream extends FileOutputStream {

        FaultyFosFileOutputStream(File file) throws FileNotFoundException {
            super(file);
        }

        @Override
        public FileChannel getChannel() {
            throw new IllegalStateException("Injected failure");
        }
    }

//     class FaultyResilientFileOutputStream extends ResilientFileOutputStream {

        private final File file;

        FaultyResilientFileOutputStream(File file, boolean append, long bufferSize) {
            super(file, append, bufferSize);
            this.file = file;
        }

//         @Override
//         OutputStream openNewOutputStream() throws IOException {
//             return new FaultyFosFileOutputStream(this.file);
//         }
    }

//     class FaultyFosFileOutputStream extends FileOutputStream {

        FaultyFosFileOutputStream(File file) throws FileNotFoundException {
            super(file);
        }

        @Override
        public FileChannel getChannel() {
            throw new IllegalStateException("Injected failure");
        }
    }

//     class FaultyResilientFileOutputStream extends ResilientFileOutputStream {

        private final File file;

        FaultyResilientFileOutputStream(File file, boolean append, long bufferSize) {
            super(file, append, bufferSize);
            this.file = file;
        }

        @Override
        OutputStream openNewOutputStream() throws IOException {
            return new FaultyFosFileOutputStream(this.file);
        }
    }

//     class FaultyFosFileOutputStream extends FileOutputStream {

        FaultyFosFileOutputStream(File file) throws FileNotFoundException {
            super(file);
        }

        @Override
        public FileChannel getChannel() {
            throw new IllegalStateException("Injected failure");
        }
    }

//     class FaultyResilientFileOutputStream extends ResilientFileOutputStream {

        private final File file;

        FaultyResilientFileOutputStream(File file, boolean append, long bufferSize) {
            super(file, append, bufferSize);
            this.file = file;
        }

        @Override
        OutputStream openNewOutputStream() throws IOException {
            return new FaultyFosFileOutputStream(this.file);
        }
    }

    // in the private 'fos' field and also assign it to the protected 'os' field.
    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a temporary file that will be used by each test
        tempFile = File.createTempFile("resilient-fos-test", ".log");
        // Ensure the file is removed when the JVM exits (as a safety net)
        tempFile.deleteOnExit();
        // Initialise the class under test
//         resilientFOS = new ResilientFileOutputStream(tempFile, false, BUFFER_SIZE);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Close the stream if it is still open; close() is expected to set the internal
        // OutputStream (os) to null, which influences the behaviour of getChannel().
        if (resilientFOS != null) {
            resilientFOS.close();
        }
        // Delete the temporary file created for the test
        if ((tempFile != null) && tempFile.exists()) {
            assertTrue(tempFile.delete(), "Failed to delete temporary test file");
        }
    }

    @Test
    @DisplayName("getChannel() returns a non‑null FileChannel when the stream is open")
    void testGetChannelReturnsNonNullWhenOpen() {
        // WHEN
        FileChannel channel = resilientFOS.getChannel();
        // THEN
        assertNotNull(channel, "Expected a non‑null FileChannel while the stream is open");
    }

    @Test
    @DisplayName("getChannel() returns null after the stream has been closed")
    void testGetChannelReturnsNullAfterClose() throws IOException {
        // GIVEN
        // This should set the internal 'os' to null
        resilientFOS.close();
        // WHEN
        FileChannel channel = resilientFOS.getChannel();
        // THEN
        assertNull(channel, "Expected null FileChannel after the stream has been closed");
    }

//     @Test
//     @DisplayName("os is null → getChannel() returns null")
//     void testGetChannelReturnsNullWhenOsIsNull() throws Exception {
//         // Force the protected 'os' field (declared in ResilientOutputStreamBase) to null.
//         Field osField = ResilientOutputStreamBase.class.getDeclaredField("os");
//         osField.setAccessible(true);
//         osField.set(resilientFOS, null);
//         // WHEN
//         FileChannel channel = resilientFOS.getChannel();
//         // THEN
//         assertNull(channel, "Expected null FileChannel when internal os is null");
//     }

//     @Test
//     @DisplayName("os non‑null → getChannel() returns the underlying FileChannel")
//     void testGetChannelReturnsUnderlyingChannel() throws Exception {
//         // WHEN
//         FileChannel channel = resilientFOS.getChannel();
//         // THEN – channel must be non‑null.
//         assertNotNull(channel, "Expected a non‑null FileChannel while the stream is open");
//         // Verify that the returned channel is the same instance as fos.getChannel().
//         Field fosField = ResilientFileOutputStream.class.getDeclaredField("fos");
//         fosField.setAccessible(true);
//         FileOutputStream fos = (FileOutputStream) fosField.get(resilientFOS);
//         assertSame(fos.getChannel(), channel, "Returned channel should be the same as fos.getChannel()");
//     }

    @Test
    @DisplayName("channel reflects underlying file descriptor (position 0, open)")
    void testChannelInitialState() {
        // WHEN
        FileChannel channel = resilientFOS.getChannel();
        // THEN
        assertNotNull(channel, "Channel should be non‑null");
        assertTrue(channel.isOpen(), "Channel must be open");
        assertEquals(0L, channel.position(), "Channel position should be 0 before any write operation");
    }

    @Test
    @DisplayName("after writing bytes → channel position equals number of bytes written")
    void testChannelPositionAfterWrite() throws IOException {
        // GIVEN
        byte[] data = "HelloWorld".getBytes();
        resilientFOS.write(data);
        // ensure data is pushed to the OS
        resilientFOS.flush();
        // WHEN
        FileChannel channel = resilientFOS.getChannel();
        // THEN
        assertNotNull(channel, "Channel should still be non‑null after write");
        assertEquals(data.length, channel.position(), "Channel position must reflect the number of bytes written");
    }

    @Test
    @DisplayName("file deleted after opening → channel remains valid")
    void testChannelRemainsValidAfterFileDeletion() throws IOException {
        // GIVEN: ensure the stream is open, then delete the file from the filesystem.
        assertTrue(tempFile.delete(), "Failed to delete the temporary file while stream is open");
        // WHEN
        FileChannel channel = resilientFOS.getChannel();
        // THEN
        assertNotNull(channel, "Channel must remain non‑null even after underlying file deletion");
        assertTrue(channel.isOpen(), "Channel should stay open after file deletion");
    }

//     @Test
//     @DisplayName("fos forced to null → getChannel() throws NullPointerException")
//     void testGetChannelThrowsNPEWhenFosIsNull() throws Exception {
//         // Ensure the stream is open (os != null) – this is true after construction.
//         // Now force the private 'fos' field to null via reflection.
//         Field fosField = ResilientFileOutputStream.class.getDeclaredField("fos");
//         fosField.setAccessible(true);
//         fosField.set(resilientFOS, null);
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> resilientFOS.getChannel(), "Calling getChannel() with fos == null should throw NullPointerException");
//     }

//     @Test
//     @DisplayName("faulty fos.getChannel() throws IllegalStateException → propagated")
//     void testGetChannelPropagatesExceptionFromFaultyFos() throws IOException {
//         // Local helper classes that inject a faulty FileOutputStream
//         class FaultyFosFileOutputStream extends FileOutputStream {
// 
//             FaultyFosFileOutputStream(File file) throws FileNotFoundException {
//                 super(file);
//             }
// 
//             @Override
//             public FileChannel getChannel() {
//                 throw new IllegalStateException("Injected failure");
//             }
//         }
//         class FaultyResilientFileOutputStream extends ResilientFileOutputStream {
// 
//             private final File file;
// 
//             FaultyResilientFileOutputStream(File file, boolean append, long bufferSize) {
//                 super(file, append, bufferSize);
//                 this.file = file;
//             }
// 
//             @Override
//             OutputStream openNewOutputStream() throws IOException {
//                 return new FaultyFosFileOutputStream(this.file);
//             }
//         }
//         File faultyFile = File.createTempFile("faulty", ".log");
//         faultyFile.deleteOnExit();
//         ResilientFileOutputStream faultyStream = new FaultyResilientFileOutputStream(faultyFile, false, BUFFER_SIZE);
//         // WHEN / THEN – the IllegalStateException should bubble up from getChannel()
//         IllegalStateException ex = assertThrows(IllegalStateException.class, faultyStream::getChannel, "Expected IllegalStateException from faulty fos.getChannel()");
//         assertEquals("Injected failure", ex.getMessage());
//         // Cleanup
//         faultyStream.close();
//         assertTrue(faultyFile.delete(), "Failed to delete faulty temporary file");
//     }
}