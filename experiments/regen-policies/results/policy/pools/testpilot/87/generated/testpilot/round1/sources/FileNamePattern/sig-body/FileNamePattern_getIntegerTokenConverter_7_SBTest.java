package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link FileNamePattern#getIntegerTokenConverter()}.
 */
public class FileNamePattern_getIntegerTokenConverter_7_SBTest {

    @Test
    public void testGetIntegerTokenConverter() {
        // Arrange: a context required by FileNamePattern
        Context context = new ContextBase();

        // Pattern that contains an integer token (%i)
        FileNamePattern patternWithInt = new FileNamePattern("%d{yyyy-MM-dd}.%i.log", context);
        // Pattern that does NOT contain an integer token
        FileNamePattern patternWithoutInt = new FileNamePattern("%d{yyyy-MM-dd}.log", context);

        // Act
        FileNamePattern.IntegerTokenConverter intConverter = patternWithInt.getIntegerTokenConverter();
        FileNamePattern.IntegerTokenConverter missingConverter = patternWithoutInt.getIntegerTokenConverter();

        // Assert: the integer token converter is found and is of the correct type
        assertNotNull("IntegerTokenConverter should be present when pattern contains %i", intConverter);
        assertThat(intConverter, Matchers.instanceOf(FileNamePattern.IntegerTokenConverter.class));

        // Assert: no integer token converter is returned when pattern lacks %i
        assertNull("IntegerTokenConverter should be null when pattern does not contain %i", missingConverter);
    }
}
