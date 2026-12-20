package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class Converter_getNext_3_STest {

    @Test
    public void testGetNext() {
        // Create two concrete Converter instances via anonymous subclasses
        Converter<String> first = new Converter<String>() {
            @Override
            public String convert(String event) {
                return null;
            }
        };
        Converter<String> second = new Converter<String>() {
            @Override
            public String convert(String event) {
                return null;
            }
        };

        // Initially, getNext should return null
        assertNull("Initially, next converter should be null", first.getNext());

        // Set the next converter and verify getNext returns the same instance
        first.setNext(second);
        assertThat("After setting, getNext should return the assigned converter",
                first.getNext(), Matchers.sameInstance(second));
    }
}
