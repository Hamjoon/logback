package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import java.io.File;
import java.lang.reflect.Field;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.Files;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Modifier;

@ExtendWith(MockitoExtension.class)
class FileTestUtil_makeTestOutputDir_Test {

    // temporary directories supplied by JUnit
    @TempDir
    static Path tempRoot;

    // original constant values – saved so we can restore them after the tests
    private static String originalTargetDir;

    private static String originalOutputDirPrefix;

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // keep the original values (they are static final, but we can read them)
        originalTargetDir = CoreTestConstants.TARGET_DIR;
        originalOutputDirPrefix = CoreTestConstants.OUTPUT_DIR_PREFIX;
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // each test gets its own sub‑directory under the shared tempRoot
        Path testTarget = tempRoot.resolve("target");
        Path testOutput = tempRoot.resolve("test-output");
        // create the target directory – the method under test expects it to exist
        Files.createDirectories(testTarget);
        // inject the temporary paths into CoreTestConstants via reflection
        setStaticFinalField(CoreTestConstants.class, "TARGET_DIR", testTarget.toString());
        setStaticFinalField(CoreTestConstants.class, "OUTPUT_DIR_PREFIX", testOutput.toString());
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // restore the original constant values so that other test classes are not affected
        setStaticFinalField(CoreTestConstants.class, "TARGET_DIR", originalTargetDir);
        setStaticFinalField(CoreTestConstants.class, "OUTPUT_DIR_PREFIX", originalOutputDirPrefix);
    }

    // -----------------------------------------------------------------------
    private static void setStaticFinalField(Class<?> clazz, String fieldName, String newValue) throws Exception {
        Field field = clazz.getDeclaredField(fieldName);
        field.setAccessible(true);
        // Try the classic "modifiers" hack first (works on JDK <= 11)
        try {
            Field modifiersField = Field.class.getDeclaredField("modifiers");
            modifiersField.setAccessible(true);
            modifiersField.setInt(field, field.getModifiers() & ~Modifier.FINAL);
            field.set(null, newValue);
            return;
        } catch (NoSuchFieldException ignored) {
            // JDK 12+ – fall back to Unsafe
        }
        // Fallback using Unsafe
        try {
            // Obtain the Unsafe instance
            java.lang.reflect.Method getUnsafe = sun.misc.Unsafe.class.getDeclaredMethod("getUnsafe");
            getUnsafe.setAccessible(true);
            sun.misc.Unsafe unsafe = (sun.misc.Unsafe) getUnsafe.invoke(null);
            // Compute the static field base and offset
            Object staticBase = unsafe.staticFieldBase(field);
            long offset = unsafe.staticFieldOffset(field);
            // Write the new reference value directly
            unsafe.putObject(staticBase, offset, newValue);
        } catch (Throwable t) {
            // If everything fails, re‑throw as an IllegalStateException to make the test
            // failure clearer.
            throw new IllegalStateException("Unable to modify static final field " + fieldName, t);
        }
    }

    @Test
    void shouldCreateTestOutputDirWhenTargetExists() {
        // given: the target directory exists (created in @BeforeEach) and the output dir does NOT exist
        // when
        FileTestUtil.makeTestOutputDir();
        // then
        File outputDir = new File(CoreTestConstants.OUTPUT_DIR_PREFIX);
        assertTrue(outputDir.exists(), "Output directory should have been created");
        assertTrue(outputDir.isDirectory(), "Output path should be a directory");
    }

    @Test
    void shouldNotFailWhenOutputDirAlreadyExists() {
        // given: create the output directory beforehand
        File existingOutput = new File(CoreTestConstants.OUTPUT_DIR_PREFIX);
        assertTrue(existingOutput.mkdir(), "Setup: could not create pre‑existing output dir");
        // when – should simply return without throwing
        assertDoesNotThrow(FileTestUtil::makeTestOutputDir);
    }

    @Test
    void shouldThrowWhenTargetDoesNotExist() throws Exception {
        // given: point TARGET_DIR to a non‑existent location
        Path nonExisting = tempRoot.resolve("does-not-exist");
        setStaticFinalField(CoreTestConstants.class, "TARGET_DIR", nonExisting.toString());
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, FileTestUtil::makeTestOutputDir);
        assertTrue(ex.getMessage().contains(CoreTestConstants.TARGET_DIR), "Exception message should mention the missing target directory");
    }

    @Test
    void shouldThrowWhenTargetIsAFileNotDirectory() throws Exception {
        // given: replace the target directory with a regular file
        Path targetPath = Path.of(CoreTestConstants.TARGET_DIR);
        // remove the directory created in @BeforeEach
        Files.deleteIfExists(targetPath);
        // now it's a regular file
        Files.createFile(targetPath);
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, FileTestUtil::makeTestOutputDir);
        assertTrue(ex.getMessage().contains(CoreTestConstants.TARGET_DIR), "Exception message should mention that TARGET_DIR is not a directory");
    }

    @Test
    void shouldThrowWhenOutputDirCreationFails() throws Exception {
        // given:
        //   - target directory exists (handled by @BeforeEach)
        //   - the parent of the desired output directory is a regular file,
        //     causing mkdir() to return false.
        Path parentFile = tempRoot.resolve("parentFile");
        // parent is a file, not a directory
        Files.createFile(parentFile);
        Path failingOutput = parentFile.resolve("outputDir");
        setStaticFinalField(CoreTestConstants.class, "OUTPUT_DIR_PREFIX", failingOutput.toString());
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, FileTestUtil::makeTestOutputDir);
        assertTrue(ex.getMessage().contains("Failed to create"), "Exception message should indicate failure to create the output directory");
    }
}
