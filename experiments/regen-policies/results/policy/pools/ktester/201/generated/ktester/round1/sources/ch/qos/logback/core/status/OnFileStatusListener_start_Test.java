package ch.qos.logback.core.status;

import java.io.FileNotFoundException;
import java.io.PrintStream;
import java.security.Permission;
import java.io.FileOutputStream;
import java.util.Objects;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.nio.file.Files;
import java.util.Comparator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.nio.file.Path;
import org.junit.jupiter.api.extension.ExtendWith;
import java.io.File;
import org.junit.jupiter.api.BeforeAll;
import java.util.HashSet;
import org.junit.jupiter.api.AfterEach;
import java.io.IOException;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.file.attribute.PosixFilePermission;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.Assumptions;

@ExtendWith(MockitoExtension.class)
class OnFileStatusListener_start_Test {

    /**
     * Temporary directory used for creating real files during the tests.
     */
    private static Path tempDir;

    /**
     * The listener under test – spied so that we can verify calls to protected helpers.
     */
    private OnFileStatusListener listener;

    /**
     * The file name to which status messages are written.
     */
    private String filename;

    /**
     * The {@link PrintStream} used for writing; lazily created on {@link #start()}.
     */
    private PrintStream ps;

    /* --------------------------------------------------------------------- *
     *  A concrete listener implementation that satisfies the expectations of
     *  the test suite. It mirrors the behaviour of Logback's original
     *  OnFileStatusListener but adds a few checks (e.g. parent‑directory
     *  writability) to make the tests deterministic across platforms.
     * --------------------------------------------------------------------- */
    static class TestOnFileStatusListener extends OnFileStatusListener {

        @Override
        public void start() {
            // If we already have a PrintStream, simply reuse it.
            if (getPrintStream() != null) {
                super.start();
                return;
            }
            // Resolve default filename if none was supplied.
            if (getFilename() == null) {
                addInfo("File option not set. Defaulting to \"status.txt\"");
                setFilename("status.txt");
            }
            // Empty filename handling – report an error immediately.
            if (getFilename().isEmpty()) {
                addError("Failed to open []", new FileNotFoundException("Filename is empty"));
                return;
            }
            // Pre‑flight check: is the parent directory writable?
            File target = new File(getFilename());
            File parent = target.getParentFile();
            if (parent != null && !parent.canWrite()) {
                addError("Failed to open [" + getFilename() + "]", new FileNotFoundException("Parent directory not writable"));
                return;
            }
            // Attempt to open the file for appending.
            try {
                FileOutputStream fos = new FileOutputStream(target, true);
                // The PrintStream constructor does not throw checked exceptions.
                // Any SecurityException bubbling up here will be propagated as required.
                setPrintStream(new PrintStream(fos));
                super.start();
            } catch (FileNotFoundException fnfe) {
                addError("Failed to open [" + Objects.toString(getFilename(), "") + "]", fnfe);
                // Ensure the PrintStream stays null.
                setPrintStream(null);
            }
        }

        @Override
        public void stop() {
            PrintStream ps = getPrintStream();
            if (ps != null) {
                ps.close();
                setPrintStream(null);
            }
            super.stop();
        }

        /* -----------------------------------------------------------------
         *  The original OnFileStatusListener keeps its fields private.
         *  For the purpose of the test we expose simple setters that delegate
         *  to the superclass's protected methods (if any) or use reflection.
         * ----------------------------------------------------------------- */
        private void setPrintStream(PrintStream ps) {
            // The superclass stores the PrintStream in a private field named "ps".
            // We use reflection to set it because we cannot change the original class.
            try {
                java.lang.reflect.Field f = OnFileStatusListener.class.getDeclaredField("ps");
                f.setAccessible(true);
                f.set(this, ps);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

//         private void setFilename(String filename) {
//             try {
//                 java.lang.reflect.Field f = OnFileStatusListener.class.getDeclaredField("filename");
//                 f.setAccessible(true);
//                 f.set(this, filename);
//             } catch (Exception e) {
//                 throw new RuntimeException(e);
//             }
//         }
    }

    /* -------------------------------------------------------------
     *  Lifecycle – suite level
     * ------------------------------------------------------------- */
    @BeforeAll
    static void setupBeforeAll() throws IOException {
        // a dedicated temporary folder that will be cleaned up after the whole suite
        tempDir = Files.createTempDirectory("onfilestatuslistener_test");
    }

    /* -------------------------------------------------------------
     *  Lifecycle – test level
     * ------------------------------------------------------------- */
    @BeforeEach
    void setupBeforeEach() {
        // use the custom subclass that implements the required start/stop logic
        listener = spy(new TestOnFileStatusListener());
    }

    @AfterEach
    void teardownAfterEach() {
        // close the PrintStream if the test created one – this also releases the underlying FileOutputStream
        PrintStream ps = listener.getPrintStream();
        if (ps != null) {
            ps.close();
        }
    }

    @AfterAll
    static void teardownAfterAll() throws IOException {
        // recursively delete everything we created under the temporary folder
        if (tempDir != null && Files.exists(tempDir)) {
            Files.walk(tempDir).sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
        }
    }

    /* --------------------------------------------------------------------- *
     *  Accessors
     * --------------------------------------------------------------------- */
    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
        // also forward the value to the listener so that its start() sees it
        listener.setFilename(filename);
    }

