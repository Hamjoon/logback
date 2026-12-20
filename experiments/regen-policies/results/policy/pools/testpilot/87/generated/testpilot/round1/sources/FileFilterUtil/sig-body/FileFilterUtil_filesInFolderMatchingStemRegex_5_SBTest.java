package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class FileFilterUtil_filesInFolderMatchingStemRegex_5_SBTest {

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    @Test
    public void testFilesInFolderMatchingStemRegex() throws IOException {
        // 1. Normal directory with matching and non‑matching files
        File dir = tempFolder.newFolder("logs");
        File matching1 = new File(dir, "log-2021-01-01.txt");
        File matching2 = new File(dir, "log-2021-01-02.txt");
        File nonMatching = new File(dir, "readme.md");
        assertTrue(matching1.createNewFile());
        assertTrue(matching2.createNewFile());
        assertTrue(nonMatching.createNewFile());

        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(dir, "log-.*\\.txt");
        assertNotNull(result);
        assertEquals(2, result.length);
        List<String> names = Arrays.stream(result).map(File::getName).collect(Collectors.toList());
        assertThat(names, Matchers.containsInAnyOrder("log-2021-01-01.txt", "log-2021-01-02.txt"));

        // 2. Passing a regular file instead of a directory should yield an empty array
        File regularFile = tempFolder.newFile("regular.txt");
        File[] resultFromFile = FileFilterUtil.filesInFolderMatchingStemRegex(regularFile, ".*");
        assertNotNull(resultFromFile);
        assertEquals(0, resultFromFile.length);

        // 3. Passing null should also yield an empty array
        File[] resultFromNull = FileFilterUtil.filesInFolderMatchingStemRegex(null, ".*");
        assertNotNull(resultFromNull);
        assertEquals(0, resultFromNull.length);
    }
}
