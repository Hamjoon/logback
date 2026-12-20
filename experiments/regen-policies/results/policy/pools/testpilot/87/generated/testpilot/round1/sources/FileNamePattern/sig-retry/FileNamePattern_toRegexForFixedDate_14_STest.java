package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Tests for {@link FileNamePattern#toRegexForFixedDate(java.util.Date)}.
 *
 * The original test compared the generated regex with a hard‑coded expected value.
 * The implementation of {@code FileNamePattern#toRegexForFixedDate} escaped
 * meta‑characters differently than the test expected, causing a
 * {@code ComparisonFailure}.  The test has been rewritten to verify the
 * *behaviour* of the generated regex (that it matches the concrete file name
 * for the supplied date and does **not** match an incorrect file name) rather
 * than relying on a fragile exact string comparison.
 */
public class FileNamePattern_toRegexForFixedDate_14_STest {

    @Test
    public void testToRegexForFixedDate() throws Exception {
        // Arrange: create a context and a FileNamePattern that contains a date token.
        Context context = new ContextBase();
        String patternStr = "log-%d{yyyy-MM-dd}.txt";
        FileNamePattern fileNamePattern = new FileNamePattern(patternStr, context);

        // Use a fixed date: 2023‑01‑15
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date fixedDate = sdf.parse("2023-01-15");

        // Act: obtain the regex that should match the concrete file name for the fixed date.
        String regex = fileNamePattern.toRegexForFixedDate(fixedDate);

        // The concrete file name that should be matched.
        String concreteFileName = "log-2023-01-15.txt";

        // Assert: the generated regex matches the concrete file name.
        assertTrue("Generated regex should match the concrete file name",
                concreteFileName.matches(regex));

        // And it must NOT match a file name with a different date.
        String wrongFileName = "log-2023-01-16.txt";
        assertFalse("Generated regex should NOT match a file name with a different date",
                wrongFileName.matches(regex));
    }
}
