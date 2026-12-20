package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

public class FileFilterUtil_filesInFolderMatchingStemRegex_5_SDTest {

    @Test
    public void testFilesInFolderMatchingStemRegex() throws IOException {
        // create a temporary directory
        Path tempDir = Files.createTempDirectory("ffutil_test");
        File folder = tempDir.toFile();

        try {
            // create a mixture of files
            Files.createFile(tempDir.resolve("log-2021-01-01.txt"));
            Files.createFile(tempDir.resolve("log-2021-01-02.txt"));
            Files.createFile(tempDir.resolve("data-2021-01-01.txt"));
            Files.createFile(tempDir.resolve("log-2021-01-01.log"));
            Files.createFile(tempDir.resolve("README.md"));

            // invoke the method under test
            File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(folder, "log-.*\\.txt");

            // collect the names of the returned files
            Set<String> resultNames = Arrays.stream(result)
                                            .map(File::getName)
                                            .collect(Collectors.toSet());

            // expected matching files
            Set<String> expectedNames = new HashSet<>(Arrays.asList(
                    "log-2021-01-01.txt",
                    "log-2021-01-02.txt"
            ));

            // assertions
            assertEquals("Number of matched files is incorrect", expectedNames.size(), resultNames.size());
            assertEquals("Matched file names are incorrect", expectedNames, resultNames);
        } finally {
            // clean up the temporary directory recursively
            Files.walk(tempDir)
                 .sorted(Comparator.reverseOrder())
                 .map(Path::toFile)
                 .forEach(File::delete);
        }
    }
}
