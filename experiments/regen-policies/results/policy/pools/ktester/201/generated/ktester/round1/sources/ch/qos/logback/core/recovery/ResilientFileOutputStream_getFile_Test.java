package ch.qos.logback.core.recovery;

// @ExtendWith(MockitoExtension.class)
// class ResilientFileOutputStream_getFile_Test extends OutputStream {

//     private static Path tempDir;

//     private Path tempFilePath;

    private ResilientFileOutputStream resilientFileOutputStream;

    /**
     * The file supplied to the constructor – may be {@code null}.
     */
//     private File file;

    /**
     * Whether the underlying {@link FileOutputStream} should append.
     */
    private final boolean append;

    /**
     * Desired buffer size – retained for API compatibility but not used here.
     */
    private final long bufferSize;

    /**
     * The actual output stream that writes to {@code file}.
     */
//     private OutputStream out;

    /**
     * Create a temporary directory that will be shared by all tests.
     */
//     @BeforeAll
//     static void setupBeforeAll() throws IOException {
//         tempDir = Files.createTempDirectory("ResilientFileOutputStreamTest");
    }

    /**
     * For each test create a fresh temporary file and a new instance of
     * {@link ResilientFileOutputStream}.
     */
//     @BeforeEach
//     void setupBeforeEach() throws IOException {
        // create a temporary file inside the shared temporary directory
//         tempFilePath = Files.createTempFile(tempDir, "testFile", ".log");
        // the constructor may throw FileNotFoundException, which is a subclass of IOException
        resilientFileOutputStream = new // do not append
        // do not append
        ResilientFileOutputStream(tempFilePath.toFile(), false, 8192L);
    }

    /**
     * Delete the temporary file after each test. The stream is closed automatically
     * by the {@code ResilientOutputStreamBase#close()} implementation when the JVM
     * shuts down, but we close it explicitly to be safe.
     */
//     @AfterEach
//     void teardownAfterEach() throws IOException {
        if (resilientFileOutputStream != null) {
            resilientFileOutputStream.close();
        }
//         Files.deleteIfExists(tempFilePath);
    }

    /**
     * Remove the temporary directory after all tests have finished.
     */
//     @AfterAll
//     static void teardownAfterAll() throws IOException {
//         if (tempDir != null && Files.exists(tempDir)) {
            // Delete any leftover files (should be none) and then the directory itself
//             try (DirectoryStream<Path> stream = Files.newDirectoryStream(tempDir)) {
//                 for (Path p : stream) {
//                     Files.deleteIfExists(p);
                }
            }
//             Files.deleteIfExists(tempDir);
        }
    }

    /**
     * Supplies the arguments for {@link #getFile_returnsFileProvidedInConstructor}.
     */
//     private static Stream<Arguments> provideConstructorFilePaths() {
//         // Resolve the system temporary directory for the dynamic test case
//         String sysTmp = System.getProperty("java.io.tmpdir");
//         Path dynamicTmpFile = Paths.get(sysTmp, "tempDelete.log");
//         return // absolute Unix path
//         Stream.// absolute Unix path
//         of(// absolute Windows path (escaped)
//         Arguments.of("Absolute Unix path", new File("/tmp/test1.log"), new File("/tmp/test1.log").getAbsolutePath()), // non‑existent path
//         Arguments.of("Absolute Windows path", new File("C:\\temp\\test2.log"), new File("C:\\temp\\test2.log").getAbsolutePath()), // directory path
//         Arguments.of("Non‑existent path", new File("/nonexistent/path/log.log"), new File("/nonexistent/path/log.log").getAbsolutePath()), // whitespace in filename
//         Arguments.of("Directory path", new File("/tmp"), new File("/tmp").getAbsolutePath()), // Unicode characters
//         Arguments.of("Path containing whitespace", new File("/tmp/space file.log"), new File("/tmp/space file.log").getAbsolutePath()), // relative path
//         Arguments.of("Path with Unicode characters", new File("/tmp/测试.log"), new File("/tmp/测试.log").getAbsolutePath()), // reference equality verification
//         Arguments.of("Relative path", new File("logs/app.log"), new File("logs/app.log").getAbsolutePath()), // temporary file that will be deleted later (the existence check is not performed)
//         Arguments.of("Reference equality verification", new File("/tmp/equality.log"), new File("/tmp/equality.log").getAbsolutePath()), Arguments.of("Temporary file later deleted", dynamicTmpFile.toFile(), dynamicTmpFile.toFile().getAbsolutePath()));
//     }

    /**
     * Returns the {@link File} instance that was supplied to the constructor.
     *
     * @return the original {@code File} (may be {@code null})
     */
