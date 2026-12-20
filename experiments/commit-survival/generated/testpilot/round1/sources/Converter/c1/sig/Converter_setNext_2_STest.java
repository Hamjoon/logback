package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Converter#setNext(Converter)}.
 */
public class Converter_setNext_2_STest {

    /**
     * A minimal concrete implementation of {@link Converter} used only for testing.
     */
    private static class DummyConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return null; // no conversion needed for the test
        }
    }

    @Test
    public void testSetNext() throws Exception {
        // create two dummy converters
        DummyConverter first = new DummyConverter();
        DummyConverter second = new DummyConverter();

        // set the next converter and verify via reflection that the private field was updated
        first.setNext(second);
        Field nextField = Converter.class.getDeclaredField("next");
        nextField.setAccessible(true);
        Object nextValue = nextField.get(first);
        assertSame("setNext should store the supplied converter", second, nextValue);

        // now set the next reference to null and verify that the field is cleared
        first.setNext(null);
        Object clearedValue = nextField.get(first);
        assertNull("setNext(null) should clear the stored reference", clearedValue);
    }
}
