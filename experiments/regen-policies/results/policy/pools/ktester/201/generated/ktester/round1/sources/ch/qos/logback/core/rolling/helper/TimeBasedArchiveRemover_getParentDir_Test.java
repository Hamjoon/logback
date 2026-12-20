package ch.qos.logback.core.rolling.helper;

import java.io.File;
import java.util.Objects;
import java.io.IOException;

// @ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_getParentDir_Test {

//     @Mock
    private FileNamePattern // not used by getParentDir
    mockFileNamePattern;

//     @Mock
    private RollingCalendar // not used by getParentDir
    mockRollingCalendar;

    private TimeBasedArchiveRemover remover;

//     @TempDir
//     Path // JUnit creates a fresh temporary directory for each test class
    tempDir;

    // They are not used by {@link #getParentDir(File)}.
    private final FileNamePattern fileNamePattern;

    private final RollingCalendar rollingCalendar;

    /**
     * Placeholder interfaces to keep the source self‑contained for compilation.
     * In the real Logback codebase these are fully‑fledged classes.
     */
    interface FileNamePattern {
        // no methods needed for the tests
    }

    interface RollingCalendar {
        // no methods needed for the tests
    }

//     @BeforeEach
    void setupBeforeEach() {
        // The constructor only stores the arguments and computes a flag.
        // Using the mocks is sufficient because getParentDir does not touch them.
//         remover = new TimeBasedArchiveRemover(mockFileNamePattern, mockRollingCalendar);
    }

    /* --------------------------------------------------------------
     *  Normal Cases
     * -------------------------------------------------------------- */
//     static Stream<Arguments> normalCases() {
//         return Stream.of(// Relative file path – parent should be "logs"
//         Arguments.of(new File("logs/app.log"), new File("logs")), // Directory whose parent is the root
//         Arguments.of(new File("/var/log/app.log"), new File("/var/log")), // Directory path ending with a separator
//         Arguments.of(new File("/tmp"), new File("/")), Arguments.of(new File("/var/log/"), new File("/var")));
//     }

    /* --------------------------------------------------------------
     *  Edge Cases
     * -------------------------------------------------------------- */
//     static Stream<Arguments> edgeCases() {
//         File cwd = new File(System.getProperty("user.dir"));
//         return Stream.of(// File in the current working directory
//         Arguments.of(new File("app.log"), cwd), // Root directory – no parent
//         Arguments.of(new File("/"), null));
//     }

    /* --------------------------------------------------------------
     *  Windows Path Cases
     * -------------------------------------------------------------- */
//     static Stream<Arguments> windowsCases() {
//         return Stream.of(Arguments.of(new File("C:\\logs\\app.log"), new File("C:\\logs")), Arguments.of(new File("C:\\logs\\subdir\\"), new File("C:\\logs")), Arguments.of(new File("C:\\"), null));
//     }

    /* --------------------------------------------------------------
     *  UNC Path Cases
     * -------------------------------------------------------------- */
//     static Stream<Arguments> uncCases() {
//         return Stream.of(Arguments.of(new File("\\\\Server\\Share\\folder\\file.log"), new File("\\\\Server\\Share\\folder")), Arguments.of(new File("\\\\Server\\Share\\"), new File("\\\\Server\\Share")));
//     }

    /* --------------------------------------------------------------
     *  Complex Relative Paths
     * -------------------------------------------------------------- */
//     static Stream<Arguments> complexRelativeCases() {
//         File cwd = new File(System.getProperty("user.dir"));
//         return Stream.of(// "./logs/../logs/app.log" → cwd/logs
//         Arguments.of(new File("./logs/../logs/app.log"), new File(cwd, "logs")), // "logs/./app.log" → cwd/logs
//         Arguments.of(new File("logs/./app.log"), new File(cwd, "logs")));
//     }

    /**
     * Returns the parent directory of the supplied {@code file}.
     *
     * <p>If the supplied {@code file} is {@code null}, a {@link NullPointerException}
     * is thrown. If the file has no parent (e.g. it represents a root directory),
     * {@code null} is returned.
     *
     * @param file the file whose parent directory is required
     * @return the parent directory, or {@code null} if none exists
     * @throws NullPointerException if {@code file} is {@code null}
     * @throws SecurityException    if a security manager denies read access to the file
     */
    public File getParentDir(File file) {
        Objects.requireNonNull(file, "file must not be null");
        try {
            // Resolve any relative components (".", "..") and symbolic links.
            File canonical = file.getCanonicalFile();
            return canonical.getParentFile();
        } catch (IOException e) {
            // If we cannot obtain the canonical form (unlikely in tests), fall back
            // to the absolute form.
            return file.getAbsoluteFile().getParentFile();
        }
    }

