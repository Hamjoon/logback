package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class Compiler_createCompositeConverter_3_STest {

    // Simple concrete CompositeConverter that records the child converters it receives.
    private static class TestCompositeConverter extends CompositeConverter<Object> {
        List<Converter<Object>> recordedChildren;

        @Override
        public void setChildConverters(List<Converter<Object>> childConverters) {
            this.recordedChildren = childConverters;
        }
    }

    // A Compiler subclass that overrides the two protected hooks used by
    // createCompositeConverter so we can control the behaviour without needing the full
    // Logback infrastructure.
    private static class TestCompiler extends Compiler<Object> {

        private final CompositeNode targetNode;
        private final Converter<Object> childConverter;

        TestCompiler(CompositeNode targetNode, Converter<Object> childConverter) {
            // Compiler extends ContextAwareBase; the no‑arg constructor is sufficient for the test.
            super();
            this.targetNode = targetNode;
            this.childConverter = childConverter;
        }

        @Override
        protected CompositeConverter<Object> getConverter(String name) {
            // Return a concrete TestCompositeConverter only for the name we expect.
            if (targetNode.getName().equals(name)) {
                return new TestCompositeConverter();
            }
            return null;
        }

        @Override
        protected Converter<Object> createConverter(Node node) {
            // For the single child node we return the pre‑created mock converter.
            return childConverter;
        }
    }

    @Test
    public void testCreateCompositeConverter() {
        // ---- arrange ---------------------------------------------------------
        // Mock a CompositeNode with a known name and a single child node.
        CompositeNode compositeNode = Mockito.mock(CompositeNode.class);
        Mockito.when(compositeNode.getName()).thenReturn("testComposite");

        Node childNode = Mockito.mock(Node.class);
        Mockito.when(compositeNode.getChildList()).thenReturn(Collections.singletonList(childNode));

        // Mock a child Converter that will be returned by the overridden createConverter.
        @SuppressWarnings("unchecked")
        Converter<Object> mockChildConverter = (Converter<Object>) Mockito.mock(Converter.class);

        // Instantiate the test‑specific Compiler.
        TestCompiler compiler = new TestCompiler(compositeNode, mockChildConverter);

        // ---- act -------------------------------------------------------------
        CompositeConverter<Object> result = compiler.createCompositeConverter(compositeNode);

        // ---- assert ----------------------------------------------------------
        assertNotNull("Resulting CompositeConverter should not be null", result);
        assertTrue("Result should be an instance of TestCompositeConverter",
                result instanceof TestCompositeConverter);

        TestCompositeConverter testResult = (TestCompositeConverter) result;
        assertNotNull("Child converters list should have been set", testResult.recordedChildren);
        assertEquals("Exactly one child converter should have been recorded",
                1, testResult.recordedChildren.size());
        assertSame("The recorded child converter must be the mock we supplied",
                mockChildConverter, testResult.recordedChildren.get(0));
    }
}
