package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests the {@link FileNamePattern#parse()} method.
 *
 * The test verifies that after parsing a valid pattern the internal
 * {@code headTokenConverter} field is populated with a non‑null
 * {@link Converter} instance. It also checks that patterns containing a
 * right parenthesis – which the implementation escapes internally – are
 * handled correctly.
 */
public class FileNamePattern_parse_1_SBTest {

    @Test
    public void testParse() throws Exception {
        // Mock a Context – the real implementation only needs a non‑null reference.
        Context mockContext = Mockito.mock(Context.class);

        // --------------------------------------------------------------------
        // 1. Simple pattern without special characters that need escaping.
        // --------------------------------------------------------------------
        FileNamePattern simplePattern = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.log");
        simplePattern.setContext(mockContext);
        simplePattern.parse();

        // Access the private field that holds the compiled converter chain.
        Field headTokenField = FileNamePattern.class.getDeclaredField("headTokenConverter");
        headTokenField.setAccessible(true);
        Object simpleConverter = headTokenField.get(simplePattern);

        assertNotNull("headTokenConverter should be set for a valid simple pattern", simpleConverter);
        assertThat("headTokenConverter should be a Converter", simpleConverter, Matchers.instanceOf(Converter.class));

        // --------------------------------------------------------------------
        // 2. Pattern containing a right parenthesis – the parser must escape it.
        // --------------------------------------------------------------------
        FileNamePattern escapedPattern = new FileNamePattern("test)%i.log");
        escapedPattern.setContext(mockContext);
        escapedPattern.parse();

        Object escapedConverter = headTokenField.get(escapedPattern);

        assertNotNull("headTokenConverter should be set for a pattern containing ')'", escapedConverter);
        assertThat("headTokenConverter should be a Converter even after escaping ')'",
                escapedConverter, Matchers.instanceOf(Converter.class));
    }
}
