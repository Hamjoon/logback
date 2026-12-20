package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link FileNamePattern#getIntegerTokenConverter()}.
 *
 * The original test tried to reference the inner class
 * {@code FileNamePattern.IntegerTokenConverter} directly, but that class is
 * package‑private (or otherwise not visible to the test).  Instead we treat the
 * returned value as an {@code Object} and verify its runtime type via reflection.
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
        Object intConverter = patternWithInt.getIntegerTokenConverter();
        Object missingConverter = patternWithoutInt.getIntegerTokenConverter();

        // Assert: the integer token converter is found and is of the correct type
        assertNotNull("IntegerTokenConverter should be present when pattern contains %i", intConverter);
        // The concrete class name should contain "IntegerTokenConverter"
        assertThat(intConverter.getClass().getSimpleName(),
                Matchers.containsString("IntegerTokenConverter"));

        // Assert: no integer token converter is returned when pattern lacks %i
        assertNull("IntegerTokenConverter should be null when pattern does not contain %i", missingConverter);
    }
}
