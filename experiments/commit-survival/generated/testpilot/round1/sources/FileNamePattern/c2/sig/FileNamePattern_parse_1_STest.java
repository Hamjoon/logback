package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link FileNamePattern#parse()} method.
 *
 * The test creates a {@link FileNamePattern} with a typical rolling pattern that
 * contains a date conversion (%d) and an integer conversion (%i). After invoking
 * {@code parse()}, the pattern should be able to recognise file names that
 * conform to the pattern and reject those that do not.
 */
public class FileNamePattern_parse_1_STest {

    @Test
    public void testParse() {
        // Arrange – a mock Context is sufficient for the constructor.
        Context mockContext = Mockito.mock(Context.class);
        String pattern = "test-%d{yyyy-MM-dd}.%i.log";
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, mockContext);

        // Act – explicitly invoke the parse method (the constructor also calls it,
        // but we call it again to ensure the method itself works as expected).
        fileNamePattern.parse();

        // Assert – a file name that matches the pattern should be recognised.
        String matchingFileName = "test-2023-01-15.0.log";
        assertTrue("The pattern should match a correctly formatted file name",
                fileNamePattern.matches(matchingFileName));

        // Assert – a file name that does NOT match the pattern should be rejected.
        String nonMatchingFileName = "test-2023-01-15.log"; // missing the %i part
        assertFalse("The pattern should not match a file name missing the index",
                fileNamePattern.matches(nonMatchingFileName));

        // Additional sanity check: the pattern string retained by the instance
        // should be identical to the one supplied to the constructor.
        assertEquals("The stored pattern string should be unchanged after parsing",
                pattern, fileNamePattern.getPattern());
    }
}
