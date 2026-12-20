package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.ConverterUtil;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConverterUtil_findTail_2_STest {

    @Test
    public void testFindTail() {
        // Create three simple Converter instances
        Converter<String> c1 = new Converter<String>() {
            @Override
            public String convert(String event) {
                return null;
            }
        };
        Converter<String> c2 = new Converter<String>() {
            @Override
            public String convert(String event) {
                return null;
            }
        };
        Converter<String> c3 = new Converter<String>() {
            @Override
            public String convert(String event) {
                return null;
            }
        };

        // Link them: c1 -> c2 -> c3
        c1.setNext(c2);
        c2.setNext(c3);
        // c3 is the tail (its next is null by default)

        // Verify that findTail returns the last element of the chain
        assertSame("Tail from head should be c3", c3, ConverterUtil.findTail(c1));
        assertSame("Tail from middle should be c3", c3, ConverterUtil.findTail(c2));
        assertSame("Tail from tail should be itself", c3, ConverterUtil.findTail(c3));

        // Verify that a null head yields null
        assertNull("Tail of null head should be null", ConverterUtil.findTail(null));
    }
}
