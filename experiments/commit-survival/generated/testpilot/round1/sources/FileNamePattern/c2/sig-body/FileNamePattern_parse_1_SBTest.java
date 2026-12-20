package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@link FileNamePattern#parse()} method.
 *
 * The test verifies that:
 * <ul>
 *   <li>the original pattern string is preserved after parsing (especially when it contains a right parenthesis),</li>
 *   <li>the internal {@code headTokenConverter} field is populated (i.e. not {@code null}) after a successful parse.</li>
 * </ul>
 */
public class FileNamePattern_parse_1_SBTest {

    @Test
    public void testParse() {
        // Arrange: a pattern that contains a right parenthesis which must be escaped internally.
        String originalPattern = "log-%d{yyyy-MM-dd}.%i.log)";

        // Logback's FileNamePattern expects a Context; use the simple ContextBase implementation.
        Context context = new ContextBase();

        // The constructor (String, Context) is the usual way to create a FileNamePattern.
        FileNamePattern fileNamePattern = new FileNamePattern(originalPattern, context);
        fileNamePattern.setContext(context);

        // Act: invoke the parse method directly.
        fileNamePattern.parse();

        // Assert 1: the pattern stored in the object must be exactly the one we supplied.
        assertEquals("The pattern should remain unchanged after parsing.", originalPattern, fileNamePattern.getPattern());

        // Assert 2: the internal headTokenConverter must have been created.
        try {
            Field headField = FileNamePattern.class.getDeclaredField("headTokenConverter");
            headField.setAccessible(true);
            Object headTokenConverter = headField.get(fileNamePattern);
            assertNotNull("headTokenConverter should be non‑null after successful parse.", headTokenConverter);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while accessing headTokenConverter: " + e.getMessage());
        }
    }
}
