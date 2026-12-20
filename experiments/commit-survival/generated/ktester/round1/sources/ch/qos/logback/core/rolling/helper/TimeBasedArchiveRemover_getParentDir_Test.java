package ch.qos.logback.core.rolling.helper;

import java.io.File;
import java.io.IOException;
import java.security.Permission;
import java.util.stream.Stream;

import javax.naming.Context; // <-- remove this if it conflicts, but we keep only the needed one
// The test needs the Logback Context, not javax.naming.Context
// So we will import the correct one and remove the conflicting import.
// import ch.qos.logback.core.Context;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

import java.util.stream.Stream;

/**
 * Unit tests for {@link TimeBasedArchiveRemover#getParentDir(File)}.
 */
@ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_getParentDir_Test {

    // -----------------------------------------------------------------------
    @Mock
//     Context mockContext; // required by FileNamePattern ctor

    @Mock
    RollingCalendar mockRollingCalendar; // not used by getParentDir, but needed for ctor

    // -----------------------------------------------------------------------
    private TimeBasedArchiveRemover remover;

    // -----------------------------------------------------------------------
    @BeforeEach
    void setupBeforeEach() {
        // Build a real FileNamePattern – the pattern itself is irrelevant for
        // getParentDir, we only need a non‑null instance.
        FileNamePattern fileNamePattern = new FileNamePattern("dummy-%d{yyyy-MM-dd}.log", mockContext);
        // Use a real RollingCalendar – again its behaviour is not exercised here.
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        // Construct the class under test.
        remover = new TimeBasedArchiveRemover(fileNamePattern, rc);
    }

    /**
     * Supplies test data matching the JSON specification.
     * The {@code expected} element is either a {@link File} (the expected parent)
     * or {@code null} (when the parent should be null) or an exception class.
     */
    static Stream<Arguments> provideParentDirCases() {
        String userDir = System.getProperty("user.dir");
        return Stream.of(
                // 1. Relative file path "logs/app.log"
                Arguments.of("Relative file path – parent should be absolute \"logs\" directory",
                        new File("logs/app.log"), new File("logs")),
                // 2. Absolute file path "/var/log/app.log" (Unix)
                Arguments.of("Absolute Unix file – parent should be \"/var/log\"",
                        new File("/var/log/app.log"), new File("/var/log")),
                // 3. Unix root "/" – no parent
                Arguments.of("Unix root – no parent", new File("/"), null),
                // 4. Windows drive root "C:\" – only run on Windows
                Arguments.of("Windows drive root – no parent", new File("C:\\"), null),
                // 5. Null argument – expect NPE
                Arguments.of("Null argument – should throw NullPointerException", null, NullPointerException.class),
                // 6. Relative file name without directory component "app.log"
                Arguments.of("Relative file without directory – parent should be cwd",
                        new File("app.log"), new File(userDir)),
                // 7. Relative directory path ending with separator "logs/"
                Arguments.of("Relative directory ending with separator – parent should be cwd",
                        new File("logs/"), new File(userDir)),
                // 8. Path with navigation ".." – "logs/../app.log"
                Arguments.of("Path containing \"..\" – parent should be cwd",
                        new File("logs/../app.log"), new File(userDir)),
                // 9. Windows UNC path "\\\\server\\share\\folder\\app.log"
                Arguments.of("Windows UNC path – parent should be UNC directory",
                        new File("\\\\server\\share\\folder\\app.log"),
                        new File("\\\\server\\share\\folder")),
                // 10. Deeply nested absolute path "/a/b/c/d/e.log"
                Arguments.of("Deeply nested absolute path – parent should be \"/a/b/c/d\"",
                        new File("/a/b/c/d/e.log"), new File("/a/b/c/d")),
                // 11. Relative path with space "my logs/app.log"
                Arguments.of("Relative path with space – parent should be absolute \"my logs\"",
                        new File("my logs/app.log"), new File("my logs"))
        );
    }

    @Test
    void shouldReturnAbsoluteParentDirectoryForRelativeFile() {
        // given – a relative file path
        File relativeFile = new File("logs/app.log");
        // when
        File parent = remover.getParentDir(relativeFile);
        // then – parent should be the absolute representation of "logs"
        assertNotNull(parent, "Parent directory must not be null for a normal file");
        File expectedParent = new File("logs").getAbsoluteFile();
        assertEquals(expectedParent, parent, "The returned parent directory should be the absolute form of the file's parent");
    }

    @Test
    void shouldReturnAbsoluteParentDirectoryForAbsoluteFile() {
        // given – an absolute file path
        File absoluteFile = new File("/tmp/example.log");
        // when
        File parent = remover.getParentDir(absoluteFile);
        // then – parent should be "/tmp"
        assertNotNull(parent, "Parent directory must not be null for an absolute file");
        File expectedParent = new File("/tmp").getAbsoluteFile();
        assertEquals(expectedParent, parent, "The returned parent directory should match the absolute parent of the supplied file");
    }

    @Test
    void shouldReturnNullWhenFileHasNoParent() {
        // given – a root path (has no parent)
        File root = new File("/");
        // when
        File parent = remover.getParentDir(root);
        // then
        assertNull(parent, "Root directory should have no parent");
    }

    // -----------------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideParentDirCases")
    void getParentDir_variousScenarios(String description, File input, Object expected) {
        if (expected instanceof Class) {
            // Expected an exception type
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            assertThrows(exClass, () -> remover.getParentDir(input),
                    "Expected " + exClass.getSimpleName() + " for input: " + input);
        } else {
            // Expected a concrete File (or null)
            File result = remover.getParentDir(input);
            if (expected == null) {
                assertNull(result, description);
            } else {
                assertNotNull(result, description);
                assertEquals(((File) expected).getAbsoluteFile(),
                        result.getAbsoluteFile(),
                        description);
            }
        }
    }

    // -----------------------------------------------------------------------
    @Test
    void getParentDir_propagatesSecurityException() {
        // This test is only meaningful on platforms that still allow installing a SecurityManager.
        // JDK 17+ still permits it for the duration of the test.
        SecurityManager original = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkRead(String file) {
                    // Deny read access for the specific path used in the test.
                    if (file != null && file.contains("/restricted/")) {
                        throw new SecurityException("Access denied to " + file);
                    }
                }

                @Override
                public void checkPermission(Permission perm) {
                    // Allow everything else.
                }
            });
            File restrictedFile = new File("/restricted/app.log");
            // The call to getParentDir will eventually call getCanonicalFile()/getAbsoluteFile,
            // which triggers a read check.
            assertThrows(SecurityException.class,
                    () -> remover.getParentDir(restrictedFile),
                    "Expected SecurityException when SecurityManager denies read access");
        } finally {
            // Restore original SecurityManager to avoid side‑effects on other tests.
            System.setSecurityManager(original);
        }
    }

    // -----------------------------------------------------------------------
    @Test
    @EnabledOnOs(OS.WINDOWS)
    void windowsRootHasNoParent() {
        File windowsRoot = new File("C:\\");
        assertNull(remover.getParentDir(windowsRoot), "Windows drive root should have no parent directory");
    }

    @Test
    @EnabledOnOs(OS.WINDOWS)
    void windowsUncPathParent() {
        File uncFile = new File("\\\\server\\share\\folder\\app.log");
        File parent = remover.getParentDir(uncFile);
        assertNotNull(parent);
        assertEquals(new File("\\\\server\\share\\folder").getAbsoluteFile(),
                parent.getAbsoluteFile(),
                "UNC parent directory should be returned correctly");
    }
}