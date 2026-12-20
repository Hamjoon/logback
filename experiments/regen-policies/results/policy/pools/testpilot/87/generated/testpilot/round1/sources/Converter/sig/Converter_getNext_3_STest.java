package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converter#getNext()}.
 */
public class Converter_getNext_3_STest {

    @Test
    public void testGetNext() {
        // Create a minimal concrete Converter instance.
        Converter<Object> converter = new Converter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // not relevant for this test
            }
        };

        // By default the next converter should be null.
        assertNull("Initial next converter must be null", converter.getNext());

        // Create a mock Converter to act as the next element in the chain.
        @SuppressWarnings("unchecked")
        Converter<Object> nextMock = Mockito.mock(Converter.class);

        // Link the mock as the next converter.
        converter.setNext(nextMock);

        // Verify that getNext returns the exact instance we set.
        assertSame("getNext should return the converter set via setNext", nextMock, converter.getNext());
    }
}
