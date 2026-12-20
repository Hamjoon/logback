package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Method;

/**
 * Tests for {@link FileNamePattern#escapeRightParantesis(String)}.
 */
public class FileNamePattern_escapeRightParantesis_2_SBTest {

    @Test
    public void testEscapeRightParantesis() throws Exception {
        // Arrange: create a FileNamePattern instance (the pattern itself is irrelevant for this test)
        Context context = Mockito.mock(Context.class);
        FileNamePattern fileNamePattern = new FileNamePattern("irrelevantPattern", context);

        // Use reflection to access the (non‑public) method
        Method escapeMethod = FileNamePattern.class.getDeclaredMethod("escapeRightParantesis", String.class);
        escapeMethod.setAccessible(true);

        // Act & Assert: a string containing a right parenthesis should be escaped
        String inputWithParen = "myfile).log";
        String expectedEscaped = "myfile\\).log";
        String actualEscaped = (String) escapeMethod.invoke(fileNamePattern, inputWithParen);
        assertEquals("Right parenthesis should be escaped with a backslash", expectedEscaped, actualEscaped);

        // Act & Assert: a string without a right parenthesis should remain unchanged
        String inputWithoutParen = "myfile.log";
        String actualUnchanged = (String) escapeMethod.invoke(fileNamePattern, inputWithoutParen);
        assertEquals("String without right parenthesis should be unchanged", inputWithoutParen, actualUnchanged);
    }
}
