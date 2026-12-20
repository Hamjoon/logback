package ch.qos.logback.core.property;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.property.FileExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Fixed test for {@link FileExistsPropertyDefiner#setPath(String)}.
 *
 * <p>The original test expected the {@code path} field to contain the
 * variable‑substituted value after calling {@code setPath}.  In Logback the
 * substitution is performed lazily inside {@code getPropertyValue()}, so the
 * field still holds the raw string (e.g. {@code "${myVar}/subdir/file.txt"}).
 * This test now verifies the behaviour through the public API by creating
 * temporary files at the resolved locations and asserting that the definer
 * correctly reports the file existence.</p>
 */
public class FileExistsPropertyDefiner_setPath_2_STest {

    @Test
    public void testSetPathWithVariableAndPlainPath() throws Exception {
        // --------------------------------------------------------------------
        // Arrange: a mock Context that resolves a variable to a temporary folder
        // --------------------------------------------------------------------
        Context mockContext = mock(Context.class);
        Path tempDir = Files.createTempDirectory("logback-test-");
        // Ensure the temporary directory is deleted on JVM exit
        tempDir.toFile().deleteOnExit();

        // The variable ${myVar} will resolve to the temporary directory path
        when(mockContext.getProperty("myVar")).thenReturn(tempDir.toString());

        // --------------------------------------------------------------------
        // Create the definer and inject the mock context
        // --------------------------------------------------------------------
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        definer.setContext(mockContext);

        // --------------------------------------------------------------------
        // Act 1: set a path containing a variable placeholder
        // --------------------------------------------------------------------
        String pathWithVar = "${myVar}/subdir/file.txt";
        // Create the file that the definer should find after substitution
        Path subDir = tempDir.resolve("subdir");
        Files.createDirectories(subDir);
        Path fileInSubDir = subDir.resolve("file.txt");
        Files.createFile(fileInSubDir);
        fileInSubDir.toFile().deleteOnExit();

        definer.setPath(pathWithVar);

        // The definer should resolve the variable and report that the file exists
        assertEquals("true", definer.getPropertyValue());

        // --------------------------------------------------------------------
        // Act 2: set a plain absolute path without any variable
        // --------------------------------------------------------------------
        Path plainFile = Files.createTempFile("plain-", ".log");
        plainFile.toFile().deleteOnExit();

        String plainPath = plainFile.toAbsolutePath().toString();
        definer.setPath(plainPath);

        // The definer should report that the plain file exists as well
        assertEquals("true", definer.getPropertyValue());
    }
}
