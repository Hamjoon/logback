package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_getNext_3_SBTest {

    @Test
    public void testGetNext() {
        // Create two concrete Converter instances via anonymous subclasses
        Converter<Object> first = new Converter<Object>() {
            @Override
            public String convert(Object event) {
                // No conversion needed for this test
                return "";
            }
        };
        Converter<Object> second = new Converter<Object>() {
            @Override
            public String convert(Object event) {
                // No conversion needed for this test
                return "";
            }
        };

        // By default the next reference should be null
        assertNull("Initially, next should be null", first.getNext());

        // Set the next converter and verify the getter returns the same instance
        first.setNext(second);
        assertSame("getNext should return the converter set via setNext", second, first.getNext());
    }
}
