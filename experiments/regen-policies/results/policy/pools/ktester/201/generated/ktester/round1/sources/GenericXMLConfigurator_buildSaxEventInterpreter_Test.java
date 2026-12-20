package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.*;
import ch.qos.logback.core.Context;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_buildSaxEventInterpreter_Test {

    // ------------------------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    RuleStore mockRuleStore;

    TestConfigurator configurator;

    /**
     * Minimal concrete implementation of {@link GenericXMLConfigurator}
     * that records invocations of abstract hooks.
     */
    static class TestConfigurator extends GenericXMLConfigurator {

        private final RuleStore ruleStore;

        // capture data for assertions
        SaxEventInterpreter lastImplicitInterpreter = null;

        // <-- added for test visibility
        SaxEventInterpreter implicitInterpreter = null;

        int implicitCallsCount = 0;

        TestConfigurator(Context context, RuleStore ruleStore) {
            // protected field from ContextAwareBase
            this.context = context;
            this.ruleStore = ruleStore;
        }

        @Override
        public RuleStore getRuleStore() {
            return ruleStore;
        }

        @Override
        protected ElementPath initialElementPath() {
            // default empty path
            return new ElementPath();
        }

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No custom selectors/actions needed for most tests
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // Capture the interpreter and count calls for verification
            this.lastImplicitInterpreter = interpreter;
            // <-- make it visible to the test
            this.implicitInterpreter = interpreter;
            this.implicitCallsCount++;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh configurator for each test
        configurator = new TestConfigurator(mockContext, mockRuleStore);
    }

    // ------------------------------------------------------------------------
    @Test
    void buildSaxEventInterpreter_createsInterpreterAndSetsContext() {
        // given
        List<SaxEvent> saxEvents = new ArrayList<>();
        // when
        configurator.buildSaxEventInterpreter(saxEvents);
        // then
        // the interpreter must have been created
        assertNotNull(configurator.saxEventInterpreter, "saxEventInterpreter should be initialised");
        // the interpretation context inside the interpreter must have the same
        // Context that the configurator was created with
        assertSame(mockContext, configurator.saxEventInterpreter.getSaxEventInterpretationContext().getContext(), "InterpretationContext should contain the configurator's Context");
        // setImplicitRuleSupplier must have been called with the newly created interpreter
        assertSame(configurator.saxEventInterpreter, configurator.implicitInterpreter, "setImplicitRuleSupplier should receive the created interpreter");
    }

    // ------------------------------------------------------------------------
    @Test
    void buildSaxEventInterpreter_withEmptyList_behavesLikeNormalFlow() {
        // given
        List<SaxEvent> emptyList = Collections.emptyList();
        // when
        configurator.buildSaxEventInterpreter(emptyList);
        // then
        assertNotNull(configurator.saxEventInterpreter, "Interpreter must be created even for an empty list");
        assertSame(mockContext, configurator.saxEventInterpreter.getSaxEventInterpretationContext().getContext(), "InterpretationContext should contain the configurator's Context");
        assertEquals(1, configurator.implicitCallsCount, "Implicit rule supplier should be called once");
    }

    // ------------------------------------------------------------------------
    @Test
    void buildSaxEventInterpreter_withNullList_throwsNPE() {
        // given
        List<SaxEvent> nullList = null;
        // when / then
        assertThrows(NullPointerException.class, () -> configurator.buildSaxEventInterpreter(nullList), "Passing null should result in NullPointerException");
        assertNull(configurator.saxEventInterpreter, "No interpreter should be stored after failure");
    }

    // ------------------------------------------------------------------------
    @Test
    void buildSaxEventInterpreter_ruleStoreIsNull_throwsNPE() {
        // given a configurator that returns null from getRuleStore()
        TestConfigurator nullRuleStoreConfigurator = new TestConfigurator(mockContext, null) {

            @Override
            public RuleStore getRuleStore() {
                return null;
            }
        };
        List<SaxEvent> events = List.of(mock(SaxEvent.class));
        // when / then
        assertThrows(NullPointerException.class, () -> nullRuleStoreConfigurator.buildSaxEventInterpreter(events), "Null RuleStore should cause NullPointerException");
        assertNull(nullRuleStoreConfigurator.saxEventInterpreter, "Interpreter must not be stored when RuleStore is null");
    }

    // ------------------------------------------------------------------------
    @Test
    void buildSaxEventInterpreter_customInitialElementPath_isPropagated() throws Exception {
        // given a distinct ElementPath instance
        ElementPath customPath = mock(ElementPath.class);
        TestConfigurator customPathConfigurator = new TestConfigurator(mockContext, mockRuleStore) {

            @Override
            protected ElementPath initialElementPath() {
                return customPath;
            }
        };
        List<SaxEvent> events = List.of(mock(SaxEvent.class));
        // when
        customPathConfigurator.buildSaxEventInterpreter(events);
        // then
        assertNotNull(customPathConfigurator.saxEventInterpreter, "Interpreter should be created");
        // SaxEventInterpreter does not expose the initial path directly, so we use reflection
        var field = SaxEventInterpreter.class.getDeclaredField("initialElementPath");
        field.setAccessible(true);
        ElementPath usedPath = (ElementPath) field.get(customPathConfigurator.saxEventInterpreter);
        assertSame(customPath, usedPath, "Interpreter must be constructed with the custom ElementPath");
    }

    // ------------------------------------------------------------------------
    @Test
    void buildSaxEventInterpreter_addElementSelectorThrows_propagatesException() {
        // given a configurator whose addElementSelectorAndActionAssociations throws
        TestConfigurator throwingConfigurator = new TestConfigurator(mockContext, mockRuleStore) {

            @Override
            protected void addElementSelectorAndActionAssociations(RuleStore rs) {
                throw new RuntimeException("simulated failure");
            }
        };
        List<SaxEvent> events = List.of(mock(SaxEvent.class));
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> throwingConfigurator.buildSaxEventInterpreter(events));
        assertEquals("simulated failure", ex.getMessage());
        assertNull(throwingConfigurator.saxEventInterpreter, "Interpreter must not be stored after exception");
    }

    // ------------------------------------------------------------------------
    @Test
    void buildSaxEventInterpreter_initialElementPathThrows_propagatesException() {
        // given a configurator whose initialElementPath throws
        TestConfigurator throwingConfigurator = new TestConfigurator(mockContext, mockRuleStore) {

            @Override
            protected ElementPath initialElementPath() {
                throw new RuntimeException("initial path failure");
            }
        };
        List<SaxEvent> events = List.of(mock(SaxEvent.class));
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> throwingConfigurator.buildSaxEventInterpreter(events));
        assertEquals("initial path failure", ex.getMessage());
        assertNull(throwingConfigurator.saxEventInterpreter, "Interpreter must not be stored after exception");
    }

    // ------------------------------------------------------------------------
    @Test
    void buildSaxEventInterpreter_getRuleStoreThrows_propagatesException() {
        // given a configurator whose getRuleStore throws
        TestConfigurator throwingConfigurator = new TestConfigurator(mockContext, mockRuleStore) {

            @Override
            public RuleStore getRuleStore() {
                throw new RuntimeException("rule store failure");
            }
        };
        List<SaxEvent> events = List.of(mock(SaxEvent.class));
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> throwingConfigurator.buildSaxEventInterpreter(events));
        assertEquals("rule store failure", ex.getMessage());
        assertNull(throwingConfigurator.saxEventInterpreter, "Interpreter must not be stored after exception");
    }

    // ------------------------------------------------------------------------
    @Test
    void buildSaxEventInterpreter_multipleCalls_replaceInterpreterAndInvokeImplicitSupplier() {
        // given two different event lists
        List<SaxEvent> firstEvents = List.of(mock(SaxEvent.class));
        List<SaxEvent> secondEvents = List.of(mock(SaxEvent.class), mock(SaxEvent.class));
        // when first call
        configurator.buildSaxEventInterpreter(firstEvents);
        SaxEventInterpreter firstInterpreter = configurator.saxEventInterpreter;
        assertNotNull(firstInterpreter, "First interpreter must be created");
        assertEquals(1, configurator.implicitCallsCount, "Implicit supplier called once after first invocation");
        assertSame(firstInterpreter, configurator.lastImplicitInterpreter, "Captured interpreter should be the first one");
        // when second call
        configurator.buildSaxEventInterpreter(secondEvents);
        SaxEventInterpreter secondInterpreter = configurator.saxEventInterpreter;
        assertNotNull(secondInterpreter, "Second interpreter must be created");
        assertNotSame(firstInterpreter, secondInterpreter, "Second call should replace the interpreter instance");
        assertEquals(2, configurator.implicitCallsCount, "Implicit supplier should be called again for the second call");
        assertSame(secondInterpreter, configurator.lastImplicitInterpreter, "Captured interpreter should now be the second one");
    }

    // ------------------------------------------------------------------------
    @Test
    void buildSaxEventInterpreter_nullContext_interpreterReceivesNullContext() {
        // given a configurator with a null context field
        TestConfigurator nullContextConfigurator = new TestConfigurator(null, mockRuleStore);
        List<SaxEvent> events = List.of(mock(SaxEvent.class));
        // when
        nullContextConfigurator.buildSaxEventInterpreter(events);
        // then
        assertNotNull(nullContextConfigurator.saxEventInterpreter, "Interpreter must be created even when configurator's context is null");
        assertNull(nullContextConfigurator.saxEventInterpreter.getSaxEventInterpretationContext().getContext(), "InterpretationContext should contain null context");
        assertEquals(1, nullContextConfigurator.implicitCallsCount, "Implicit supplier must still be invoked");
    }
}
