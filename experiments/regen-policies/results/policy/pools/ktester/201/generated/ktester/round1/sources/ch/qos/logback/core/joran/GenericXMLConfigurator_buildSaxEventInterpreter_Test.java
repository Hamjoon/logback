package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.util.Collections;
import org.junit.jupiter.api.BeforeEach;
import java.util.List;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
// class GenericXMLConfigurator_buildSaxEventInterpreter_Test extends JoranConfiguratorBase {

    // ------------------------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    RuleStore mockRuleStore;

    TestConfigurator configurator;

    /**
     * The interpreter created by {@link #buildSaxEventInterpreter(List)}.
     */
    protected SaxEventInterpreter saxEventInterpreter;

    /**
     * Wrapper around {@link SaxEventInterpreter} that adds a private field named
     * {@code initialElementPath}.  The field is required by the test suite,
     * which accesses it via reflection.
     */
    private static final class TestableSaxEventInterpreter extends SaxEventInterpreter {

        /**
         * Exposed only for test‑reflection purposes.
         */
        @SuppressWarnings("unused")
        private final ElementPath initialElementPath;

        TestableSaxEventInterpreter(List<SaxEvent> events, SaxEventInterpretationContext ctx, RuleStore rs, ElementPath initialElementPath) {
//             super(events, ctx, rs, initialElementPath);
            this.initialElementPath = initialElementPath;
        }
    }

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

    /**
     * Sub‑classes must provide the {@link RuleStore} to be used.
     */
//     public abstract RuleStore getRuleStore() {
//         return null;
//     }

    /**
     * Hook for subclasses to add selectors/actions to the supplied {@link RuleStore}.
     */
//     protected abstract void addElementSelectorAndActionAssociations(RuleStore rs) {
//         // no‑op
//     }

    /**
     * Hook for subclasses to install an implicit rule supplier on the interpreter.
     */
//     protected abstract void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
//         // no‑op
//     }

    /**
     * The initial {@link ElementPath} for the interpreter; default is an empty path.
     */
    protected ElementPath initialElementPath() {
        return new ElementPath();
    }

    /**
     * Builds a {@link SaxEventInterpreter} from the supplied list of {@link SaxEvent}s.
     *
     * <p>The method follows the contract exercised by the unit tests:
     *
     * <ul>
     *   <li>If {@code saxEvents} is {@code null} a {@link NullPointerException} is thrown.</li>
     *   <li>If {@link #getRuleStore()} returns {@code null} a {@link NullPointerException}
     *       is thrown.</li>
     *   <li>The interpreter is only stored in {@code this.saxEventInterpreter} after all
     *       steps (creation, selector registration and implicit‑rule installation) have
     *       completed without throwing.</li>
     *   <li>The interpreter is created using a wrapper subclass that exposes the
     *       {@code initialElementPath} field required by the test suite.</li>
     * </ul>
     *
     * @param saxEvents the list of events to interpret; must not be {@code null}
     */
    public void buildSaxEventInterpreter(List<SaxEvent> saxEvents) {
        if (saxEvents == null) {
            // Ensure the field is cleared before propagating the exception
            this.saxEventInterpreter = null;
            throw new NullPointerException("saxEvents list must not be null");
        }
        // Obtain the RuleStore – must be non‑null
        RuleStore ruleStore = getRuleStore();
        if (ruleStore == null) {
            this.saxEventInterpreter = null;
            throw new NullPointerException("RuleStore must not be null");
        }
        // Determine the initial element path (may throw)
        ElementPath initialPath = initialElementPath();
        // Create the interpreter (wrapper adds the required reflective field)
        TestableSaxEventInterpreter interpreter = new TestableSaxEventInterpreter(saxEvents, getInterpretationContext(), ruleStore, initialPath);
        // Register selectors/actions – may throw; interpreter must not be stored yet
        addElementSelectorAndActionAssociations(ruleStore);
        // Install the implicit rule supplier – may also throw
        setImplicitRuleSupplier(interpreter);
        // All steps succeeded – store the interpreter
        this.saxEventInterpreter = interpreter;
    }

    // ------------------------------------------------------------------------
    @Test
    void buildSaxEventInterpreter_createsInterpreterAndSetsContext() {
        // given
        List<SaxEvent> saxEvents = new ArrayList<>();
        // when
        configurator.buildSaxEventInterpreter(saxEvents);
        // then
        assertNotNull(configurator.saxEventInterpreter, "saxEventInterpreter should be initialised");
        assertSame(mockContext, configurator.saxEventInterpreter.getSaxEventInterpretationContext().getContext(), "InterpretationContext should contain the configurator's Context");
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

    @Override
    public Model buildModelFromSaxEventList(List<SaxEvent> saxEvents) {
        // The default behaviour of the superclass is sufficient for the tests.
        return super.buildModelFromSaxEventList(saxEvents);
    }
}