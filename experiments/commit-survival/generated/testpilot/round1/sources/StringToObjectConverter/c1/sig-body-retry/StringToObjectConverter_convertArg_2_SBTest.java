package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.nio.charset.Charset;

import static org.junit.Assert.*;

public class StringToObjectConverter_convertArg_2_SBTest {

    // Simple enum for testing enum conversion – must be public so that reflection can access it
    public enum SampleEnum {
        FOO, BAR
    }

    @Test
    public void testConvertArg() {
        // mock ContextAware – not used by the conversion logic itself
        ContextAware ca = Mockito.mock(ContextAware.class);

        // 1. null value returns null
        assertNull(StringToObjectConverter.convertArg(ca, null, String.class));

        // 2. String conversion (trims whitespace)
        Object str = StringToObjectConverter.convertArg(ca, "  hello world  ", String.class);
        assertEquals("hello world", str);

        // 3. Primitive numeric conversions
        assertEquals(Integer.valueOf(42),
                StringToObjectConverter.convertArg(ca, " 42 ", int.class));
        assertEquals(Long.valueOf(123456789L),
                StringToObjectConverter.convertArg(ca, "123456789", long.class));
        assertEquals(Float.valueOf(3.14f),
                StringToObjectConverter.convertArg(ca, "3.14", float.class));
        assertEquals(Double.valueOf(2.71828),
                StringToObjectConverter.convertArg(ca, "2.71828", double.class));

        // 4. Boolean conversion (case‑insensitive)
        assertEquals(Boolean.TRUE,
                StringToObjectConverter.convertArg(ca, "TrUe", boolean.class));
        assertEquals(Boolean.FALSE,
                StringToObjectConverter.convertArg(ca, "FALSE", boolean.class));

        // 5. Enum conversion
        Object enumVal = StringToObjectConverter.convertArg(ca, "BAR", SampleEnum.class);
        assertTrue(enumVal instanceof SampleEnum);
        assertEquals(SampleEnum.BAR, enumVal);

        // 6. Conversion via static valueOf(String) method (BigInteger)
        Object bigInt = StringToObjectConverter.convertArg(ca, "12345678901234567890", BigInteger.class);
        assertTrue(bigInt instanceof BigInteger);
        assertEquals(new BigInteger("12345678901234567890"), bigInt);

        // 7. Charset conversion
        Object charset = StringToObjectConverter.convertArg(ca, "UTF-8", Charset.class);
        assertTrue(charset instanceof Charset);
        assertEquals(Charset.forName("UTF-8"), charset);
    }
}
