package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class FileNamePattern_escapeRightParantesis_2_SBTest {

    @Test
    public void testEscapeRightParantesis() throws Exception {
        // Create a FileNamePattern that contains a right parenthesis
        FileNamePattern fnp = new FileNamePattern("file(name).txt");

        // Access the method (it may be package‑private or private)
        Method escapeMethod = FileNamePattern.class.getDeclaredMethod("escapeRightParantesis", String.class);
        escapeMethod.setAccessible(true);

        // Invoke the method – the argument is ignored in the current implementation,
        // but we pass a non‑null value for completeness.
        String escaped = (String) escapeMethod.invoke(fnp, "ignored");

        // The right parenthesis should be escaped with a backslash.
        assertEquals("file(name)\\.txt", escaped);

        // Also verify that a pattern without a right parenthesis remains unchanged.
        FileNamePattern fnpNoParen = new FileNamePattern("filename.txt");
        String escapedNoParen = (String) escapeMethod.invoke(fnpNoParen, "ignored");
        assertEquals("filename.txt", escapedNoParen);
    }
}
