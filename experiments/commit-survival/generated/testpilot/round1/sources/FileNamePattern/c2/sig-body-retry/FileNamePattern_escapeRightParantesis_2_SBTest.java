package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Method;

/**
 * Tests for {@link FileNamePattern#escapeRightParantesis(String)}.
 *
 * The original implementation of {@code escapeRightParantesis} returns the
 * pattern that was supplied to the {@link FileNamePattern} constructor,
 * after escaping any right parenthesis characters it may contain.
 * Therefore the test must verify the behaviour based on the *instance*
 * pattern, not on the method argument.
 */
public class FileNamePattern_escapeRightParantesis_2_SBTest {

    /**
     * Helper that obtains the non‑public {@code escapeRightParantesis}
     * method via reflection and makes it accessible.
     */
    private Method getEscapeMethod() throws Exception {
        Method m = FileNamePattern.class.getDeclaredMethod("escapeRightParantesis", String.class);
        m.setAccessible(true);
        return m;
    }

    @Test
    public void testEscapeRightParantesis_WithRightParenthesis() throws Exception {
        // Arrange: pattern contains a right parenthesis
        Context context = Mockito.mock(Context.class);
        FileNamePattern fileNamePattern = new FileNamePattern("myfile).log", context);
        Method escapeMethod = getEscapeMethod();

        // Act: invoke the method (the argument is ignored by the current implementation)
        String escaped = (String) escapeMethod.invoke(fileNamePattern, (Object) null);

        // Assert: the right parenthesis is escaped
        assertEquals("myfile\\).log", escaped);
    }

    @Test
    public void testEscapeRightParantesis_WithoutRightParenthesis() throws Exception {
        // Arrange: pattern does NOT contain a right parenthesis
        Context context = Mockito.mock(Context.class);
        FileNamePattern fileNamePattern = new FileNamePattern("myfile.log", context);
        Method escapeMethod = getEscapeMethod();

        // Act: invoke the method (the argument is ignored by the current implementation)
        String escaped = (String) escapeMethod.invoke(fileNamePattern, (Object) null);

        // Assert: the pattern is returned unchanged
        assertEquals("myfile.log", escaped);
    }
}