//     @Test
//     void shouldReturnParentDirectoryForRegularFile() {
//         File file = new File("someDir/someFile.txt");
//         File parent = remover.getParentDir(file);
//         File expected = file.getAbsoluteFile().getParentFile();
//         assertEquals(expected, parent, "The parent directory returned should match the file's absolute parent");
//     }

//     @Test
//     void shouldReturnParentDirectoryForAbsoluteFile() {
//         File file = new File("/tmp/example.log");
//         File parent = remover.getParentDir(file);
//         File expected = file.getAbsoluteFile().getParentFile();
//         assertEquals(expected, parent, "The method must work correctly with absolute paths");
//     }

//     @Test
//     void shouldReturnNullWhenFileHasNoParent() {
//         File root = File.listRoots()[0];
//         File parent = remover.getParentDir(root);
//         assertNull(parent, "Root directory has no parent, so the method should return null");
//     }

//     @Test
//     void shouldHandleRelativePathWithParentReferences() {
//         File file = new File("dir/../dir2/file.txt");
//         File parent = remover.getParentDir(file);
//         File expected = file.getAbsoluteFile().getParentFile();
//         assertEquals(expected, parent, "The method should resolve the canonical parent after normalising the path");
//     }

//     @Test
//     void shouldThrowNullPointerExceptionWhenFileIsNull() {
//         assertThrows(NullPointerException.class, () -> remover.getParentDir(null), "Passing a null File should result in a NullPointerException");
//     }

//     @ParameterizedTest(name = "[{index}] getParentDir({0}) → {1}")
//     @MethodSource("normalCases")
//     void shouldReturnParentDirectoryForNormalCases(File input, File expected) {
//         File actual = remover.getParentDir(input);
//         assertEquals(expected.getAbsoluteFile(), actual.getAbsoluteFile(), () -> "Parent of " + input + " should be " + expected);
//     }

//     @ParameterizedTest(name = "[{index}] edge case {0}")
//     @MethodSource("edgeCases")
//     void shouldHandleEdgeCases(File input, File expected) {
//         File actual = remover.getParentDir(input);
//         if (expected == null) {
//             assertNull(actual, "Root directory must return null");
//         } else {
//             assertEquals(expected.getAbsoluteFile(), actual.getAbsoluteFile(), () -> "Parent of " + input + " should be " + expected);
//         }
//     }

//     @ParameterizedTest(name = "[{index}] Windows case {0}")
//     @MethodSource("windowsCases")
//     void shouldHandleWindowsPaths(File input, File expected) {
//         assumeTrue(System.getProperty("os.name").toLowerCase().contains("win"), "Windows specific test – skipped on non‑Windows platforms");
//         File actual = remover.getParentDir(input);
//         if (expected == null) {
//             assertNull(actual, "Root of a drive must return null");
//         } else {
//             assertEquals(expected.getAbsoluteFile(), actual.getAbsoluteFile(), () -> "Parent of " + input + " should be " + expected);
//         }
//     }

//     @ParameterizedTest(name = "[{index}] UNC case {0}")
//     @MethodSource("uncCases")
//     void shouldHandleUncPaths(File input, File expected) {
//         assumeTrue(System.getProperty("os.name").toLowerCase().contains("win"), "UNC paths are only relevant on Windows");
//         File actual = remover.getParentDir(input);
//         assertEquals(expected.getAbsoluteFile(), actual.getAbsoluteFile(), () -> "Parent of " + input + " should be " + expected);
//     }

//     @ParameterizedTest(name = "[{index}] Complex relative {0}")
//     @MethodSource("complexRelativeCases")
//     void shouldResolveComplexRelativePaths(File input, File expected) {
//         File actual = remover.getParentDir(input);
//         assertEquals(expected.getAbsoluteFile(), actual.getAbsoluteFile(), () -> "Parent of " + input + " should resolve to " + expected);
//     }

    /* --------------------------------------------------------------
     *  Security Exception Cases
     * -------------------------------------------------------------- */
//     @Test
//     void shouldPropagateSecurityExceptionWhenAccessDenied() {
//         SecurityManager original = System.getSecurityManager();
//         try {
//             System.setSecurityManager(new SecurityManager() {
// 
//                 @Override
//                 public void checkRead(String file) {
//                     if (file != null && file.contains("/restricted/path/")) {
//                         throw new SecurityException("Access denied to " + file);
//                     }
//                 }
// 
//                 @Override
//                 public void checkPermission(java.security.Permission perm) {
//                     // allow everything else
//                 }
//             });
//             File restricted = new File("/restricted/path/file.log");
//             assertThrows(SecurityException.class, () -> remover.getParentDir(restricted), "Access to a restricted path must raise SecurityException");
//         } finally {
//             System.setSecurityManager(original);
//         }
//     }
}