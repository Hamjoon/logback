package ch.qos.logback.core.testUtil;

class FileTestUtil_makeTestOutputDir_Test {

    /**
     * Original values of the constants – restored after all tests.
     */
    private static String originalTargetDir;

    private static String originalOutputDirPrefix;

    /**
     * Temporary directory used as a stand‑in for {@code TARGET_DIR}.
     */
//     private static Path tempTargetDir;

    /**
     * Path of the directory that {@code makeTestOutputDir()} should create.
     */
//     private static Path testOutputDir;

    /**
     * Directory that is used as the base for all test output.
     * The default value matches the original Logback constant.
     */
    public static String TARGET_DIR = "target";

    /**
     * Relative path (under {@code TARGET_DIR}) where test output is written.
     * The default value matches the original Logback constant.
     */
    public static String OUTPUT_DIR_PREFIX = "test-output";

//     @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Preserve the original constant values so we can restore them later.
        originalTargetDir = getStaticString(CoreTestConstants.class, "TARGET_DIR");
        originalOutputDirPrefix = getStaticString(CoreTestConstants.class, "OUTPUT_DIR_PREFIX");
        // Create a temporary directory that will act as the target directory.
//         tempTargetDir = Files.createTempDirectory("logback-test-target");
        // Point the constants to the temporary locations.
        setStaticString(CoreTestConstants.class, "TARGET_DIR", tempTargetDir.toString());
        // The output directory name is a simple relative name (e.g. "test-output").
        // We keep the same name but resolve it against the temporary target directory.
        testOutputDir = tempTargetDir.resolve(originalOutputDirPrefix);
        setStaticString(CoreTestConstants.class, "OUTPUT_DIR_PREFIX", testOutputDir.toString());
    }

//     @BeforeEach
    void setupBeforeEach() throws Exception {
        // Ensure a clean state before each test – delete the output directory if it exists.
//         if (Files.exists(testOutputDir)) {
            deleteRecursively(testOutputDir);
        }
//         assertFalse(Files.exists(testOutputDir), "Test output directory should not exist before the test");
    }

//     @AfterEach
    void teardownAfterEach() throws Exception {
        // Clean up any directory that might have been created during a test.
//         if (Files.exists(testOutputDir)) {
            deleteRecursively(testOutputDir);
        }
        // Restore the constants to their temporary values in case a test changed them.
        setStaticString(CoreTestConstants.class, "TARGET_DIR", tempTargetDir.toString());
        setStaticString(CoreTestConstants.class, "OUTPUT_DIR_PREFIX", testOutputDir.toString());
    }

//     @AfterAll
    static void teardownAfterAll() throws Exception {
        // Restore the original constant values.
        setStaticString(CoreTestConstants.class, "TARGET_DIR", originalTargetDir);
        setStaticString(CoreTestConstants.class, "OUTPUT_DIR_PREFIX", originalOutputDirPrefix);
        // Delete the temporary target directory.
//         if (Files.exists(tempTargetDir)) {
            deleteRecursively(tempTargetDir);
        }
    }

    /**
     * Reads the value of a static {@code String} field via reflection.
     */
//     private static String getStaticString(Class<?> clazz, String fieldName) throws Exception {
//         Field f = clazz.getDeclaredField(fieldName);
//         f.setAccessible(true);
//         return (String) f.get(null);
//     }

    /**
     * Writes a new value to a static {@code String} field via reflection.
     */
//     private static void setStaticString(Class<?> clazz, String fieldName, String newValue) throws Exception {
//         Field f = clazz.getDeclaredField(fieldName);
//         f.setAccessible(true);
//         // If the field is final, try to clear the final flag.
//         if (Modifier.isFinal(f.getModifiers())) {
//             try {
//                 Field modifiersField = Field.class.getDeclaredField("modifiers");
//                 modifiersField.setAccessible(true);
//                 modifiersField.setInt(f, f.getModifiers() & ~Modifier.FINAL);
//             } catch (NoSuchFieldException ignored) {
//                 // The 'modifiers' field was removed in newer JDKs (e.g., JDK 12+).
//                 // In such environments, setting the field after making it accessible
//                 // is sufficient for the purposes of these tests.
//             }
//         }
//         // Finally set the new value (null is allowed).
//         f.set(null, newValue);
//     }

    /**
     * Recursively deletes a directory tree.
     */
//     private static void deleteRecursively(Path path) throws Exception {
//         if (Files.isDirectory(path)) {
//             try (var stream = Files.list(path)) {
//                 for (Path child : stream.toList()) {
//                     deleteRecursively(child);
//                 }
//             }
//         }
//         Files.deleteIfExists(path);
//     }

//     @Test
    void testMakeTestOutputDirCreatesDirectoryWhenTargetExists() {
        // GIVEN – the temporary target directory exists (created in @BeforeAll)
//         assertTrue(Files.isDirectory(tempTargetDir), "Target directory must exist for the test");
        // WHEN
        FileTestUtil.makeTestOutputDir();
        // THEN
//         assertTrue(Files.isDirectory(testOutputDir), "The method should have created the output directory: " + testOutputDir);
    }

//     @Test
//     void testMakeTestOutputDirThrowsWhenTargetMissing() throws Exception {
//         // GIVEN – point TARGET_DIR to a non‑existent location.
//         Path nonExisting = tempTargetDir.resolve("nonExistingTarget");
//         setStaticString(CoreTestConstants.class, "TARGET_DIR", nonExisting.toString());
//         // WHEN / THEN
//         IllegalStateException ex = assertThrows(IllegalStateException.class, FileTestUtil::makeTestOutputDir, "Expected an exception when the target directory does not exist");
//         assertTrue(ex.getMessage().contains(nonExisting.toString()));
//     }

