package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link ConverterUtil#startConverters(Converter)}.
 */
public class ConverterUtil_startConverters_1_SBTest {

    // a simple DynamicConverter that records when start() is called
    static class TestDynamicConverter extends DynamicConverter<String> {
        private final String name;
        private final List<String> log;

        TestDynamicConverter(String name, List<String> log) {
            this.name = name;
            this.log = log;
        }

        @Override
        public void start() {
            log.add(name);
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public String convert(String event) {
            return null;
        }
    }

    // a CompositeConverter that records when start() is called and allows a child to be set
    static class TestCompositeConverter extends CompositeConverter<String> {
        private final String name;
        private final List<String> log;

        TestCompositeConverter(String name, List<String> log) {
            this.name = name;
            this.log = log;
        }

        public void setChild(Converter<String> child) {
            this.childConverter = child; // protected field in CompositeConverter
        }

        @Override
        public void start() {
            log.add(name);
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public String convert(String event) {
            return null;
        }

        // CompositeConverter requires this abstract method to be implemented
        @Override
        protected String transform(String event, String in) {
            // For the purpose of the test we simply return the input unchanged
            return in;
        }
    }

    @Test
    public void testStartConverters() {
        // This list will capture the order in which start() is invoked
        List<String> startOrder = new ArrayList<>();

        // leaf dynamic converter (will be child of the composite)
        TestDynamicConverter leaf = new TestDynamicConverter("leaf", startOrder);

        // composite converter that has the leaf as its child
        TestCompositeConverter composite = new TestCompositeConverter("composite", startOrder);
        composite.setChild(leaf);

        // another dynamic converter that follows the composite in the chain
        TestDynamicConverter next = new TestDynamicConverter("next", startOrder);

        // link the converters: composite -> next
        composite.setNext(next);

        // invoke the method under test
        ConverterUtil.startConverters(composite);

        // Verify that every converter in the chain was started
        assertTrue("Leaf converter should have been started", startOrder.contains("leaf"));
        assertTrue("Composite converter should have been started", startOrder.contains("composite"));
        assertTrue("Next converter should have been started", startOrder.contains("next"));

        // Verify the exact order: leaf (child) first, then composite, then next
        List<String> expectedOrder = new ArrayList<>();
        expectedOrder.add("leaf");
        expectedOrder.add("composite");
        expectedOrder.add("next");
        assertEquals("Converters were not started in the expected order", expectedOrder, startOrder);
    }
}
