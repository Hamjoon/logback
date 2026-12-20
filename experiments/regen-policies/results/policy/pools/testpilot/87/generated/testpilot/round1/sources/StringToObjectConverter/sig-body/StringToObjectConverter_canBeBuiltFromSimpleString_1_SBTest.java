package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.StringToObjectConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.Charset;
import java.util.Date;

/**
 * Tests for {@link StringToObjectConverter#canBeBuiltFromSimpleString(Class)}.
 */
public class StringToObjectConverter_canBeBuiltFromSimpleString_1_SBTest {

    // A simple class that follows the "valueOf(String)" convention.
    public static class ValueOfLike {
        public static ValueOfLike valueOf(String s) {
            return new ValueOfLike();
        }
    }

    // An enum for testing enum handling.
    public enum SampleEnum {
        ONE, TWO
    }

    @Test
    public void testCanBeBuiltFromSimpleString() {
        // Primitive types should be accepted.
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(int.class));
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(boolean.class));

        // java.lang classes should be accepted.
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(String.class));
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(Integer.class));

        // Classes that follow the valueOf(String) convention should be accepted.
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(ValueOfLike.class));

        // Enums should be accepted.
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(SampleEnum.class));

        // Charset should be accepted.
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(Charset.class));

        // A class that does NOT satisfy any of the above conditions should be rejected.
        assertFalse(StringToObjectConverter.canBeBuiltFromSimpleString(Date.class));
    }
}
