package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.joran.spi.*;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Constructor;
import org.xml.sax.Locator;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_buildSaxEventInterpreter_Test {

    @Mock
    Context mockContext;

    TestConfigurator configurator;

    /**
     * Concrete subclass used only for testing the protected method.
     */
    static class TestConfigurator extends GenericXMLConfigurator {

        // expose the protected fields for assertions (read‑only)
        SaxEventInterpreter getInterpreter() {
            return saxEventInterpreter;
        }

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No real rules needed for this test – method is verified via a spy.
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No‑op for the test.
        }

        @Override
        protected ElementPath initialElementPath() {
            // Return an empty path – sufficient for the interpreter construction.
            return new ElementPath();
        }

        // The following abstract method is not used by the method under test,
        // but must be present to make the class concrete.
        @Override
        protected void addDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry registry) {
            // No‑op.
        }

        @Override
        protected void addModelHandlerAssociations(DefaultProcessor defaultProcessor) {
            // No‑op.
        }
    }

    /* --------------------------------------------------------------------- */
    static class ThrowingAddElementConfigurator extends TestConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            throw new RuntimeException("simulated failure in addElementSelectorAndActionAssociations");
        }
    }

    /* --------------------------------------------------------------------- */
    static class ThrowingSetImplicitConfigurator extends TestConfigurator {

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            throw new RuntimeException("simulated failure in setImplicitRuleSupplier");
        }
    }

    /* --------------------------------------------------------------------- */
    static class CustomPathConfigurator extends TestConfigurator {

        private final ElementPath customPath = new ElementPath();

        CustomPathConfigurator() {
            // Populate the custom path with a dummy element name for verification.
            try {
                Field pathField = ElementPath.class.getDeclaredField("path");
                pathField.setAccessible(true);
                @SuppressWarnings("unchecked")
                List<String> pathList = (List<String>) pathField.get(customPath);
                pathList.add("custom");
            } catch (Exception e) {
                // ignore – this is only for test visibility.
            }
        }

        @Override
        protected ElementPath initialElementPath() {
            return customPath;
        }
    }

    /* --------------------------------------------------------------------- */
    static class NoContextConfigurator extends TestConfigurator {
        // Inherit everything; we simply do NOT call setContext().
    }

    /* --------------------------------------------------------------------- */
    static class NullPathConfigurator extends TestConfigurator {

        @Override
        protected ElementPath initialElementPath() {
            // deliberately break contract
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        configurator = spy(new TestConfigurator());
        // ContextAwareBase provides setContext(..)
        configurator.setContext(mockContext);
    }

    /* --------------------------------------------------------------------- */
    static Stream<Arguments> normalFlowProvider() {
        return Stream.of(Arguments.of(List.of(createSaxEvent("elem", "value", "body")), "non‑empty list"), Arguments.of(Collections.emptyList(), "empty list"));
    }

    /* --------------------------------------------------------------------- */
    private static SaxEvent createSaxEvent(String name, String value, String body) {
        try {
            Constructor<SaxEvent> ctor = SaxEvent.class.getDeclaredConstructor(String.class, String.class, String.class, Locator.class);
            ctor.setAccessible(true);
            return ctor.newInstance(name, value, body, null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void buildSaxEventInterpreter_initialisesInterpreter_and_setsContext() throws Exception {
        // GIVEN – an empty list of SaxEvent objects
        List<SaxEvent> saxEvents = new ArrayList<>();
        // WHEN – the method under test is invoked
        configurator.buildSaxEventInterpreter(saxEvents);
        // THEN – a SaxEventInterpreter must have been created
        SaxEventInterpreter interpreter = configurator.getInterpreter();
        assertNotNull(interpreter, "saxEventInterpreter should not be null after buildSaxEventInterpreter");
        // AND – the interpreter's internal interpretation context must hold the same Context
        SaxEventInterpretationContext ic = interpreter.getSaxEventInterpretationContext();
        assertNotNull(ic, "SaxEventInterpretationContext should be non‑null");
        assertEquals(mockContext, ic.getContext(), "Context should be propagated to the interpretation context");
        // AND – the abstract hook methods must have been called exactly once
        verify(configurator, times(1)).addElementSelectorAndActionAssociations(any(RuleStore.class));
        verify(configurator, times(1)).setImplicitRuleSupplier(same(interpreter));
    }

    @ParameterizedTest(name = "buildSaxEventInterpreter – normal flow with {1}")
    @MethodSource("normalFlowProvider")
    void buildSaxEventInterpreter_normalFlow(List<SaxEvent> saxEvents, String _desc) throws Exception {
        // WHEN
        configurator.buildSaxEventInterpreter(saxEvents);
        // THEN – interpreter created and context propagated
        SaxEventInterpreter interpreter = configurator.getInterpreter();
        assertNotNull(interpreter, "Interpreter must be instantiated");
        SaxEventInterpretationContext ic = interpreter.getSaxEventInterpretationContext();
        assertNotNull(ic, "InterpretationContext must be non‑null");
        assertEquals(mockContext, ic.getContext(), "Context must be propagated to the interpretation context");
        // AND – hook methods called exactly once
        verify(configurator, times(1)).addElementSelectorAndActionAssociations(any(RuleStore.class));
        verify(configurator, times(1)).setImplicitRuleSupplier(same(interpreter));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildSaxEventInterpreter_nullSaxEvents_throwsNPE() {
        assertThrows(NullPointerException.class, () -> configurator.buildSaxEventInterpreter(null), "Method should throw NPE when saxEvents is null");
    }

    @Test
    void buildSaxEventInterpreter_exceptionInAddElementSelector_propagates() {
        ThrowingAddElementConfigurator cfg = spy(new ThrowingAddElementConfigurator());
        cfg.setContext(mockContext);
        List<SaxEvent> events = List.of(createSaxEvent("elem", "value", "body"));
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> cfg.buildSaxEventInterpreter(events), "Exception from addElementSelectorAndActionAssociations must propagate");
        assertEquals("simulated failure in addElementSelectorAndActionAssociations", thrown.getMessage());
        // interpreter should never have been assigned
        assertNull(cfg.getInterpreter(), "Interpreter must remain null after failure");
    }

    @Test
    void buildSaxEventInterpreter_exceptionInSetImplicitRuleSupplier_propagates() {
        ThrowingSetImplicitConfigurator cfg = spy(new ThrowingSetImplicitConfigurator());
        cfg.setContext(mockContext);
        List<SaxEvent> events = List.of(createSaxEvent("elem", "value", "body"));
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> cfg.buildSaxEventInterpreter(events), "Exception from setImplicitRuleSupplier must propagate");
        assertEquals("simulated failure in setImplicitRuleSupplier", thrown.getMessage());
        // The interpreter should have been created before the exception was thrown.
        SaxEventInterpreter interpreter = cfg.getInterpreter();
        assertNotNull(interpreter, "Interpreter must be assigned before the exception");
    }

    @Test
    void buildSaxEventInterpreter_usesInitialElementPath() throws Exception {
        CustomPathConfigurator cfg = spy(new CustomPathConfigurator());
        cfg.setContext(mockContext);
        List<SaxEvent> events = List.of(createSaxEvent("elem", "value", "body"));
        cfg.buildSaxEventInterpreter(events);
        SaxEventInterpreter interpreter = cfg.getInterpreter();
        assertNotNull(interpreter, "Interpreter must be created");
        // The interpreter stores the ElementPath inside its SaxEventInterpretationContext.
        SaxEventInterpretationContext ic = interpreter.getSaxEventInterpretationContext();
        assertNotNull(ic, "InterpretationContext must be non‑null");
        // Use reflection because the getter is not part of the public API.
        Field epField = SaxEventInterpretationContext.class.getDeclaredField("elementPath");
        epField.setAccessible(true);
        ElementPath usedPath = (ElementPath) epField.get(ic);
        assertNotNull(usedPath, "ElementPath must be set in the interpretation context");
        // Verify that the used path equals the custom one (by reference equality).
        assertSame(cfg.initialElementPath(), usedPath, "The interpreter must use the ElementPath returned by initialElementPath()");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildSaxEventInterpreter_multipleInvocations_replaceInterpreter() {
        List<SaxEvent> first = List.of(createSaxEvent("elem", "value", "body"));
        List<SaxEvent> second = List.of(createSaxEvent("elem", "value", "body"), createSaxEvent("elem2", "value2", "body2"));
        configurator.buildSaxEventInterpreter(first);
        SaxEventInterpreter firstInterpreter = configurator.getInterpreter();
        assertNotNull(firstInterpreter, "First interpreter must be created");
        configurator.buildSaxEventInterpreter(second);
        SaxEventInterpreter secondInterpreter = configurator.getInterpreter();
        assertNotNull(secondInterpreter, "Second interpreter must be created");
        assertNotSame(firstInterpreter, secondInterpreter, "Second call must replace the interpreter instance");
    }

    @Test
    void buildSaxEventInterpreter_nullContext_throwsNPE() {
        NoContextConfigurator cfg = spy(new NoContextConfigurator());
        // deliberately *not* calling cfg.setContext(...)
        List<SaxEvent> events = List.of(createSaxEvent("elem", "value", "body"));
        assertThrows(NullPointerException.class, () -> cfg.buildSaxEventInterpreter(events), "When Context is null, SimpleRuleStore constructor should NPE");
    }

    @Test
    void buildSaxEventInterpreter_nullInitialElementPath_throwsNPE() {
        NullPathConfigurator cfg = spy(new NullPathConfigurator());
        cfg.setContext(mockContext);
        List<SaxEvent> events = List.of(createSaxEvent("elem", "value", "body"));
        // The NPE should be thrown by the SaxEventInterpreter constructor.
        assertThrows(NullPointerException.class, () -> cfg.buildSaxEventInterpreter(events), "Null ElementPath must cause NPE");
        // Verify that the hook setImplicitRuleSupplier was never reached.
        verify(cfg, never()).setImplicitRuleSupplier(any());
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void buildSaxEventInterpreter_SimpleRuleStoreConstructorThrows_propagates() {
//         // Mockito‑inline can mock constructors via MockedConstruction.
//         try (MockedConstruction<SimpleRuleStore> mocked = mockConstruction(SimpleRuleStore.class, (mock, ctx) -> {
//             // Simulate a constructor failure by throwing when the configurator later
//             // calls addElementSelectorAndActionAssociations on the mocked store.
//             doThrow(new RuntimeException("constructor failure")).when(mock).addElementSelectorAndActionAssociations(any(RuleStore.class));
//         })) {
//             // The configurator will attempt to create a SimpleRuleStore; the mocked
//             // instance will throw when the configurator's hook tries to use it.
//             List<SaxEvent> events = List.of(new SaxEvent("elem", "value", "body", null));
//             RuntimeException thrown = assertThrows(RuntimeException.class, () -> configurator.buildSaxEventInterpreter(events), "Exception from SimpleRuleStore (or its usage) must propagate");
//             assertTrue(thrown.getMessage().contains("constructor failure"));
//             assertNull(configurator.getInterpreter(), "Interpreter must remain null after failure");
//         }
//     }
}