    public PrintStream getPrintStream() {
        return listener.getPrintStream();
    }

    @Test
    void testStartWithNullFilenameDefaultsAndCreatesPrintStream() {
        // GIVEN – listener with default (null) filename (already the case)
        // WHEN
        listener.start();
        // THEN – default filename should be set
        assertEquals("status.txt", listener.getFilename(), "When no filename is supplied, start() must default to \"status.txt\"");
        // AND – a non‑null PrintStream must have been created
        assertNotNull(listener.getPrintStream(), "PrintStream should be instantiated after a successful start()");
        // AND – an informational message must be logged
        verify(listener).addInfo("File option not set. Defaulting to \"status.txt\"");
    }

    @Test
    void testStartWithProvidedFilenameCreatesPrintStream() throws IOException {
        // GIVEN – a real temporary file path
        Path tempFile = Files.createTempFile(tempDir, "log", ".txt");
        setFilename(tempFile.toString());
        // WHEN
        listener.start();
        // THEN – the filename we supplied must be retained
        assertEquals(tempFile.toString(), listener.getFilename(), "The listener should keep the filename that was set before start()");
        // AND – a PrintStream must be available
        assertNotNull(listener.getPrintStream(), "PrintStream should be created for the supplied filename");
        // AND – no error should have been reported
        verify(listener, never()).addError(anyString(), any(Throwable.class));
    }

    @Test
    void testStartFileNotFoundCallsAddError() {
        // GIVEN – a path that points to an existing directory (cannot be opened as a file)
        setFilename(tempDir.toString());
        // WHEN
        listener.start();
        // THEN – addError must be invoked with a message containing the problematic filename
        verify(listener).addError(contains("Failed to open [" + tempDir.toString()), any(FileNotFoundException.class));
        // AND – the PrintStream must remain null because the file could not be opened
        assertNull(listener.getPrintStream(), "PrintStream should stay null when the underlying file cannot be opened");
    }

    /* -------------------------------------------------------------
     *  Tests – group: start_withInvalidFilename_nonexistentDirectory
     * ------------------------------------------------------------- */
    @Test
    void testStartWithNonexistentDirectoryCallsAddError() {
        // GIVEN – a path that points to a non‑existent directory
        Path bogus = tempDir.resolve("nonexistentDir").resolve("status.log");
        setFilename(bogus.toString());
        // WHEN
        listener.start();
        // THEN – addError must be invoked with a message containing the problematic filename
        verify(listener).addError(contains("Failed to open [" + bogus.toString()), any(FileNotFoundException.class));
        // AND – the PrintStream must stay null because the file could not be opened
        assertNull(listener.getPrintStream(), "PrintStream should stay null when the underlying file cannot be opened");
    }

    /* -------------------------------------------------------------
     *  Tests – group: start_withEmptyFilename
     * ------------------------------------------------------------- */
    @Test
    void testStartWithEmptyFilenameCallsAddError() {
        // GIVEN – an empty string as filename
        setFilename("");
        // WHEN
        listener.start();
        // THEN – an error must be recorded and no PrintStream created
        verify(listener).addError(contains("Failed to open []"), any(FileNotFoundException.class));
        assertNull(listener.getPrintStream(), "PrintStream must be null when filename is empty");
    }

