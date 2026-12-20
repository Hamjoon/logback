package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.charset.Charset;
import java.time.DayOfWeek;

import static org.junit.Assert.*;

public class StringToObjectConverter_convertArg_2_SBDTest {

    @Test
    public void testConvertArg() {
        // mock ContextAware – it is not used by the primitive branches
        ContextAware ca = Mockito.mock(ContextAware.class);

        // null value returns null irrespective of target type
        assertNull(StringToObjectConverter.convertArg(ca, null, String.class));

        // String trimming
        assertEquals("hello", StringToObjectConverter.convertArg(ca, "  hello  ", String.class));

        // Primitive numeric types
        assertEquals(Integer.valueOf(42), StringToObjectConverter.convertArg(ca, "42", int.class));
        assertEquals(Long.valueOf(123L), StringToObjectConverter.convertArg(ca, "123", long.class));
        assertEquals(Float.valueOf(1.5f), StringToObjectConverter.convertArg(ca, "1.5", float.class));
        assertEquals(Double.valueOf(2.5), StringToObjectConverter.convertArg(ca, "2.5", double.class));

        // Boolean conversion (case‑insensitive)
        assertEquals(Boolean.TRUE, StringToObjectConverter.convertArg(ca, "true", boolean.class));
        assertEquals(Boolean.FALSE, StringToObjectConverter.convertArg(ca, "FALSE", boolean.class));

        // Enum conversion
        assertEquals(DayOfWeek.MONDAY,
                StringToObjectConverter.convertArg(ca, "MONDAY", DayOfWeek.class));

        // Charset conversion (follows the “valueOf” convention for Charset)
        assertEquals(Charset.forName("UTF-8"),
                StringToObjectConverter.convertArg(ca, "UTF-8", Charset.class));

        // Unsupported type should yield null
        assertNull(StringToObjectConverter.convertArg(ca, "something", Object.class));
    }
}
