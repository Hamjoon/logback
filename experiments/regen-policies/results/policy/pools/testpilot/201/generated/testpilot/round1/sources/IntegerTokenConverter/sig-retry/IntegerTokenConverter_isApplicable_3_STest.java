package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class IntegerTokenConverter_isApplicable_3_STest {

    @Test
    public void testIsApplicable() {
        IntegerTokenConverter converter = new IntegerTokenConverter();

        // null should not be applicable
        assertThat(converter.isApplicable(null), is(false));

        // Instances of integral Number types should be applicable
        assertThat(converter.isApplicable(Integer.valueOf(10)), is(true));
        assertThat(converter.isApplicable(Long.valueOf(10L)), is(true));
        assertThat(converter.isApplicable(Short.valueOf((short) 5)), is(true));
        assertThat(converter.isApplicable(Byte.valueOf((byte) 2)), is(true));

        // Non‑integral Number types are not applicable
        assertThat(converter.isApplicable(Double.valueOf(10.5)), is(false));
        assertThat(converter.isApplicable(Float.valueOf(3.14f)), is(false));

        // Numeric strings are not applicable (the converter only accepts Number instances)
        assertThat(converter.isApplicable("123"), is(false));
        assertThat(converter.isApplicable("-456"), is(false));
        assertThat(converter.isApplicable("0"), is(false));

        // Non‑numeric strings should not be applicable
        assertThat(converter.isApplicable("abc"), is(false));
        assertThat(converter.isApplicable("12a3"), is(false));
        assertThat(converter.isApplicable(""), is(false));

        // Objects of unrelated types should not be applicable
        assertThat(converter.isApplicable(new Object()), is(false));
        assertThat(converter.isApplicable(new java.util.Date()), is(false));
    }
}
