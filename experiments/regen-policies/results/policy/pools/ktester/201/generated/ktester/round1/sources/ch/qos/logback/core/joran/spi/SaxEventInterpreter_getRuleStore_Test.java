package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import ch.qos.logback.core.joran.action.Action;
import java.util.Collections;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_getRuleStore_Test {

    // -------------------------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    RuleStore mockRuleStore;

    @Mock
    ElementPath mockElementPath;

    @Mock
    List<SaxEvent> mockSaxEvents;

    // -------------------------------------------------------------------------
    SaxEventInterpreter interpreter;

    /**
     * Minimal concrete implementation of {@link RuleStore} that allows us
     * to mutate its state after the interpreter has been constructed.
     */
//     static class TestRuleStore implements RuleStore {

        private final List<String> recorded = new ArrayList<>();

        /**
         * Simple mutator used in the “modification after construction” test.
         */
        void addRecord(String s) {
            recorded.add(s);
        }

        /**
         * Returns {@code true} if the given string has been added via {@link #addRecord(String)}.
         */
        boolean contains(String s) {
            return recorded.contains(s);
        }

        // -----------------------------------------------------------------
        // RuleStore contract – only the methods required by the current
        // version of Logback are implemented. The rest are no‑ops.
        // -----------------------------------------------------------------
//         @Override
//         public void addRule(String pattern, Action action) {
//             // no‑op
//         }

//         @Override
//         public void addInstanceRule(String pattern, Action action) {
//             // no‑op
//         }

//         @Override
//         public void addImplicitRule(String pattern, Action action) {
//             // no‑op
//         }

//         @Override
//         public Action getAction(String pattern) {
//             return null;
//         }

//         @Override
//         public List<String> getAllPatterns() {
//             return Collections.emptyList();
//         }

//         @Override
//         public void clear() {
//             // no‑op
//         }

        // The method required by the current RuleStore interface.
        @Override
        public void addPathPathMapping(String path, String pattern) {
            // no‑op
        }

        // Additional method introduced in newer versions of Logback.
        @Override
        public void addTransparentPathPart(String path) {
            // no‑op
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The constructor under test requires a Context, a RuleStore,
        // an initial ElementPath and a List<SaxEvent>. All of them are
        // provided as Mockito mocks.
        interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, mockElementPath, mockSaxEvents);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        interpreter = null;
    }

    /**
     * Verifies that {@link SaxEventInterpreter#getRuleStore()} returns the
     * exact {@link RuleStore} instance supplied to the constructor.
     */
    @Test
    void getRuleStore_returnsConstructorProvidedInstance() {
        // GIVEN
        RuleStore mockRuleStore = mock(RuleStore.class);
        interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, mockElementPath, mockSaxEvents);
        // WHEN
        RuleStore result = interpreter.getRuleStore();
        // THEN
        assertSame(mockRuleStore, result, "The RuleStore returned by getRuleStore() should be the same instance that was passed to the constructor.");
    }

    /**
     * Verifies that the accessor returns {@code null} when the interpreter is
     * constructed with a {@code null} RuleStore (the class permits this).
     */
    @Test
    void getRuleStore_returnsNullWhenConstructedWithNull() {
        // GIVEN
        interpreter = new SaxEventInterpreter(mockContext, null, mockElementPath, mockSaxEvents);
        // WHEN
        RuleStore result = interpreter.getRuleStore();
        // THEN
        assertNull(result, "When constructed with a null RuleStore, getRuleStore() should return null.");
    }

    /**
     * Calls {@code getRuleStore()} multiple times on the same interpreter
     * instance and asserts that each call returns the exact same reference.
     */
    @Test
    void getRuleStore_multipleCallsReturnSameReference() {
        // GIVEN
        RuleStore mockRuleStore = mock(RuleStore.class);
        interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, mockElementPath, mockSaxEvents);
        // WHEN
        RuleStore firstCall = interpreter.getRuleStore();
        RuleStore secondCall = interpreter.getRuleStore();
        RuleStore thirdCall = interpreter.getRuleStore();
        // THEN
        assertAll(() -> assertSame(mockRuleStore, firstCall, "First call should return the constructor‑provided instance."), () -> assertSame(firstCall, secondCall, "Second call should return the same reference as the first call."), () -> assertSame(secondCall, thirdCall, "Third call should return the same reference as previous calls."));
    }

    /**
     * Demonstrates that the interpreter holds a reference to the supplied
     * {@link RuleStore}. After constructing the interpreter we mutate the
     * concrete {@code TestRuleStore} and verify that the changes are visible
     * through the accessor.
     */
    @Test
    void getRuleStore_reflectsModificationsAfterConstruction() {
        // GIVEN
        TestRuleStore concreteStore = new TestRuleStore();
        interpreter = new SaxEventInterpreter(mockContext, concreteStore, mockElementPath, mockSaxEvents);
        // Mutate the RuleStore after the interpreter has been created.
        concreteStore.addRecord("dummy-rule");
        // WHEN
        RuleStore retrieved = interpreter.getRuleStore();
        // THEN
        assertSame(concreteStore, retrieved, "The interpreter should return the same concrete RuleStore instance.");
        // Cast back to the concrete type to inspect the mutation.
        assertTrue(((TestRuleStore) retrieved).contains("dummy-rule"), "Modifications performed on the RuleStore after construction must be visible via getRuleStore().");
    }

    /**
     * Uses a subclass of {@link RuleStore} to verify that polymorphic
     * behaviour is preserved – the accessor should return the exact subclass
     * instance that was supplied.
     */
    @Test
    void getRuleStore_returnsSubclassInstance() {
        // GIVEN
        TestRuleStore subclassInstance = new TestRuleStore();
        interpreter = new SaxEventInterpreter(mockContext, subclassInstance, mockElementPath, mockSaxEvents);
        // WHEN
        RuleStore result = interpreter.getRuleStore();
        // THEN
        assertSame(subclassInstance, result, "The returned RuleStore should be the same subclass instance that was injected.");
        assertTrue(result instanceof TestRuleStore, "The returned instance should be of type TestRuleStore, confirming polymorphic handling.");
    }
}