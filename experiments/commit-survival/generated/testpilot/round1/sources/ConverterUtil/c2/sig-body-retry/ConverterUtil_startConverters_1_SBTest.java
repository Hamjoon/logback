package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.InOrder;
import org.mockito.Mockito;

/**
 * Tests for {@link ConverterUtil#startConverters(Converter)}.
 */
public class ConverterUtil_startConverters_1_SBTest {

    // Simple concrete DynamicConverter for testing
    static class TestDynamicConverter extends DynamicConverter<String> {
        @Override
        public String convert(String event) {
            return null;
        }
    }

    // Simple concrete CompositeConverter for testing; the childConverter field is set via constructor
    static class TestCompositeConverter extends CompositeConverter<String> {
        TestCompositeConverter(Converter<String> child) {
            this.childConverter = child;
        }

        @Override
        public String convert(String event) {
            return null;
        }

        // CompositeConverter requires this abstract method to be implemented
        @Override
        protected String transform(String event, String in) {
            return null;
        }
    }

    @Test
    public void testStartConverters() {
        // Build a chain: composite (with a child dynamic) -> another dynamic (as next)
        TestDynamicConverter child = new TestDynamicConverter();
        TestDynamicConverter next = new TestDynamicConverter();
        TestCompositeConverter composite = new TestCompositeConverter(child);
        composite.setNext(next);

        // Spy on the instances to verify start() invocations
        TestDynamicConverter childSpy = Mockito.spy(child);
        TestDynamicConverter nextSpy = Mockito.spy(next);
        TestCompositeConverter compositeSpy = Mockito.spy(composite);

        // Replace the child reference inside the composite with the spy version
        compositeSpy.childConverter = childSpy;

        // Execute the method under test
        ConverterUtil.startConverters(compositeSpy);

        // Verify that start() was called on each converter in the correct order:
        // 1) child dynamic converter
        // 2) composite converter (after its child has been started)
        // 3) the next dynamic converter in the linked list
        InOrder inOrder = Mockito.inOrder(childSpy, compositeSpy, nextSpy);
        inOrder.verify(childSpy).start();
        inOrder.verify(compositeSpy).start();
        inOrder.verify(nextSpy).start();

        // Additionally, ensure that each start() was called exactly once
        Mockito.verify(childSpy, Mockito.times(1)).start();
        Mockito.verify(compositeSpy, Mockito.times(1)).start();
        Mockito.verify(nextSpy, Mockito.times(1)).start();
    }
}
