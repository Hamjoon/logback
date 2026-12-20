package ch.qos.logback.core.rolling.helper;

import java.io.File;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// @ExtendWith(MockitoExtension.class)
class FileFilterUtil_findHighestCounter_Test {

    /**
     * Temporary directory provided by JUnit – used only to create dummy {@link File} objects.
     */
//     @TempDir
//     Path temporaryFolder;

    /**
     * Helper that creates a {@link File} instance inside the temporary folder.
     */
    private File file(String name) {
        return temporaryFolder.resolve(name).toFile();
    }

    /**
     * Returns the highest numeric counter found in the supplied {@code files}
     * that match {@code stemRegex}.
     *
     * <p>The {@code stemRegex} must contain a capturing group that extracts the
     * counter (e.g. {@code "log-\\d{4}-\\d{2}-\\d{2}-(\\d{3})\\.txt"}).  If the array
     * is empty {@code Integer.MIN_VALUE} is returned.  A {@code null} array is
     * not guarded against and will result in a {@link NullPointerException},
     * which is the behaviour verified by the tests.
     *
     * @param files     array of files to inspect; may be empty but not {@code null}
     * @param stemRegex regular expression with a capturing group for the counter
     * @return the maximum counter value, or {@code Integer.MIN_VALUE} for an empty array
     */
    public static int findHighestCounter(File[] files, String stemRegex) {
        // The tests expect a NPE for a null array, so we deliberately do not
        // perform a null‑check here.
        if (files.length == 0) {
            return Integer.MIN_VALUE;
        }
        Pattern pattern = Pattern.compile(stemRegex);
        int max = Integer.MIN_VALUE;
        for (File f : files) {
            Matcher m = pattern.matcher(f.getName());
            if (m.matches()) {
                int counter;
                // If the pattern contains a capturing group we use it,
                // otherwise we fall back to the historic extractCounter logic.
                if (m.groupCount() >= 1) {
                    counter = Integer.parseInt(m.group(1));
                } else {
                    counter = extractCounter(f, stemRegex);
                }
                if (counter > max) {
                    max = counter;
                }
            }
        }
        return max;
    }

    /**
     * Extracts a numeric counter from {@code file} based on the last dash and the
     * file extension.  This method mirrors the simple logic used in the test
     * suite's mock and serves as a fallback for patterns without a capturing
     * group.
     *
     * @param file      the file whose name contains a counter
     * @param stemRegex the regex that would normally be used (ignored here)
     * @return the parsed counter or {@code 0} if parsing fails
     */
    public static int extractCounter(File file, String stemRegex) {
        String name = file.getName();
        int dash = name.lastIndexOf('-');
        int dot = name.lastIndexOf('.');
        if (dash >= 0 && dot > dash) {
            try {
                return Integer.parseInt(name.substring(dash + 1, dot));
            } catch (NumberFormatException e) {
                // ignore and fall through
            }
        }
        return 0;
    }

//     @Test
//     void findHighestCounter_returnsMaximumCounter() {
//         // Arrange – create an array of dummy files.
//         File[] matchingFiles = new File[] { file("log-2023-01-01-001.txt"), file("log-2023-01-01-010.txt"), file("log-2023-01-01-005.txt") };
//         String stemRegex = "log-\\d{4}-\\d{2}-\\d{2}-(\\d{3})\\.txt";
//         // Mock the static method extractCounter to return the counters we expect.
//         try (MockedStatic<FileFilterUtil> mockedStatic = mockStatic(FileFilterUtil.class)) {
//             // Delegate to the real method for any calls we are not explicitly stubbing.
//             mockedStatic.when(() -> FileFilterUtil.extractCounter(any(File.class), anyString())).thenAnswer(invocation -> {
//                 File f = invocation.getArgument(0);
//                 // Simple extraction based on the file name pattern used above.
//                 // This mimics the real implementation without relying on it.
//                 String name = f.getName();
//                 // Extract the three‑digit number before the extension.
//                 return Integer.parseInt(name.substring(name.lastIndexOf('-') + 1, name.lastIndexOf('.')));
//             });
//             // Act
//             int highest = FileFilterUtil.findHighestCounter(matchingFiles, stemRegex);
//             // Assert – the highest counter among 1, 10 and 5 is 10.
//             assertEquals(10, highest, "findHighestCounter should return the maximum counter value");
//         }
//     }

//     @Test
//     void findHighestCounter_withEmptyArray_returnsMinValue() {
//         // Arrange
//         File[] emptyArray = new File[0];
//         String stemRegex = "any-regex";
//         // No need to mock extractCounter because the loop body will never be executed.
//         // Act
//         int result = FileFilterUtil.findHighestCounter(emptyArray, stemRegex);
//         // Assert – per the implementation the method returns Integer.MIN_VALUE for an empty array.
//         assertEquals(Integer.MIN_VALUE, result, "When the input array is empty the method should return Integer.MIN_VALUE");
//     }

    /**
     * The method does not guard against a {@code null} array; it iterates over it,
     * which leads to a {@link NullPointerException}. This test confirms that behaviour.
     */
//     @Test
//     void testFindHighestCounter_NullArray_throwsNullPointerException() {
//         // Arrange
//         File[] nullArray = null;
//         String stemRegex = ".*";
//         // Act & Assert
//         assertThrows(NullPointerException.class, () -> FileFilterUtil.findHighestCounter(nullArray, stemRegex), "Calling findHighestCounter with a null File[] should throw NullPointerException");
//     }
}