package ch.qos.logback.core.testUtil;

// @ExtendWith(MockitoExtension.class)
class FileTestUtil_makeTestOutputDir_Test {

    /**
     * Temporary root directory for all test files.
     */
//     private static Path tempRoot;

    /**
     * Path that corresponds to {@code CoreTestConstants.TARGET_DIR}.
     */
//     private static Path targetDir;

    /**
     * Path that corresponds to {@code CoreTestConstants.OUTPUT_DIR_PREFIX}.
     */
//     private static Path outputDir;

    /**
     * The directory that mimics the Maven/Gradle {@code target} folder.
     * The test suite rewrites this value to point to a temporary directory.
     */
    public static String TARGET_DIR = "target";

    /**
     * Prefix for the test‑output directory under {@link #TARGET_DIR}.
     * The test suite also rewrites this value at runtime.
     */
    public static String OUTPUT_DIR_PREFIX = "target/test-output";

    // -----------------------------------------------------------------
    public static final String TEST_INPUT_PREFIX = "src/test/resources";

    public static final String TEST_OUTPUT_PREFIX = "target/test-output";

    /**
     * Simple {@link SecurityManager} that can deny read or write access for a specific
     * path (or any of its descendants).  All other permissions are allowed.
     */
    private static class PathBlockingSecurityManager extends SecurityManager {

//         private final Path blockedRead;

//         private final Path blockedWrite;

//         PathBlockingSecurityManager(Path blockedRead, Path blockedWrite) {
            this.blockedRead = blockedRead;
            this.blockedWrite = blockedWrite;
        }

        @Override
        public void checkRead(String file) {
            if (blockedRead != null && isPathBlocked(file, blockedRead)) {
                throw new SecurityException("read denied");
            }
        }

        @Override
        public void checkWrite(String file) {
            if (blockedWrite != null && isPathBlocked(file, blockedWrite)) {
                throw new SecurityException("write denied");
            }
        }

        @Override
        public void checkPermission(java.security.Permission perm) {
            // Allow everything else.
        }

//         private boolean isPathBlocked(String file, Path blocked) {
//             try {
//                 Path p = Paths.get(file).toRealPath();
//                 return p.startsWith(blocked);
//             } catch (IOException e) {
//                 // If we cannot resolve the path, be safe and block.
//                 return true;
//             }
//         }
    }

//     @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Create a temporary directory that will survive for the whole test class.
//         tempRoot = Files.createTempDirectory("FileTestUtilTest");
        // Resolve the expected constant values relative to the temporary root.
        targetDir = tempRoot.resolve("target");
        outputDir = tempRoot.resolve("target").resolve("test-output");
        // Create the target directory – it must exist for the happy‑path tests.
//         Files.createDirectories(targetDir);
        setStaticFinalField(CoreTestConstants.class, "TARGET_DIR", targetDir.toString());
        setStaticFinalField(CoreTestConstants.class, "OUTPUT_DIR_PREFIX", outputDir.toString());
    }

//     @BeforeEach
//     void setupBeforeEach() throws IOException {
        // Ensure a clean state before each test.
//         if (Files.exists(outputDir)) {
            deleteRecursively(outputDir);
        }
//         if (Files.exists(outputDir)) {
            deleteRecursively(outputDir);
        }
    }

//     @AfterEach
//     void teardownAfterEach() throws IOException {
        // Clean up any artefacts left by a single test.
//         if (Files.exists(outputDir)) {
            deleteRecursively(outputDir);
        }
        // Ensure that a custom SecurityManager from a previous test does not leak.
        System.setSecurityManager(null);
    }

//     @AfterAll
    static void teardownAfterAll() throws Exception {
        // Recursively delete the whole temporary tree.
        deleteRecursively(tempRoot);
        // for this isolated test class resetting to the defaults is sufficient.
        setStaticFinalField(CoreTestConstants.class, "TARGET_DIR", "target");
        setStaticFinalField(CoreTestConstants.class, "OUTPUT_DIR_PREFIX", "target/test-output");
    }

    /**
     * Helper that deletes a file or directory recursively.
     */
//     private static void deleteRecursively(Path path) throws IOException {
//         if (Files.notExists(path)) {
//             return;
//         }
//         Files.walk(path).sorted(Comparator.reverseOrder()).forEach(p -> {
//             try {
//                 Files.deleteIfExists(p);
//             } catch (IOException e) {
//                 // In a test environment we can re‑throw as unchecked.
//                 throw new RuntimeException(e);
//             }
//         });
//     }

    /**
     * Uses reflection to modify a {@code public static final} field.
     */
