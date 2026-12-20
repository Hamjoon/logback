package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.ConverterUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConverterUtil_findTail_2_STest {

    /**
     * Simple concrete implementation of the abstract {@link Converter} class.
     */
    private static class DummyConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return null; // not used in this test
        }
    }

    @Test
    public void testFindTail() {
        // 1. Verify that a null head returns null.
        assertNull("findTail(null) should return null", ConverterUtil.findTail(null));

        // 2. Build a chain of three converters: c1 -> c2 -> c3.
        DummyConverter c1 = new DummyConverter();
        DummyConverter c2 = new DummyConverter();
        DummyConverter c3 = new DummyConverter();

        c1.setNext(c2);
        c2.setNext(c3);
        // c3.next is null by default.

        // 3. The tail of the chain should be c3.
        Converter<Object> tail = ConverterUtil.findTail(c1);
        assertSame("The tail of the chain should be the last converter (c3)", c3, tail);
    }
}
