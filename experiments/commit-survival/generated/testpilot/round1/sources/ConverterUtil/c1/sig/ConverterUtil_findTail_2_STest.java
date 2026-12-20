package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.ConverterUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConverterUtil_findTail_2_STest {

    // Simple concrete implementation of the abstract Converter class for testing.
    private static class TestConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return null; // conversion logic is irrelevant for findTail
        }
    }

    @Test
    public void testFindTail() {
        // Build a chain: head -> middle -> tail
        TestConverter head = new TestConverter();
        TestConverter middle = new TestConverter();
        TestConverter tail = new TestConverter();

        head.setNext(middle);
        middle.setNext(tail);

        // Verify that findTail returns the last element in the chain
        Converter<Object> foundTail = ConverterUtil.findTail(head);
        assertSame("findTail should return the tail of a multi‑node chain", tail, foundTail);

        // Verify that a single‑node chain returns the node itself
        TestConverter solo = new TestConverter();
        Converter<Object> soloTail = ConverterUtil.findTail(solo);
        assertSame("findTail should return the head when it has no next", solo, soloTail);
    }
}