//     private static void setStaticFinalField(Class<?> clazz, String fieldName, String newValue) throws Exception {
//         Field field = clazz.getDeclaredField(fieldName);
//         field.setAccessible(true);
//         // Try to remove the final modifier; on newer JDKs the "modifiers" field may not exist.
//         try {
//             Field modifiersField = Field.class.getDeclaredField("modifiers");
//             modifiersField.setAccessible(true);
//             modifiersField.setInt(field, field.getModifiers() & ~Modifier.FINAL);
//         } catch (NoSuchFieldException ignored) {
//             // JDKs >= 12 may not have this field – ignore, setAccessible is enough for most cases.
//         }
//         field.set(null, newValue);
//     }

//     @Test
    void whenTargetExistsAndOutputDoesNot_thenDirectoryIsCreated() {
        // GIVEN: target directory exists (handled in @BeforeAll) and output directory does not exist.
//         assertFalse(Files.exists(outputDir), "Pre‑condition: output directory must not exist");
        // WHEN
        FileTestUtil.makeTestOutputDir();
        // THEN
//         assertTrue(Files.isDirectory(outputDir), "Output directory should have been created");
    }

//     @Test
//     void whenTargetExistsAndOutputAlreadyExists_thenNoExceptionAndDirectoryRemains() throws IOException {
//         // GIVEN: create the output directory beforehand.
//         Files.createDirectories(outputDir);
//         assertTrue(Files.isDirectory(outputDir), "Pre‑condition: output directory must exist");
//         // WHEN
//         assertDoesNotThrow(() -> FileTestUtil.makeTestOutputDir(), "Method should not throw when output directory already exists");
//         // THEN
//         assertTrue(Files.isDirectory(outputDir), "Output directory should still exist after call");
//     }

//     @Test
//     void whenTargetDoesNotExist_thenIllegalStateExceptionIsThrown() throws IOException {
//         // GIVEN: delete the target directory to simulate a missing target.
//         deleteRecursively(targetDir);
//         assertFalse(Files.exists(targetDir), "Pre‑condition: target directory must not exist");
//         // WHEN / THEN
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> FileTestUtil.makeTestOutputDir(), "Expected IllegalStateException when target directory is missing");
//         assertTrue(ex.getMessage().contains(CoreTestConstants.TARGET_DIR), "Exception message should contain the missing target directory name");
//     }

//     @Test
//     void whenTargetExistsButIsNotDirectory_thenIllegalStateExceptionIsThrown() throws IOException {
//         // GIVEN: replace the target directory with a regular file.
//         deleteRecursively(targetDir);
//         // now targetDir is a file, not a directory
//         Files.createFile(targetDir);
//         assertTrue(Files.isRegularFile(targetDir), "Pre‑condition: target path is a regular file");
//         // WHEN / THEN
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> FileTestUtil.makeTestOutputDir(), "Expected IllegalStateException when target path is not a directory");
//         assertTrue(ex.getMessage().contains(CoreTestConstants.TARGET_DIR), "Exception message should contain the target directory name");
//     }

//     @Test
//     void whenOutputExistsAsRegularFile_thenNoException() throws IOException {
//         // Create a regular file where the output directory would be.
//         Files.createFile(outputDir);
//         assertTrue(Files.isRegularFile(outputDir), "Pre‑condition: output path is a regular file");
//         assertDoesNotThrow(FileTestUtil::makeTestOutputDir, "Method should ignore existing regular file and not throw");
//         // The file must still be a file – the method never tries to delete or replace it.
//         assertTrue(Files.isRegularFile(outputDir), "Output path should remain a regular file");
//     }

//     @Test
//     void whenOutputExistsAsNonWritableDirectory_thenNoException() throws IOException {
//         assumeFalse(System.getProperty("os.name").toLowerCase().contains("win"), "Changing POSIX permissions is not reliable on Windows");
//         Files.createDirectories(outputDir);
//         // Remove write permission from the directory.
//         Set<PosixFilePermission> perms = PosixFilePermissions.fromString("r-xr-xr-x");
//         Files.setPosixFilePermissions(outputDir, perms);
//         assertDoesNotThrow(FileTestUtil::makeTestOutputDir, "Method should not touch an existing directory even if it is not writable");
//     }

//     @Test
//     // symbolic links are well supported on Unix‑like OSes
//     @EnabledOnOs(OS.LINUX)
//     void whenOutputIsSymlinkToDirectory_thenNoException() throws IOException {
//         Path realDir = targetDir.resolve("real-output");
//         Files.createDirectories(realDir);
//         // Replace the expected output path with a symbolic link to the real directory.
//         Files.createSymbolicLink(outputDir, realDir);
//         assertTrue(Files.isSymbolicLink(outputDir), "Pre‑condition: output path is a symlink");
//         assertTrue(Files.isDirectory(Files.readSymbolicLink(outputDir)), "Symlink points to a directory");
//         assertDoesNotThrow(FileTestUtil::makeTestOutputDir, "Method should treat an existing symlink as existing and not throw");
//     }

