package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.StringToObjectConverter;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.nio.charset.Charset;

/**
 * Tests for {@link StringToObjectConverter#convertArg(ContextAware, String, Class)}.
 */
public class StringToObjectConverter_convertArg_2_SBDTest {

    // Simple enum used for the enum conversion test
    private enum TestEnum {
        ONE, TWO, THREE
    }

    @Test
    public void testConvertArg() {
        // mock ContextAware – the converter only uses it for logging, not for logic
        ContextAware ca = Mockito.mock(ContextAware.class);

        // null value should return null irrespective of target type
        assertNull(StringToObjectConverter.convertArg(ca, null, String.class));

        // String conversion (trims whitespace)
        assertEquals("hello", StringToObjectConverter.convertArg(ca, "  hello  ", String.class));

        // Primitive numeric conversions
        assertEquals(Integer.valueOf(123), StringToObjectConverter.convertArg(ca, " 123 ", Integer.TYPE));
        assertEquals(Long.valueOf(123L), StringToObjectConverter.convertArg(ca, " 123 ", Long.TYPE));
        assertEquals(Float.valueOf(1.5f), StringToObjectConverter.convertArg(ca, " 1.5 ", Float.TYPE));
        assertEquals(Double.valueOf(2.71828), StringToObjectConverter.convertArg(ca, " 2.71828 ", Double.TYPE));

        // Boolean conversion (case‑insensitive)
        assertEquals(Boolean.TRUE, StringToObjectConverter.convertArg(ca, "TrUe", Boolean.TYPE));
        assertEquals(Boolean.FALSE, StringToObjectConverter.convertArg(ca, "FALSE", Boolean.TYPE));

        // Enum conversion (Enum.valueOf is case‑sensitive, so use the exact constant name)
        assertEquals(TestEnum.TWO, StringToObjectConverter.convertArg(ca, "TWO", TestEnum.class));

        // Conversion via static valueOf(String) method (e.g., BigInteger)
        assertEquals(new BigInteger("9876543210"),
                StringToObjectConverter.convertArg(ca, "9876543210", BigInteger.class));

        // Charset conversion
        assertEquals(Charset.forName("UTF-8"),
                StringToObjectConverter.convertArg(ca, "UTF-8", Charset.class));
    }
}
