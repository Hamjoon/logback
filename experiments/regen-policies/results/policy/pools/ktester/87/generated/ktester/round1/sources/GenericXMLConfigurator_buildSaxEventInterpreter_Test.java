package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedConstruction;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Context;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_buildSaxEventInterpreter_Test {

    // -------------------------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    RuleStore mockRuleStore;

    @Mock
    ElementPath mockElementPath;

    private TestConfigurator configurator;

    /**
     * Minimal concrete implementation that exposes the protected members
     * needed for the basic tests.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {

        private SaxEventInterpreter capturedImplicitRuleSupplierInterpreter;

        /**
         * Expose the protected {@code saxEventInterpreter} field for assertions.
         */
        SaxEventInterpreter getSaxEventInterpreter() {
            return this.saxEventInterpreter;
        }

        /**
         * Expose the interpreter passed to {@code setImplicitRuleSupplier}.
         */
        SaxEventInterpreter getImplicitRuleSupplierInterpreter() {
            return capturedImplicitRuleSupplierInterpreter;
        }

        /**
         * Public wrapper that delegates to the protected method under test.
         */
        void invokeBuildSaxEventInterpreter(List<SaxEvent> saxEvents) {
            super.buildSaxEventInterpreter(saxEvents);
        }

        /**
         * Helper to inject a mock interpreter via reflection (used in replacement test).
         */
        void setSaxEventInterpreterViaReflection(SaxEventInterpreter interpreter) throws Exception {
            java.lang.reflect.Field f = GenericXMLConfigurator.class.getDeclaredField("saxEventInterpreter");
            f.setAccessible(true);
            f.set(this, interpreter);
        }

        // -----------------------------------------------------------------
        // Abstract method implementations required for the test
        // -----------------------------------------------------------------
        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No rule/action associations are needed for these tests.
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // Capture the interpreter so the test can verify the call.
            this.capturedImplicitRuleSupplierInterpreter = interpreter;
        }

        @Override
        protected ElementPath initialElementPath() {
            // Return a mock – the concrete value is irrelevant for the test.
            return mock(ElementPath.class);
        }

        @Override
        public RuleStore getRuleStore() {
            // Return a mock – the concrete behaviour is not exercised here.
            return mock(RuleStore.class);
        }
    }

    /**
     * Subclass that records invocations of the two hook methods and the
     * arguments supplied to the {@link SaxEventInterpreter} constructor.
     */
    private class CallbackRecordingConfigurator extends GenericXMLConfigurator {

        private int addElementSelectorCallCount = 0;

        private RuleStore addElementSelectorArgument;

        private int initialElementPathCallCount = 0;

        private ElementPath providedElementPath;

        private ElementPath elementPathUsedInInterpreter;

        private SaxEventInterpreter capturedImplicitRuleSupplierInterpreter;

        RuleStore getProvidedRuleStore() {
            return mockRuleStore;
        }

        ElementPath getProvidedElementPath() {
            return providedElementPath;
        }

        int getAddElementSelectorCallCount() {
            return addElementSelectorCallCount;
        }

        RuleStore getAddElementSelectorArgument() {
            return addElementSelectorArgument;
        }

        int getInitialElementPathCallCount() {
            return initialElementPathCallCount;
        }

        ElementPath getElementPathUsedInInterpreter() {
            return elementPathUsedInInterpreter;
        }

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            addElementSelectorCallCount++;
            addElementSelectorArgument = rs;
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            capturedImplicitRuleSupplierInterpreter = interpreter;
            try {
                java.lang.reflect.Field f = SaxEventInterpreter.class.getDeclaredField("elementPath");
                f.setAccessible(true);
                elementPathUsedInInterpreter = (ElementPath) f.get(interpreter);
            } catch (Exception e) {
                fail("Reflection failed while extracting elementPath from SaxEventInterpreter", e);
            }
        }

        @Override
        protected ElementPath initialElementPath() {
            initialElementPathCallCount++;
            providedElementPath = mock(ElementPath.class);
            return providedElementPath;
        }

        @Override
        public RuleStore getRuleStore() {
            return mockRuleStore;
        }

        public void invokeBuildSaxEventInterpreter(List<SaxEvent> saxEvents) {
            super.buildSaxEventInterpreter(saxEvents);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        configurator = new TestConfigurator();
        // ContextAwareBase provides setContext(...)
        configurator.setContext(mockContext);
    }

    // -------------------------------------------------------------------------
    private static Stream<List<SaxEvent>> saxEventLists() {
        List<SaxEvent> nonEmpty = new ArrayList<>();
        // dummy event
        nonEmpty.add(mock(SaxEvent.class));
        return Stream.of(new ArrayList<>(), nonEmpty);
    }

    // -------------------------------------------------------------------------
    @Test
    void buildSaxEventInterpreter_shouldCreateInterpreter_andSetContext_andCallImplicitRuleSupplier() {
        // GIVEN
        // empty list is sufficient for the test
        List<SaxEvent> saxEvents = new ArrayList<>();
        // WHEN
        configurator.invokeBuildSaxEventInterpreter(saxEvents);
        // THEN
        // 1. The interpreter field must be initialised
        SaxEventInterpreter interpreter = configurator.getSaxEventInterpreter();
        assertNotNull(interpreter, "SaxEventInterpreter should have been created");
        // 2. The interpreter stored by the configurator must be the same instance passed to
        //    setImplicitRuleSupplier (captured by the test subclass)
        assertSame(interpreter, configurator.getImplicitRuleSupplierInterpreter(), "The interpreter passed to setImplicitRuleSupplier must be the same instance stored in the configurator");
        // 3. The interpreter's SaxEventInterpretationContext must have the configurator's context set
        assertEquals(mockContext, interpreter.getSaxEventInterpretationContext().getContext(), "The interpretation context should contain the configurator's Context");
    }

    // -------------------------------------------------------------------------
    @ParameterizedTest
    @MethodSource("saxEventLists")
    void buildSaxEventInterpreter_normalOperation(List<SaxEvent> saxEvents) {
        // WHEN
        configurator.invokeBuildSaxEventInterpreter(saxEvents);
        // THEN – interpreter is created
        SaxEventInterpreter interpreter = configurator.getSaxEventInterpreter();
        assertNotNull(interpreter, "SaxEventInterpreter should have been created");
        // THEN – the same instance is passed to the hook
        assertSame(interpreter, configurator.getImplicitRuleSupplierInterpreter(), "The interpreter passed to setImplicitRuleSupplier must be the same instance stored in the configurator");
        // THEN – the interpretation context contains the configurator's Context
        assertEquals(mockContext, interpreter.getSaxEventInterpretationContext().getContext(), "The interpretation context should contain the configurator's Context");
    }

    // -------------------------------------------------------------------------
    @Test
    void buildSaxEventInterpreter_nullSaxEvents_throwsNPE() {
        assertThrows(NullPointerException.class, () -> configurator.invokeBuildSaxEventInterpreter(null), "Passing null saxEvents should result in NullPointerException");
    }

    // -------------------------------------------------------------------------
    @Test
    void buildSaxEventInterpreter_nullRuleStore_throwsNPE() {
        GenericXMLConfigurator nullRuleStoreConfigurator = new GenericXMLConfigurator() {

            @Override
            protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            }

            @Override
            protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            }

            @Override
            protected ElementPath initialElementPath() {
                return mock(ElementPath.class);
            }

            @Override
            public RuleStore getRuleStore() {
                // deliberately return null
                return null;
            }
        };
        nullRuleStoreConfigurator.setContext(mockContext);
        List<SaxEvent> events = new ArrayList<>();
        assertThrows(NullPointerException.class, () -> nullRuleStoreConfigurator.buildSaxEventInterpreter(events), "A null RuleStore should cause NullPointerException when passed to SaxEventInterpreter");
    }

    // -------------------------------------------------------------------------
    @Test
    void buildSaxEventInterpreter_nullInitialElementPath_throwsNPE() {
        GenericXMLConfigurator nullPathConfigurator = new GenericXMLConfigurator() {

            @Override
            protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            }

            @Override
            protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            }

            @Override
            protected ElementPath initialElementPath() {
                // deliberately null
                return null;
            }

            @Override
            public RuleStore getRuleStore() {
                return mock(RuleStore.class);
            }
        };
        nullPathConfigurator.setContext(mockContext);
        List<SaxEvent> events = new ArrayList<>();
        assertThrows(NullPointerException.class, () -> nullPathConfigurator.buildSaxEventInterpreter(events), "A null ElementPath should cause NullPointerException when passed to SaxEventInterpreter");
    }

    // -------------------------------------------------------------------------
    @Test
    void buildSaxEventInterpreter_addElementSelectorAndActionAssociations_throws() {
        RuntimeException expected = new IllegalStateException("boom");
        GenericXMLConfigurator throwingConfigurator = new GenericXMLConfigurator() {

            @Override
            protected void addElementSelectorAndActionAssociations(RuleStore rs) {
                throw expected;
            }

            @Override
            protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            }

            @Override
            protected ElementPath initialElementPath() {
                return mock(ElementPath.class);
            }

            @Override
            public RuleStore getRuleStore() {
                return mock(RuleStore.class);
            }
        };
        throwingConfigurator.setContext(mockContext);
        List<SaxEvent> events = new ArrayList<>();
        IllegalStateException actual = assertThrows(IllegalStateException.class, () -> throwingConfigurator.buildSaxEventInterpreter(events));
        assertSame(expected, actual, "Exception from addElementSelectorAndActionAssociations must propagate unchanged");
    }

    // -------------------------------------------------------------------------
    @Test
    void buildSaxEventInterpreter_setImplicitRuleSupplier_throws() {
        RuntimeException expected = new IllegalArgumentException("bad arg");
        GenericXMLConfigurator throwingConfigurator = new GenericXMLConfigurator() {

            @Override
            protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            }

            @Override
            protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
                throw expected;
            }

            @Override
            protected ElementPath initialElementPath() {
                return mock(ElementPath.class);
            }

            @Override
            public RuleStore getRuleStore() {
                return mock(RuleStore.class);
            }
        };
        throwingConfigurator.setContext(mockContext);
        List<SaxEvent> events = new ArrayList<>();
        IllegalArgumentException actual = assertThrows(IllegalArgumentException.class, () -> throwingConfigurator.buildSaxEventInterpreter(events));
        assertSame(expected, actual, "Exception from setImplicitRuleSupplier must propagate unchanged");
    }

    // -------------------------------------------------------------------------
    @Test
    void buildSaxEventInterpreter_interpreterFieldReplaced() throws Exception {
        // Prepare a mock interpreter and inject it via reflection
        SaxEventInterpreter oldInterpreter = mock(SaxEventInterpreter.class);
        configurator.setSaxEventInterpreterViaReflection(oldInterpreter);
        // Verify the field really holds the mock before the call
        assertSame(oldInterpreter, configurator.getSaxEventInterpreter(), "Pre‑condition: field should contain the mock interpreter");
        // Invoke the method under test
        configurator.invokeBuildSaxEventInterpreter(new ArrayList<>());
        // The field must now refer to a *different* instance
        SaxEventInterpreter newInterpreter = configurator.getSaxEventInterpreter();
        assertNotNull(newInterpreter, "A new interpreter must have been created");
        assertNotSame(oldInterpreter, newInterpreter, "The old interpreter should be replaced");
    }

    // -------------------------------------------------------------------------
    @Test
    void buildSaxEventInterpreter_nullConfiguratorContext_propagatesNull() {
        // Create a configurator without setting a Context
        TestConfigurator noContextConfigurator = new TestConfigurator();
        // (do NOT call setContext)
        // No exception should be thrown
        assertDoesNotThrow(() -> noContextConfigurator.invokeBuildSaxEventInterpreter(new ArrayList<>()));
        // The created interpreter's interpretation context should hold null
        SaxEventInterpreter interpreter = noContextConfigurator.getSaxEventInterpreter();
        assertNotNull(interpreter, "Interpreter must still be created");
        assertNull(interpreter.getSaxEventInterpretationContext().getContext(), "InterpretationContext.context should be null when configurator.context is null");
    }

    // -------------------------------------------------------------------------
    @Test
    void buildSaxEventInterpreter_nullInterpretationContext_throwsNPE() {
        // Use Mockito's mockConstruction to replace the constructor of SaxEventInterpreter
        try (MockedConstruction<SaxEventInterpreter> mocked = mockConstruction(SaxEventInterpreter.class, (mock, context) -> {
            // The mock will return null for getSaxEventInterpretationContext()
            when(mock.getSaxEventInterpretationContext()).thenReturn(null);
        })) {
            // The configurator under test uses the real implementation for everything else
            TestConfigurator cfg = new TestConfigurator();
            // No exception until the method tries to call setContext on a null interpretation context
            NullPointerException npe = assertThrows(NullPointerException.class, () -> cfg.invokeBuildSaxEventInterpreter(new ArrayList<>()));
            assertEquals("Cannot invoke \"ch.qos.logback.core.joran.spi.SaxEventInterpretationContext.setContext(ch.qos.logback.core.spi.Context)\" because \"interpretationContext\" is null", npe.getMessage(), "Expected NPE due to null interpretation context");
        }
    }

    // -------------------------------------------------------------------------
    @Test
    void buildSaxEventInterpreter_callbacksInvokedOnce() {
        CallbackRecordingConfigurator cfg = new CallbackRecordingConfigurator();
        cfg.setContext(mockContext);
        List<SaxEvent> events = new ArrayList<>();
        events.add(mock(SaxEvent.class));
        cfg.invokeBuildSaxEventInterpreter(events);
        // addElementSelectorAndActionAssociations must have been called once with the mock RuleStore
        assertEquals(1, cfg.getAddElementSelectorCallCount(), "addElementSelectorAndActionAssociations should be invoked exactly once");
        assertSame(cfg.getProvidedRuleStore(), cfg.getAddElementSelectorArgument(), "The RuleStore passed to addElementSelectorAndActionAssociations must be the one returned by getRuleStore()");
        // initialElementPath must have been called once and the returned value used in the interpreter
        assertEquals(1, cfg.getInitialElementPathCallCount(), "initialElementPath should be invoked exactly once");
        assertSame(cfg.getProvidedElementPath(), cfg.getElementPathUsedInInterpreter(), "The ElementPath used by the interpreter must be the one returned by initialElementPath()");
    }
}
