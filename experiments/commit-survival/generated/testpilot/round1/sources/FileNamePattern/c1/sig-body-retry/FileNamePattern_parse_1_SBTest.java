package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.LiteralConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;

/**
 * Tests the {@link FileNamePattern#parse()} method.
 *
 * The test verifies two things:
 * <ul>
 *   <li>Patterns that contain a right parenthesis are correctly escaped and parsed
 *       into a {@link LiteralConverter} whose literal matches the original pattern.</li>
 *   <li>Patterns that contain a conversion word (e.g. %d) are parsed into a non‑null
 *       head converter whose concrete class is one of the expected Logback converters.</li>
 * </ul>
 */
public class FileNamePattern_parse_1_SBTest {

    @Test
    public void testParse() throws Exception {
        // --------------------------------------------------------------------
        // 1. Simple literal pattern containing a right parenthesis.
        // --------------------------------------------------------------------
        Context context = new ContextBase();
        FileNamePattern literalPattern = new FileNamePattern("file).log", context);
        literalPattern.parse();

        // Access the private 'headTokenConverter' field via reflection.
        Field headField = FileNamePattern.class.getDeclaredField("headTokenConverter");
        headField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Converter<Object> headConverter = (Converter<Object>) headField.get(literalPattern);

        assertNotNull("headTokenConverter should not be null for a literal pattern", headConverter);
        assertTrue("headTokenConverter should be a LiteralConverter for a literal pattern",
                headConverter instanceof LiteralConverter);

        // The LiteralConverter class in some Logback versions does not expose a public getLiteral()
        // method. Retrieve the literal value via reflection instead.
        Field literalField = LiteralConverter.class.getDeclaredField("literal");
        literalField.setAccessible(true);
        String literal = (String) literalField.get(headConverter);
        assertEquals("file).log", literal);

        // --------------------------------------------------------------------
        // 2. Pattern containing a conversion word (%d) followed by a literal.
        // --------------------------------------------------------------------
        FileNamePattern datePattern = new FileNamePattern("%d{yyyy-MM-dd}.log", context);
        datePattern.parse();

        Converter<Object> headConverter2 = (Converter<Object>) headField.get(datePattern);
        assertNotNull("headTokenConverter should not be null for a pattern with conversion word", headConverter2);

        // The exact concrete class depends on Logback's internal implementation.
        // Accept either a DateConverter (direct) or a CompositeConverter that wraps it.
        String simpleName = headConverter2.getClass().getSimpleName();
        assertThat("headTokenConverter should be a date‑related converter",
                simpleName,
                Matchers.anyOf(
                        Matchers.equalTo("DateConverter"),
                        Matchers.equalTo("CompositeConverter"),
                        Matchers.equalTo("PatternLayoutBase$CompositeConverter") // fallback for inner class name
                ));
    }
}
