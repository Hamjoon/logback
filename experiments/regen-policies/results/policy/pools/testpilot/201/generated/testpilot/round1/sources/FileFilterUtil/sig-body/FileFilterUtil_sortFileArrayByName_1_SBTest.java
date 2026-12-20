package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Tests for {@link FileFilterUtil#sortFileArrayByName(File[])}.
 */
public class FileFilterUtil_sortFileArrayByName_1_SBTest {

    @Test
    public void testSortFileArrayByName() {
        // Arrange: create an unsorted array of File objects (the files need not exist on disk)
        File fileB = new File("b.txt");
        File fileA = new File("a.txt");
        File fileC = new File("c.txt");
        File[] unsorted = new File[] { fileB, fileA, fileC };

        // Act: invoke the method under test
        FileFilterUtil.sortFileArrayByName(unsorted);

        // Assert: the array should now be sorted alphabetically by file name
        List<String> sortedNames = java.util.Arrays.stream(unsorted)
                                                   .map(File::getName)
                                                   .collect(Collectors.toList());

        assertThat("Files should be sorted alphabetically by name",
                sortedNames,
                Matchers.contains("a.txt", "b.txt", "c.txt"));
    }
}
