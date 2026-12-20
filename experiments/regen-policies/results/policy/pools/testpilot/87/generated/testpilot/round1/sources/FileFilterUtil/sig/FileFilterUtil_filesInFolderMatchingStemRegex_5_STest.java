package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

/**
 * Tests for {@link FileFilterUtil#filesInFolderMatchingStemRegex(File, String)}.
 */
public class FileFilterUtil_filesInFolderMatchingStemRegex_5_STest {

    @Test
    public void testFilesInFolderMatchingStemRegex() throws IOException {
        // ----- arrange -------------------------------------------------------
        // create a temporary directory
        Path tempDir = Files.createTempDirectory("ffutil-test-");
        // create a mixture of files
        String[] fileNames = {
                "log-2021-01-01.txt",
                "log-2021-01-02.txt",
                "data-2021-01-01.txt",
                "log-2021-01-01.log"
        };
        for (String name : fileNames) {
            Files.createFile(tempDir.resolve(name));
        }

        // ----- act -----------------------------------------------------------
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(
                tempDir.toFile(),
                "log-.*\\.txt"   // regex that should match only the first two files
        );

        // ----- assert --------------------------------------------------------
        // we expect exactly the two .txt log files
        File[] expected = {
                tempDir.resolve("log-2021-01-01.txt").toFile(),
                tempDir.resolve("log-2021-01-02.txt").toFile()
        };
        // order is not guaranteed, so use arrayContainingInAnyOrder
        assertThat("Number of matched files", result.length, Matchers.is(2));
        assertThat("Matched files", result,
                Matchers.arrayContainingInAnyOrder(expected));

        // ----- cleanup -------------------------------------------------------
        // delete the temporary files and directory
        for (File f : tempDir.toFile().listFiles()) {
            f.delete();
        }
        tempDir.toFile().delete();
    }
}
