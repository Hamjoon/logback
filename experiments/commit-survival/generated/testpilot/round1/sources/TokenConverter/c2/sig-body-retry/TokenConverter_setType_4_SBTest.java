package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link TokenConverter#setType(int)}.
 */
public class TokenConverter_setType_4_SBTest {

    /**
     * Minimal concrete implementation of {@link TokenConverter} that satisfies all
     * abstract contracts. The implementation details are irrelevant for the purpose
     * of this test – we only need an instantiable object.
     */
    private static class DummyTokenConverter extends TokenConverter {

        DummyTokenConverter() {
            // TokenConverter requires an int argument in its constructor.
            super(0);
        }

        // ---------------------------------------------------------------------
        // LifeCycle methods (TokenConverter implements LifeCycle)
        // ---------------------------------------------------------------------
        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return false;
        }

        // ---------------------------------------------------------------------
        // TokenConverter specific abstract method(s)
        // ---------------------------------------------------------------------
        @Override
        public String convert(String input) {
            // no‑op conversion – just return the input unchanged.
            return input;
        }
    }

    @Test
    public void testSetType() throws Exception {
        // Use the concrete dummy implementation.
        TokenConverter converter = new DummyTokenConverter();

        // Verify that setType correctly writes the supplied value into the private 'type' field.
        int[] testValues = {0, 1, -5, Integer.MAX_VALUE};
        Field typeField = TokenConverter.class.getDeclaredField("type");
        typeField.setAccessible(true);

        for (int value : testValues) {
            converter.setType(value);
            int actual = (int) typeField.get(converter);
            assertEquals(
                "The internal 'type' field should be set to the value passed to setType()",
                value,
                actual
            );
        }
    }
}
