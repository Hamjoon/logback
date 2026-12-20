package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class Compiler_createCompositeConverter_3_STest {

    // Simple concrete CompositeConverter that records the child converters it receives.
    private static class TestCompositeConverter extends CompositeConverter<Object> {
        List<Converter<Object>> recordedChildren;

        @Override
        public void setChildConverters(List<Converter<Object>> childConverters) {
            this.recordedChildren = childConverters;
        }

        // CompositeConverter is abstract – we need to implement the transform method.
        @Override
        protected String transform(Object event, String in) {
            // For the purpose of this test the transformation is irrelevant.
            return in;
        }
    }

    // A Compiler subclass that overrides the two protected hooks used by
    // createCompositeConverter so we can control the behaviour without needing the full
    // Logback infrastructure.
    private static class TestCompiler extends Compiler<Object> {

        private final String expectedName;
        private final Converter<Object> childConverter;

        TestCompiler(String expectedName, Converter<Object> childConverter) {
            // The real Compiler constructor expects a Node and a map of DynamicConverters.
            // For the test we can safely pass null and an empty map.
            super(null, Collections.emptyMap());
            this.expectedName = expectedName;
            this.childConverter = childConverter;
        }

        @Override
        protected CompositeConverter<Object> getConverter(String name) {
            // Return a concrete TestCompositeConverter only for the name we expect.
            if (expectedName.equals(name)) {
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
        // Build a real CompositeNode with a known name and a single child node.
        CompositeNode compositeNode = new CompositeNode();
        compositeNode.setName("testComposite");

        Node childNode = Mockito.mock(Node.class);
        compositeNode.addChild(childNode);

        // Mock a child Converter that will be returned by the overridden createConverter.
        @SuppressWarnings("unchecked")
        Converter<Object> mockChildConverter = (Converter<Object>) Mockito.mock(Converter.class);

        // Instantiate the test‑specific Compiler.
        TestCompiler compiler = new TestCompiler("testComposite", mockChildConverter);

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
