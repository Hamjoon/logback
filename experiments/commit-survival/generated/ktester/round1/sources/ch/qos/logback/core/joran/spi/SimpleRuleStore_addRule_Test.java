package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import org.junit.jupiter.api.*;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;

@ExtendWith(MockitoExtension.class)
class SimpleRuleStore_addRule_Test {

    private SimpleRuleStore ruleStore;

    /**
     * Minimal {@link Action} implementation used to verify that the correct
     * supplier is returned.
     */
    static class XAction extends Action {

//         @Override
//         public void begin(InterpretationContext ic, String name, Attributes attributes) {
//             // no‑op
//         }

//         @Override
//         public void end(InterpretationContext ic, String name) {
//             // no‑op
//         }

//         @Override
//         public void finish(InterpretationContext ic) {
//             // no‑op
//         }
    }

    /**
     * Another minimal {@link Action} implementation used for the duplicate‑rule
     * test to ensure a different supplier would be rejected.
     */
    static class YAction extends Action {

//         @Override
//         public void begin(InterpretationContext ic, String name, Attributes attributes) {
//             // no‑op
//         }

//         @Override
//         public void end(InterpretationContext ic, String name) {
//             // no‑op
//         }

//         @Override
//         public void finish(InterpretationContext ic) {
//             // no‑op
//         }
    }

    /**
     * A generic mock {@link Action} used for the additional test scenarios.
     */
    static class MockAction extends Action {

//         @Override
//         public void begin(InterpretationContext ic, String name, Attributes attributes) {
//             // no‑op
//         }

//         @Override
//         public void end(InterpretationContext ic, String name) {
//             // no‑op
//         }

//         @Override
//         public void finish(InterpretationContext ic) {
//             // no‑op
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh SimpleRuleStore instance.
        ruleStore = new SimpleRuleStore(new ContextBase());
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        ruleStore = null;
    }

    /**
     * Verify that a rule can be added and subsequently retrieved via {@code matchActions}.
     */
    @Test
    void addRule_successfulAddition() {
        // given
        ElementSelector selector = new ElementSelector("a/b");
        Supplier<Action> supplier = XAction::new;
        // when
        ruleStore.addRule(selector, supplier);
        // then
        Supplier<Action> retrieved = ruleStore.matchActions(new ElementPath("a/b"));
        assertNotNull(retrieved, "The supplier should be returned for a matching path");
        Action action = retrieved.get();
        assertTrue(action instanceof XAction, "Returned action should be an instance of XAction");
    }

    /**
     * Verify that adding a rule for an {@link ElementSelector} that already has an
     * associated supplier throws {@link IllegalStateException} with the correct message.
     */
    @Test
    void addRule_duplicateSelector_throwsException() {
        // given
        ElementSelector selector = new ElementSelector("a/b");
        ruleStore.addRule(selector, XAction::new);
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ruleStore.addRule(selector, YAction::new));
        // The message format is defined in SimpleRuleStore.addRule
        String expectedMessage = "[a][b] already has an associated action supplier";
        assertEquals(expectedMessage, ex.getMessage(), "Exception message should identify the selector that already has a rule");
    }

    /**
     * Insertion of a new rule when the selector is not yet present.
     * The internal {@code rules} map must contain the supplied entry after the call.
     */
    @Test
    void addRule_successfulInsertion_newSelector() {
        // given
        ElementSelector selector = new ElementSelector("/configuration");
        Supplier<Action> supplier = MockAction::new;
        // when
        ruleStore.addRule(selector, supplier);
        // then
        assertTrue(ruleStore.rules.containsKey(selector), "The rules map should contain the newly added selector");
        assertSame(supplier, ruleStore.rules.get(selector), "The stored supplier must be exactly the one that was provided");
    }

    /**
     * Adding a rule with a {@code null} {@link ElementSelector} should be accepted
     * because {@link java.util.HashMap} permits {@code null} keys.
     */
    @Test
    void addRule_nullElementSelector_storesNullKey() {
        // given
        ElementSelector nullSelector = null;
        Supplier<Action> supplier = MockAction::new;
        // when
        ruleStore.addRule(nullSelector, supplier);
        // then
        assertTrue(ruleStore.rules.containsKey(null), "The rules map should contain a null key after insertion");
        assertSame(supplier, ruleStore.rules.get(null), "The supplier associated with the null key must be the one provided");
    }

    /**
     * Adding a rule where the supplier is {@code null} should store the entry with a {@code null}
     * value – the method does not perform argument validation.
     */
    @Test
    void addRule_nullSupplier_storesNullValue() {
        // given
        ElementSelector selector = new ElementSelector("/logger");
        Supplier<Action> nullSupplier = null;
        // when
        ruleStore.addRule(selector, nullSupplier);
        // then
        assertTrue(ruleStore.rules.containsKey(selector), "The selector should be present in the map even if the supplier is null");
        assertNull(ruleStore.rules.get(selector), "The value associated with the selector must be null");
    }

    /**
     * Adding a second rule for a {@code null} selector should trigger a
     * {@link NullPointerException} because the duplicate‑branch attempts to call
     * {@code elementSelector.toString()} on a {@code null} reference.
     */
    @Test
    void addRule_duplicateNullSelectorThrowsNullPointerException() {
        // given: first insertion with a null selector
        ruleStore.addRule(null, MockAction::new);
        // when / then: second insertion with the same null selector
        NullPointerException npe = assertThrows(NullPointerException.class, () -> ruleStore.addRule(null, MockAction::new));
        // The exception message is not defined by the implementation; we only assert the type.
        assertNotNull(npe.getMessage(), "NPE should contain a message (typically from toString())");
    }
}