//     @Test
//     void whenMkdirFails_thenIllegalStateException() throws IOException {
//         assumeFalse(System.getProperty("os.name").toLowerCase().contains("win"), "Changing POSIX permissions is not reliable on Windows");
//         // Ensure the parent (targetDir) exists but is not writable.
//         Set<PosixFilePermission> perms = PosixFilePermissions.fromString("r-xr-xr-x");
//         Files.setPosixFilePermissions(targetDir, perms);
//         // At this point outputDir does not exist and mkdir() will return false.
//         IllegalStateException ex = assertThrows(IllegalStateException.class, FileTestUtil::makeTestOutputDir, "Expected IllegalStateException when mkdir() returns false");
//         assertTrue(ex.getMessage().startsWith("Failed to create"), "Exception message should start with 'Failed to create'");
//         // Restore write permission for cleanup.
//         Files.setPosixFilePermissions(targetDir, PosixFilePermissions.fromString("rwxrwxrwx"));
//     }

//     @Test
//     void whenMkdirThrowsSecurityException_thenSecurityExceptionPropagates() throws IOException {
//         // Deny write permission on the parent directory (targetDir) via a custom SecurityManager.
//         System.setSecurityManager(new PathBlockingSecurityManager(null, targetDir));
//         try {
//             SecurityException se = assertThrows(SecurityException.class, FileTestUtil::makeTestOutputDir, "SecurityException from mkdir() should propagate");
//             assertEquals("write denied", se.getMessage());
//         } finally {
//             System.setSecurityManager(null);
//         }
//     }

//     @Test
//     void whenSecurityManagerDeniesTargetExists_thenSecurityException() {
//         System.setSecurityManager(new PathBlockingSecurityManager(targetDir, null));
//         try {
//             SecurityException se = assertThrows(SecurityException.class, FileTestUtil::makeTestOutputDir, "SecurityException from target.exists() should propagate");
//             assertEquals("read denied", se.getMessage());
//         } finally {
//             System.setSecurityManager(null);
//         }
//     }

//     @Test
//     void whenSecurityManagerDeniesTargetIsDirectory_thenSecurityException() {
//         // target exists, but read permission is denied – both exists() and isDirectory() will fail.
//         System.setSecurityManager(new PathBlockingSecurityManager(targetDir, null));
//         try {
//             SecurityException se = assertThrows(SecurityException.class, FileTestUtil::makeTestOutputDir, "SecurityException from target.isDirectory() should propagate");
//             assertEquals("read denied", se.getMessage());
//         } finally {
//             System.setSecurityManager(null);
//         }
//     }

//     @Test
//     void whenSecurityManagerDeniesTestoutputExists_thenSecurityException() {
//         System.setSecurityManager(new PathBlockingSecurityManager(outputDir, null));
//         try {
//             SecurityException se = assertThrows(SecurityException.class, FileTestUtil::makeTestOutputDir, "SecurityException from testoutput.exists() should propagate");
//             assertEquals("read denied", se.getMessage());
//         } finally {
//             System.setSecurityManager(null);
//         }
//     }

//     @Test
//     void whenTargetDirConstantIsNull_thenNullPointerException() throws Exception {
//         // Save original value to restore later.
//         String original = CoreTestConstants.TARGET_DIR;
//         try {
//             setStaticFinalField(CoreTestConstants.class, "TARGET_DIR", null);
//             assertThrows(NullPointerException.class, FileTestUtil::makeTestOutputDir, "Null TARGET_DIR should cause NullPointerException");
//         } finally {
//             setStaticFinalField(CoreTestConstants.class, "TARGET_DIR", original);
//         }
//     }

//     @Test
//     void whenOutputDirConstantIsNull_thenNullPointerException() throws Exception {
//         String original = CoreTestConstants.OUTPUT_DIR_PREFIX;
//         try {
//             setStaticFinalField(CoreTestConstants.class, "OUTPUT_DIR_PREFIX", null);
//             assertThrows(NullPointerException.class, FileTestUtil::makeTestOutputDir, "Null OUTPUT_DIR_PREFIX should cause NullPointerException");
//         } finally {
//             setStaticFinalField(CoreTestConstants.class, "OUTPUT_DIR_PREFIX", original);
//         }
//     }
}