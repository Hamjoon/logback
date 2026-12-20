package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.StringToObjectConverter;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.nio.charset.Charset;

/**
 * Tests for {@link StringToObjectConverter#canBeBuiltFromSimpleString(Class)}.
 */
public class StringToObjectConverter_canBeBuiltFromSimpleString_1_SBTest {

    // A custom class that follows the "valueOf(String)" convention.
    public static class CustomWithValueOf {
        public static CustomWithValueOf valueOf(String s) {
            return new CustomWithValueOf();
        }
    }

    // A simple enum for testing.
    public enum SimpleEnum {
        ONE, TWO
    }

    @Test
    public void testCanBeBuiltFromSimpleString() {
        // Primitive types should be accepted.
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(int.class));
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(boolean.class));

        // Any class in java.lang package should be accepted.
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(Integer.class));
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(String.class));

        // Classes that follow the valueOf(String) convention should be accepted.
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(CustomWithValueOf.class));

        // Enums should be accepted.
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(SimpleEnum.class));

        // Charset (and its subclasses) should be accepted.
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(Charset.class));

        // Classes that do NOT meet any of the above criteria should be rejected.
        assertFalse(StringToObjectConverter.canBeBuiltFromSimpleString(java.util.Date.class));
        assertFalse(StringToObjectConverter.canBeBuiltFromSimpleString(java.util.ArrayList.class));
    }
}
