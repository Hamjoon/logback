package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import java.util.function.Supplier;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SimpleRuleStore_prefixMatch_Test {

    private SimpleRuleStore ruleStore;

    // -------------------------------------------------------------------------
    static class XAction extends Action {

        final int id;

        XAction() {
            this.id = 0;
        }

        XAction(int id) {
            this.id = id;
        }

//         @Override
//         public void begin(InterpretationContext ec, String name, org.xml.sax.Attributes attributes) {
//             // no‑op for test
//         }

//         @Override
//         public void end(InterpretationContext ec, String name) {
//             // no‑op for test
//         }

//         @Override
//         public void finish(InterpretationContext ec) {
//             // no‑op for test
//         }

        @Override
        public String toString() {
            return "XAction(" + id + ")";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // each test gets a fresh SimpleRuleStore with a fresh Context
        ruleStore = new SimpleRuleStore(new ContextBase());
    }

    /**
     * Verify that a selector ending with a Kleene star matches the prefix of the
     * supplied ElementPath and that the associated supplier is returned.
     */
    @Test
    void prefixMatchFound() {
        // selector "a/*" – star is the last part
        ruleStore.addRule(new ElementSelector("a/*"), () -> new XAction());
        Supplier<Action> supplier = ruleStore.prefixMatch(new ElementPath("a/b"));
        assertNotNull(supplier, "Expected a matching supplier for prefix rule");
        assertTrue(supplier.get() instanceof XAction, "Returned action should be XAction");
    }

    /**
     * When no selector ending with a Kleene star matches the path, the method
     * must return {@code null}.
     */
    @Test
    void prefixMatchNotFound() {
        // No prefix rule added
        Supplier<Action> supplier = ruleStore.prefixMatch(new ElementPath("a/b"));
        assertNull(supplier, "Expected null when no prefix rule matches");
    }

    /**
     * If several prefix rules match, the rule with the longest matching prefix
     * must be chosen.
     */
    @Test
    void longestPrefixMatchChosen() {
        // two prefix rules:
        // 1. "a/*"   – matches prefix length 1
        // 2. "a/b/*" – matches prefix length 2 (longer)
        ruleStore.addRule(new ElementSelector("a/*"), () -> new XAction(1));
        ruleStore.addRule(new ElementSelector("a/b/*"), () -> new XAction(2));
        Supplier<Action> supplier = ruleStore.prefixMatch(new ElementPath("a/b/c"));
        assertNotNull(supplier, "Expected a matching supplier for the longest prefix rule");
        Action action = supplier.get();
        assertTrue(action instanceof XAction, "Returned action should be XAction");
        assertEquals(2, ((XAction) action).id, "Expected the supplier from the longest matching selector");
    }

    /**
     * The store contains no rules. Any {@link ElementPath} (including an empty one)
     * should result in {@code null}.
     */
    @Test
    void prefixMatch_NoRules() {
        // empty path
        Supplier<Action> supplier = ruleStore.prefixMatch(new ElementPath());
        assertNull(supplier, "With no rules, prefixMatch must return null");
    }

    /**
     * A rule without a trailing Kleene star must be ignored by {@code prefixMatch},
     * even if it matches the start of the supplied path.
     */
    @Test
    void prefixMatch_NonKleeneSelectorIgnored() {
        // selector without "*"
        ruleStore.addRule(new ElementSelector("a/b"), () -> new XAction());
        Supplier<Action> supplier = ruleStore.prefixMatch(new ElementPath("a/b/c"));
        assertNull(supplier, "Non‑Kleene selector should be ignored and result in null");
    }

    /**
     * A selector ending with a Kleene star does not match when the supplied
     * {@link ElementPath} is shorter than the selector (excluding the star).
     */
    @Test
    void prefixMatch_KleeneStarButTooShortPath() {
        ruleStore.addRule(new ElementSelector("a/b/*"), () -> new XAction());
        Supplier<Action> supplier = ruleStore.prefixMatch(new ElementPath("a"));
        assertNull(supplier, "Path shorter than selector‑1 should not match");
    }

    /**
     * Simple Kleene‑star match: selector {@code ["a","b","*"]} matches path
     * {@code ["a","b","c"]} and the associated supplier is returned.
     */
    @Test
    void prefixMatch_SimpleKleeneMatch() {
        Supplier<Action> supplierSimple = () -> new XAction(99);
        ruleStore.addRule(new ElementSelector("a/b/*"), supplierSimple);
        Supplier<Action> result = ruleStore.prefixMatch(new ElementPath("a/b/c"));
        assertNotNull(result, "Expected a matching supplier for simple Kleene selector");
        assertSame(supplierSimple, result, "Returned supplier should be the one that was added");
    }

    /**
     * When multiple Kleene‑star selectors match, the longest matching selector
     * must be chosen.
     */
    @Test
    void prefixMatch_LongestKleeneSelectorChosen() {
        Supplier<Action> supplierShort = () -> new XAction(1);
        Supplier<Action> supplierLong = () -> new XAction(2);
        ruleStore.addRule(new ElementSelector("a/*"), supplierShort);
        ruleStore.addRule(new ElementSelector("a/b/*"), supplierLong);
        Supplier<Action> result = ruleStore.prefixMatch(new ElementPath("a/b/c/d"));
        assertNotNull(result, "Expected a matching supplier");
        assertSame(supplierLong, result, "Longest matching selector's supplier should be returned");
    }

    /**
     * Adding the same {@link ElementSelector} twice overwrites the previous entry
     * because the map key must be unique. The second supplier should be returned.
     */
    @Test
    void prefixMatch_MultipleEqualLengthKleeneSelectors() {
        Supplier<Action> supplierFirst = () -> new XAction(10);
        Supplier<Action> supplierSecond = () -> new XAction(20);
        // First insertion
        ruleStore.addRule(new ElementSelector("x/*"), supplierFirst);
        // Second insertion with the same selector – should overwrite
        ruleStore.addRule(new ElementSelector("x/*"), supplierSecond);
        Supplier<Action> result = ruleStore.prefixMatch(new ElementPath("x/y"));
        assertNotNull(result, "Result must not be null after overwriting");
        assertSame(supplierSecond, result, "The second supplier should replace the first one");
    }

    /**
     * Passing {@code null} as the {@link ElementPath} must result in a
     * {@link NullPointerException}.
     */
    @Test
    void prefixMatch_NullElementPath() {
        assertThrows(NullPointerException.class, () -> ruleStore.prefixMatch(null), "Calling prefixMatch with null should throw NullPointerException");
    }

    /**
     * Adding a rule whose selector is empty leads to {@code selector.peekLast()}
     * returning {@code null}. The subsequent call to {@code isKleeneStar(null)}
     * must throw a {@link NullPointerException}.
     */
    @Test
    void prefixMatch_EmptySelectorPeekLast() {
        // Empty selector (size == 0)
        ruleStore.addRule(new ElementSelector(""), () -> new XAction());
        assertThrows(NullPointerException.class, () -> ruleStore.prefixMatch(new ElementPath()), "Empty selector should cause NullPointerException during prefixMatch");
    }
}