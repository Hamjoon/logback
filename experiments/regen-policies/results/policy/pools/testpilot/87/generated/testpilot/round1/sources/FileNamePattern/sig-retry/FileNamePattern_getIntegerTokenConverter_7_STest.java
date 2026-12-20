package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link FileNamePattern#getIntegerTokenConverter()}.
 */
public class FileNamePattern_getIntegerTokenConverter_7_STest {

    @Test
    public void testGetIntegerTokenConverter() {
        // Arrange: create a mock Context (required by FileNamePattern)
        Context mockContext = Mockito.mock(Context.class);

        // Pattern that contains an integer token (%i)
        FileNamePattern patternWithInt = new FileNamePattern("%d{yyyy-MM-dd}.%i.log", mockContext);
        // Pattern that does NOT contain an integer token
        FileNamePattern patternWithoutInt = new FileNamePattern("%d{yyyy-MM-dd}.log", mockContext);

        // Act
        Object converterWithInt = patternWithInt.getIntegerTokenConverter();
        Object converterWithoutInt = patternWithoutInt.getIntegerTokenConverter();

        // Assert: the converter is present for the pattern that contains %i
        assertNotNull("Expected a non‑null IntegerTokenConverter when pattern contains %i", converterWithInt);
        // The concrete class is a private inner class named IntegerTokenConverter.
        // We verify this by checking the simple class name.
        assertTrue("Returned converter should be the IntegerTokenConverter implementation",
                converterWithInt.getClass().getSimpleName().equals("IntegerTokenConverter"));

        // Assert: the converter is null for a pattern that lacks %i
        assertNull("Expected null IntegerTokenConverter when pattern does not contain %i", converterWithoutInt);
    }
}
