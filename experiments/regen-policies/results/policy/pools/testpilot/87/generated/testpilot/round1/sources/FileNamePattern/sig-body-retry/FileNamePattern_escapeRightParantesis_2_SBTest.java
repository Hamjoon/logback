package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Fixed test for {@code FileNamePattern.escapeRightParantesis(String)}.
 *
 * The original test failed because {@code FileNamePattern} requires a
 * {@code Context} argument in its constructor.  We now supply a
 * {@code ContextBase} instance and invoke the method with the actual pattern
 * string that needs escaping.
 */
public class FileNamePattern_escapeRightParantesis_2_SBTest {

    @Test
    public void testEscapeRightParantesis() throws Exception {
        // a minimal Context implementation required by the constructor
        ContextBase context = new ContextBase();

        // Create a FileNamePattern that contains a right parenthesis
        FileNamePattern fnp = new FileNamePattern("file(name).txt", context);

        // Access the (package‑private) method via reflection
        Method escapeMethod = FileNamePattern.class
                .getDeclaredMethod("escapeRightParantesis", String.class);
        escapeMethod.setAccessible(true);

        // Invoke the method with the pattern that actually needs escaping
        String escaped = (String) escapeMethod.invoke(fnp, "file(name).txt");

        // The right parenthesis should be escaped with a backslash.
        assertEquals("file(name)\\.txt", escaped);

        // Also verify that a pattern without a right parenthesis remains unchanged.
        FileNamePattern fnpNoParen = new FileNamePattern("filename.txt", context);
        String escapedNoParen = (String) escapeMethod.invoke(fnpNoParen, "filename.txt");
        assertEquals("filename.txt", escapedNoParen);
    }
}
