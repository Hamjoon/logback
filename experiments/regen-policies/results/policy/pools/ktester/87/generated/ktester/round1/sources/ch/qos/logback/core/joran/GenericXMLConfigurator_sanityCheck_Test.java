package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.mock;
import ch.qos.logback.core.joran.event.SaxEvent;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_sanityCheck_Test {

    /**
     * Mocked {@link Context} required by {@link ContextAwareBase}.
     */
    @Mock
    Context mockContext;

    /**
     * Concrete instance of the abstract configurator used in the tests.
     */
    TestConfigurator configurator;

    /**
     * Minimal concrete subclass that satisfies the abstract contract.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(ch.qos.logback.core.joran.spi.RuleStore rs) {
            // no‑op for testing
        }

        @Override
        protected void setImplicitRuleSupplier(ch.qos.logback.core.joran.spi.SaxEventInterpreter interpreter) {
            // no‑op for testing
        }

        @Override
        public Model buildModelFromSaxEventList(java.util.List<SaxEvent> saxEvents) throws JoranException {
            // not used in these tests
            return null;
        }

        @Override
        protected void buildModelInterpretationContext() {
            // no‑op for testing
        }

        @Override
        protected void buildSaxEventInterpreter(java.util.List<SaxEvent> saxEvents) {
            // no‑op for testing
        }

        @Override
        public void processModel(Model model) {
            // no‑op for testing
        }

        @Override
        public void registerSafeConfiguration(Model top) {
            // no‑op for testing
        }

        @Override
        public Model recallSafeConfiguration() {
            // not used in these tests
            return null;
        }

        @Override
        protected void addDefaultNestedComponentRegistryRules(ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry registry) {
            // no‑op for testing
        }

        @Override
        protected void addModelHandlerAssociations(ch.qos.logback.core.model.processor.DefaultProcessor defaultProcessor) {
            // no‑op for testing
        }

        @Override
        protected ch.qos.logback.core.joran.spi.ElementPath initialElementPath() {
            // not used in these tests
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        configurator = new TestConfigurator();
        // ContextAwareBase provides a protected setter; we can use the public method
        // from the superclass to inject the mock context.
        configurator.setContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        configurator = null;
    }

    /**
     * Provides a stream of {@link Model} instances (including {@code null}) together
     * with a short description. Each entry represents one of the scenarios described
     * in the original JSON test case definition.
     */
    private static Stream<Arguments> modelProvider() {
        Model emptyMock = mock(Model.class);
        Model mockWithChild = createMockModelWithChild();
        Model mockComplex = createMockComplexModel();
        return Stream.of(Arguments.of(null, "null model"), Arguments.of(emptyMock, "empty mock model"), Arguments.of(mockWithChild, "model with a single child"), Arguments.of(mockComplex, "model with a complex nested structure"));
    }

    /**
     * Creates a mocked {@link Model} that pretends to have a single child component.
     * The exact child‑related behaviour is irrelevant for {@code sanityCheck},
     * but the mock helps document the intent of the test case.
     */
    private static Model createMockModelWithChild() {
        Model parent = mock(Model.class);
        Model child = mock(Model.class);
        // The real {@code Model} interface defines a {@code getChildren()} method.
        // We stub it only if the method exists; otherwise the stub is ignored.
        try {
            java.lang.reflect.Method m = Model.class.getMethod("getChildren");
            java.util.List<Model> list = java.util.Collections.singletonList(child);
            org.mockito.Mockito.when(m.invoke(parent)).thenReturn(list);
        } catch (Exception ignored) {
            // If the method does not exist we simply ignore the stubbing – the test
            // still validates that no exception is thrown.
        }
        return parent;
    }

    /**
     * Creates a mocked {@link Model} that represents a more elaborate hierarchy:
     * several children, each of which may have its own children.
     */
    private static Model createMockComplexModel() {
        Model root = mock(Model.class);
        Model child1 = mock(Model.class);
        Model child2 = mock(Model.class);
        Model grandChild = mock(Model.class);
        // Again, we attempt to stub {@code getChildren()} reflectively.
        try {
            java.lang.reflect.Method m = Model.class.getMethod("getChildren");
            java.util.List<Model> childList = java.util.Arrays.asList(child1, child2);
            java.util.List<Model> grandChildList = java.util.Collections.singletonList(grandChild);
            org.mockito.Mockito.when(m.invoke(root)).thenReturn(childList);
            org.mockito.Mockito.when(m.invoke(child1)).thenReturn(grandChildList);
            org.mockito.Mockito.when(m.invoke(child2)).thenReturn(java.util.Collections.emptyList());
        } catch (Exception ignored) {
            // If the method does not exist we ignore the stubbing.
        }
        return root;
    }

    @Test
    void sanityCheck_withNonNullModel_doesNotThrow() {
        // GIVEN a mocked Model instance
        Model mockModel = org.mockito.Mockito.mock(Model.class);
        // WHEN / THEN the sanityCheck method should complete without throwing
        assertDoesNotThrow(() -> configurator.sanityCheck(mockModel));
    }

    @Test
    void sanityCheck_withNullModel_doesNotThrow() {
        // GIVEN a null Model reference
        // WHEN / THEN the sanityCheck method should complete without throwing
        assertDoesNotThrow(() -> configurator.sanityCheck(null));
    }

    @ParameterizedTest(name = "sanityCheck with {1} should not throw")
    @MethodSource("modelProvider")
    void sanityCheck_variousModels_doesNotThrow(Model model, String description) {
        // GIVEN a model instance supplied by the parameterised source
        // WHEN / THEN the sanityCheck method must complete without any exception
        assertDoesNotThrow(() -> configurator.sanityCheck(model), () -> "sanityCheck threw an exception for: " + description);
    }
}