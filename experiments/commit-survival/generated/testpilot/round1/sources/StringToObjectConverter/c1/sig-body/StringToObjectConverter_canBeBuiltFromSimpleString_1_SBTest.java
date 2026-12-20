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

    // An enum type.
    public enum SampleEnum {
        ONE, TWO
    }

    @Test
    public void testCanBeBuiltFromSimpleString() {
        // primitive types – should be true
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(int.class));
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(boolean.class));

        // java.lang classes – should be true
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(String.class));
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(Integer.class));

        // classes that follow the valueOf(String) convention – should be true
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(ValueOfLike.class));

        // enum types – should be true
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(SampleEnum.class));

        // Charset – should be true
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(Charset.class));

        // a class that does NOT satisfy any of the above – should be false
        assertFalse(StringToObjectConverter.canBeBuiltFromSimpleString(Date.class));
    }
}
