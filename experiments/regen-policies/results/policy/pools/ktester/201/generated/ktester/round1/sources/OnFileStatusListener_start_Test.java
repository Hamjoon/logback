package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintStream;
import java.io.IOException;
import java.nio.file.*;
import java.util.Comparator;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.nio.file.attribute.PosixFilePermission;
import java.security.Permission;
import java.util.HashSet;
import java.util.Set;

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
        // a fresh spy for each test – we want the real behaviour but also the ability to verify calls
        listener = spy(new OnFileStatusListener());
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
        listener.setFilename(tempFile.toString());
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
        listener.setFilename(tempDir.toString());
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
        listener.setFilename(bogus.toString());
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
        listener.setFilename("");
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
        listener.setFilename(tempFile.toString());
        listener.start();
        PrintStream firstPs = listener.getPrintStream();
        assertNotNull(firstPs, "First start must create a PrintStream");
        // WHEN – start is called a second time
        listener.start();
        // THEN – the same PrintStream instance should be reused (no new file creation)
        PrintStream secondPs = listener.getPrintStream();
        assertSame(firstPs, secondPs, "Second start should reuse the existing PrintStream");
        // AND – super.start() should be invoked again (verified via spy on the listener itself)
        // The call to super.start() ends up in the base class; we verify that start() itself
        // was invoked twice on the spy (the first call and the second call).
        // both invocations go through the spy
        verify(listener, times(2)).start();
    }

    /* -------------------------------------------------------------
     *  Tests – group: start_withSecurityException_propagates
     * ------------------------------------------------------------- */
    @Test
    void testStartWithSecurityExceptionPropagates() {
        // GIVEN – install a SecurityManager that forbids any file write operation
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
            listener.setFilename(tempDir.resolve("shouldNotBeCreated.txt").toString());
            // WHEN / THEN – the SecurityException must propagate out of start()
            SecurityException se = assertThrows(SecurityException.class, listener::start, "SecurityException should propagate from start()");
            assertTrue(se.getMessage().contains("Write access denied"), "Exception message must match the test SecurityManager");
        } finally {
            // restore the original SecurityManager to avoid side‑effects on other tests
            System.setSecurityManager(originalSm);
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
        listener.setFilename(targetFile.toString());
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
        listener.setFilename(tempFile.toString());
        // Create a spy that throws a RuntimeException when the protected
        // method from the superclass is invoked.  The easiest way is to
        // stub the call to the *protected* method `getPrintStream()` that
        // the base class uses after it has been started.  Since we cannot
        // directly stub `super.start()`, we let the real `start()` run,
        // then we replace the internal `ps` with a mock that throws when
        // any operation is performed – this mimics a failure after the
        // file has been opened.
        OnFileStatusListener real = new OnFileStatusListener() {

            @Override
            public void start() {
                // open the file and create the real PrintStream
                super.start();
                // now simulate a failure in the superclass start logic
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