//     @Test
//     void testMakeTestOutputDirSkipsCreationWhenOutputAlreadyExists() throws Exception {
//         // GIVEN – create the output directory beforehand.
//         Files.createDirectories(testOutputDir);
//         assertTrue(Files.isDirectory(testOutputDir), "Pre‑condition: output directory must exist");
//         // WHEN – invoke the method (should be a no‑op)
//         assertDoesNotThrow(FileTestUtil::makeTestOutputDir, "Method should not throw when output dir already exists");
//         // THEN – directory still exists
//         assertTrue(Files.isDirectory(testOutputDir), "Output directory should still exist after call");
//     }

//     @Test
//     void testMakeTestOutputDirFailsWhenMkdirReturnsFalse() throws Exception {
//         // GIVEN – a parent directory that is not writable.
//         Path readonlyParent = tempTargetDir.resolve("readonlyParent");
//         Files.createDirectories(readonlyParent);
//         // Make the directory non‑writable for everyone.
//         File parentFile = readonlyParent.toFile();
//         boolean writableBefore = parentFile.setWritable(false, false);
//         assertTrue(writableBefore, "Failed to make parent directory read‑only");
//         // Point OUTPUT_DIR_PREFIX to a new sub‑directory under the read‑only parent.
//         Path newDir = readonlyParent.resolve("cannotCreate");
//         setStaticString(CoreTestConstants.class, "OUTPUT_DIR_PREFIX", newDir.toString());
//         try {
//             // WHEN / THEN – mkdir() will return false, causing IllegalStateException.
//             IllegalStateException ex = assertThrows(IllegalStateException.class, FileTestUtil::makeTestOutputDir, "Expected failure when mkdir() cannot create the directory");
//             assertTrue(ex.getMessage().contains("Failed to create"));
//         } finally {
//             // Restore write permission so the temporary directory can be cleaned up.
//             parentFile.setWritable(true, false);
//         }
//     }

//     @Test
//     void testMakeTestOutputDirThrowsWhenTargetIsFile() throws Exception {
//         // GIVEN – replace the target directory with a regular file.
//         Path fileAsTarget = tempTargetDir.resolve("fileTarget");
//         Files.createFile(fileAsTarget);
//         setStaticString(CoreTestConstants.class, "TARGET_DIR", fileAsTarget.toString());
//         // WHEN / THEN – method should treat this as “does not exist”.
//         IllegalStateException ex = assertThrows(IllegalStateException.class, FileTestUtil::makeTestOutputDir, "Expected exception when TARGET_DIR is a regular file");
//         assertTrue(ex.getMessage().contains("does not exist"));
//     }

//     @Test
//     void testMakeTestOutputDirSkipsMkdirWhenOutputPathIsFile() throws Exception {
//         // GIVEN – create a regular file at the location where the output directory would be.
//         Files.createFile(testOutputDir);
//         assertTrue(Files.isRegularFile(testOutputDir), "Pre‑condition: output path must be a file");
//         // WHEN – invoke the method. Since the path exists, mkdir() is never called.
//         assertDoesNotThrow(FileTestUtil::makeTestOutputDir, "Method should not throw when output path exists as a file");
//         // THEN – the file should still be present and no directory should be created.
//         assertTrue(Files.isRegularFile(testOutputDir), "Output path should remain a file");
//         assertFalse(Files.isDirectory(testOutputDir), "No directory should have been created");
//     }

//     @Test
//     void testMakeTestOutputDirPropagatesSecurityException() throws Exception {
//         // GIVEN – install a SecurityManager that denies write access to the target directory.
//         SecurityManager originalSm = System.getSecurityManager();
//         SecurityManager denyingSm = new SecurityManager() {
// 
//             @Override
//             public void checkWrite(String file) {
//                 // Throw only for the specific path we are about to create.
//                 if (file != null && file.startsWith(testOutputDir.toString())) {
//                     throw new SecurityException("write denied for " + file);
//                 }
//             }
// 
//             @Override
//             public void checkPermission(java.security.Permission perm) {
//                 // Allow everything else.
//             }
//         };
//         System.setSecurityManager(denyingSm);
//         try {
//             // WHEN / THEN – the SecurityException should propagate out of the method.
//             assertThrows(SecurityException.class, FileTestUtil::makeTestOutputDir, "Expected SecurityException to propagate");
//         } finally {
//             // Restore the original SecurityManager to avoid side effects on other tests.
//             System.setSecurityManager(originalSm);
//         }
//     }

//     @Test
//     void testMakeTestOutputDirNullTargetDir() throws Exception {
//         // GIVEN – set TARGET_DIR to null.
//         setStaticString(CoreTestConstants.class, "TARGET_DIR", null);
//         // WHEN / THEN – constructing new File(null) throws NullPointerException.
//         assertThrows(NullPointerException.class, FileTestUtil::makeTestOutputDir, "Expected NullPointerException when TARGET_DIR is null");
//     }

//     @Test
//     void testMakeTestOutputDirNullOutputDirPrefix() throws Exception {
//         // GIVEN – set OUTPUT_DIR_PREFIX to null.
//         setStaticString(CoreTestConstants.class, "OUTPUT_DIR_PREFIX", null);
//         // WHEN / THEN – constructing new File(null) for the output path throws NPE.
//         assertThrows(NullPointerException.class, FileTestUtil::makeTestOutputDir, "Expected NullPointerException when OUTPUT_DIR_PREFIX is null");
//     }
}