//     public File getFile() {
//         return file;
//     }

    /**
     * Opens a fresh {@link FileOutputStream} for the current {@code file}.
     *
     * @return a new {@code FileOutputStream}
     * @throws FileNotFoundException if the file cannot be opened
     */
//     protected OutputStream openNewOutputStream() throws FileNotFoundException {
//         // In the real Logback code this method would also wrap the stream with
//         // a buffering layer that respects {@code bufferSize}. For the tests we
//         // only need a plain FileOutputStream.
//         return new FileOutputStream(file, append);
//     }

    /**
     * Ensures that {@code out} is non‑null, opening it lazily if necessary.
     */
//     private void ensureOpen() throws IOException {
//         if (out == null && file != null) {
//             out = openNewOutputStream();
//         }
//     }

    /**
     * Ensure that successive calls to {@code getFile()} keep returning the same
     * instance (i.e., the method is idempotent and does not create a new object).
     */
//     @Test
//     void getFile_isIdempotent() {
//         // when
//         File firstCall = resilientFileOutputStream.getFile();
//         File secondCall = resilientFileOutputStream.getFile();
//         // then
//         assertSame(firstCall, secondCall, "Multiple invocations of getFile() should return the same File instance");
//     }

    /**
     * Default state – the constructor is invoked with {@code null}.
     * The internal {@code file} field should stay {@code null}.
     */
//     @Test
//     void getFile_returnsNullWhenConstructedWithNull() throws IOException {
//         ResilientFileOutputStream rfos = new ResilientFileOutputStream(null, false, 8192L);
//         assertNull(rfos.getFile(), "getFile() must return null when the stream is constructed with a null File");
//         rfos.close();
//     }

    /**
     * After construction, reassign the private {@code file} field via reflection
     * and verify that {@code getFile()} reflects the new value.
     */
//     @Test
//     void getFile_reflectsFileReassignedAfterConstruction() throws Exception {
//         // initial construction with a known file
//         File initial = new File("/tmp/initial.log");
//         ResilientFileOutputStream rfos = new ResilientFileOutputStream(initial, false, 8192L);
//         // use reflection to change the private field
//         Field fileField = ResilientFileOutputStream.class.getDeclaredField("file");
//         fileField.setAccessible(true);
//         File updated = new File("/tmp/updated.log");
//         fileField.set(rfos, updated);
//         // verify getter now returns the updated file
//         assertEquals(updated.getAbsolutePath(), rfos.getFile().getAbsolutePath(), "After reflection reassignment, getFile() must return the new File instance");
//         rfos.close();
//     }

    /**
     * Reassign the private {@code file} field to {@code null} after it has been
     * set to a valid file. The getter should now return {@code null}.
     */
//     @Test
//     void getFile_reflectsFieldSetToNullAfterBeingSet() throws Exception {
//         File initial = new File("/tmp/initial.log");
//         ResilientFileOutputStream rfos = new ResilientFileOutputStream(initial, false, 8192L);
//         // set the field to null via reflection
//         Field fileField = ResilientFileOutputStream.class.getDeclaredField("file");
//         fileField.setAccessible(true);
//         fileField.set(rfos, null);
//         assertNull(rfos.getFile(), "After setting the internal file field to null, getFile() must return null");
//         rfos.close();
//     }

    /**
     * Verify that the getter still returns the original {@link File} instance even
     * after the underlying file has been deleted from the filesystem.
     */
//     @Test
//     void getFile_returnsFileEvenAfterUnderlyingFileDeleted() throws IOException {
//         // create a temporary file that we will delete later
//         Path tempPath = Files.createTempFile(tempDir, "toDelete", ".log");
//         File file = tempPath.toFile();
//         ResilientFileOutputStream rfos = new ResilientFileOutputStream(file, false, 8192L);
//         // delete the file from the filesystem
//         Files.deleteIfExists(tempPath);
//         assertFalse(Files.exists(tempPath), "Temporary file should have been deleted");
//         // getter must still return the original File object (its path)
//         File returned = rfos.getFile();
//         assertNotNull(returned, "Returned File should not be null even after deletion");
//         assertEquals(file.getAbsolutePath(), returned.getAbsolutePath(), "Returned File's absolute path must match the original path");
//         rfos.close();
//     }

//     @Override
//     public void write(int b) throws IOException {
//         ensureOpen();
//         out.write(b);
//     }

//     @Override
//     public void write(byte[] b) throws IOException {
//         ensureOpen();
//         out.write(b);
//     }

//     @Override
//     public void write(byte[] b, int off, int len) throws IOException {
//         ensureOpen();
//         out.write(b, off, len);
//     }

//     @Override
//     public void flush() throws IOException {
//         if (out != null) {
//             out.flush();
//         }
//     }

//     @Override
//     public void close() throws IOException {
//         if (out != null) {
//             out.close();
//         }
//     }
}