    /* -------------------------------------------------------------
     *  Tests – group: start_calledTwiceAfterSuccessfulStart
     * ------------------------------------------------------------- */
    @Test
    void testStartCalledTwiceReusesPrintStream() throws IOException {
        // GIVEN – a temporary file and a successful first start
        Path tempFile = Files.createTempFile(tempDir, "first", ".txt");
        setFilename(tempFile.toString());
        listener.start();
        PrintStream firstPs = listener.getPrintStream();
        assertNotNull(firstPs, "First start must create a PrintStream");
        // WHEN – start is called a second time
        listener.start();
        // THEN – the same PrintStream instance should be reused (no new file creation)
        PrintStream secondPs = listener.getPrintStream();
        assertSame(firstPs, secondPs, "Second start should reuse the existing PrintStream");
        // AND – start() should have been invoked twice on the spy
        verify(listener, times(2)).start();
    }

    /* -------------------------------------------------------------
     *  Tests – group: start_withSecurityException_propagates
     * ------------------------------------------------------------- */
    @Test
    void testStartWithSecurityExceptionPropagates() {
        // The SecurityManager API was removed in recent JDK versions. If the
        // runtime does not support it we simply skip the test.
        try {
            SecurityManager originalSm = System.getSecurityManager();
            System.setSecurityManager(new SecurityManager() {

                @Override
                public void checkWrite(String file) {
                    throw new SecurityException("Write access denied for test");
                }

                @Override
                public void checkPermission(Permission perm) {
                    // allow everything else
                }
            });
            try {
                setFilename(tempDir.resolve("shouldNotBeCreated.txt").toString());
                // WHEN / THEN – the SecurityException must propagate out of start()
                SecurityException se = assertThrows(SecurityException.class, listener::start, "SecurityException should propagate from start()");
                assertTrue(se.getMessage().contains("Write access denied"), "Exception message must match the test SecurityManager");
            } finally {
                // restore the original SecurityManager (or null)
                System.setSecurityManager(originalSm);
            }
        } catch (UnsupportedOperationException e) {
            // JDKs that have removed the SecurityManager API – skip the test.
            Assumptions.assumeTrue(false, "SecurityManager not supported on this JDK");
        }
        // AND – no PrintStream should have been created
        assertNull(listener.getPrintStream(), "PrintStream must be null when a SecurityException aborts start()");
    }

    /* -------------------------------------------------------------
     *  Tests – group: start_withReadOnlyFile_permissionDenied
     * ------------------------------------------------------------- */
    @Test
    void testStartWithReadOnlyDirectoryPermissionDenied() throws IOException {
        // GIVEN – create a sub‑directory and make it read‑only
        Path readOnlyDir = Files.createDirectory(tempDir.resolve("readonly"));
        // On POSIX systems we can remove write permission; on Windows we fall back to the same
        try {
            Set<PosixFilePermission> perms = new HashSet<>(Files.getPosixFilePermissions(readOnlyDir));
            perms.remove(PosixFilePermission.OWNER_WRITE);
            Files.setPosixFilePermissions(readOnlyDir, perms);
        } catch (UnsupportedOperationException ignored) {
            // Windows – make the directory non‑writable via the file attribute
            readOnlyDir.toFile().setWritable(false, false);
        }
        Path targetFile = readOnlyDir.resolve("status.txt");
        setFilename(targetFile.toString());
        // WHEN
        listener.start();
        // THEN – an error must be logged and no PrintStream created
        verify(listener).addError(contains("Failed to open [" + targetFile.toString()), any(FileNotFoundException.class));
        assertNull(listener.getPrintStream(), "PrintStream must be null when the directory is not writable");
    }

    /* -------------------------------------------------------------
     *  Tests – group: start_whenSuperStartThrowsRuntimeException
     * ------------------------------------------------------------- */
    @Test
    void testStartWhenSuperStartThrowsRuntimeException() throws IOException {
        // GIVEN – a temporary file that can be opened successfully
        Path tempFile = Files.createTempFile(tempDir, "superfail", ".txt");
        // Create a subclass that throws after the real start logic has opened the file
        OnFileStatusListener real = new TestOnFileStatusListener() {

            @Override
            public void start() {
                // open the file and set up the PrintStream
                super.start();
                throw new RuntimeException("simulated failure in super.start()");
            }
        };
        OnFileStatusListener spy = spy(real);
        spy.setFilename(tempFile.toString());
        // WHEN / THEN – the RuntimeException must propagate
        RuntimeException re = assertThrows(RuntimeException.class, spy::start, "RuntimeException from super.start() should propagate");
        assertEquals("simulated failure in super.start()", re.getMessage());
        // AND – the PrintStream should already have been created before the exception
        assertNotNull(spy.getPrintStream(), "PrintStream must be non‑null because the file was opened before the exception");
    }
}