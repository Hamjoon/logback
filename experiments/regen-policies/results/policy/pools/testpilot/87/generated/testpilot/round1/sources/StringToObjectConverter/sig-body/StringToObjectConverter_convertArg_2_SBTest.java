package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.StringToObjectConverter;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.nio.charset.Charset;

/**
 * Tests for {@link StringToObjectConverter#convertArg(ContextAware, String, Class)}.
 * The single test method exercises all conversion branches.
 */
public class StringToObjectConverter_convertArg_2_SBTest {

    // -------------------------------------------------------------------------
    // Helper types used in the test
    // -------------------------------------------------------------------------

    /** Simple enum for enum conversion tests. */
    enum SampleEnum {
        ONE, TWO
    }

    /** Class that follows the “valueOf” convention. */
    static class SampleValueOf {
        final String value;

        private SampleValueOf(String value) {
            this.value = value;
        }

        public static SampleValueOf valueOf(String s) {
            return new SampleValueOf(s);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof SampleValueOf)) return false;
            SampleValueOf that = (SampleValueOf) o;
            return value.equals(that.value);
        }

        @Override
        public int hashCode() {
            return value.hashCode();
        }

        @Override
        public String toString() {
            return "SampleValueOf{" + "value='" + value + '\'' + '}';
        }
    }

    // -------------------------------------------------------------------------
    // Test
    // -------------------------------------------------------------------------

    @Test
    public void testConvertArg() {
        // a mock ContextAware – the converter only uses it for error reporting,
        // which we do not trigger in this test.
        ContextAware ca = Mockito.mock(ContextAware.class);

        // 1. null value → null
        assertNull(StringToObjectConverter.convertArg(ca, null, String.class));

        // 2. String conversion (trims whitespace)
        assertEquals("hello", StringToObjectConverter.convertArg(ca, "  hello  ", String.class));

        // 3. Primitive numeric conversions
        assertEquals(Integer.valueOf(42),
                StringToObjectConverter.convertArg(ca, " 42 ", int.class));
        assertEquals(Long.valueOf(123456789L),
                StringToObjectConverter.convertArg(ca, "123456789", long.class));
        assertEquals(Float.valueOf(3.14f),
                StringToObjectConverter.convertArg(ca, "3.14", float.class));
        assertEquals(Double.valueOf(2.71828),
                StringToObjectConverter.convertArg(ca, " 2.71828 ", double.class));

        // 4. Boolean conversion (case‑insensitive)
        assertEquals(Boolean.TRUE,
                StringToObjectConverter.convertArg(ca, "TrUe", boolean.class));
        assertEquals(Boolean.FALSE,
                StringToObjectConverter.convertArg(ca, " false ", boolean.class));

        // 5. Enum conversion
        Object enumResult = StringToObjectConverter.convertArg(ca, "ONE", SampleEnum.class);
        assertTrue(enumResult instanceof SampleEnum);
        assertEquals(SampleEnum.ONE, enumResult);

        // 6. ValueOf conversion
        Object voResult = StringToObjectConverter.convertArg(ca, "myValue", SampleValueOf.class);
        assertTrue(voResult instanceof SampleValueOf);
        assertEquals(new SampleValueOf("myValue"), voResult);

        // 7. Charset conversion
        Object csResult = StringToObjectConverter.convertArg(ca, "UTF-8", Charset.class);
        assertTrue(csResult instanceof Charset);
        assertEquals(Charset.forName("UTF-8"), csResult);

        // 8. Unknown type – should return null
        assertNull(StringToObjectConverter.convertArg(ca, "anything", Object.class));

        // 9. Verify that the mock was never used for error logging (optional sanity check)
        Mockito.verifyNoInteractions(ca);
    }
}
