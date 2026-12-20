package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.ContextBase;
import java.util.function.Supplier;
import ch.qos.logback.core.joran.action.Action;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.xml.sax.Attributes;

@ExtendWith(MockitoExtension.class)
class SimpleRuleStore_prefixMatch_Test {

    private SimpleRuleStore srs;

    /**
     * Minimal concrete Action used for verification.
     */
    static class XAction extends Action {

        private final int id;

        XAction() {
            this(0);
        }

        XAction(int id) {
            this.id = id;
        }

        // Action's abstract methods use InterpretationContext, not SaxEventInterpretationContext
//         @Override
//         public void begin(InterpretationContext ic, String name, Attributes attributes) {
//             // no‑op for test
//         }

//         @Override
//         public void end(InterpretationContext ic, String name) {
//             // no‑op for test
//         }

//         @Override
//         public void finish(InterpretationContext ic) {
//             // no‑op for test
//         }

        @Override
        public String toString() {
            return "XAction(" + id + ")";
        }
    }

    /**
     * Minimal concrete Action used for verification.
     */
    static class DummyAction extends Action {

        private final String id;

        DummyAction() {
            this("default");
        }

        DummyAction(String id) {
            this.id = id;
        }

//         @Override
//         public void begin(InterpretationContext ic, String name, Attributes attributes) {
//             // no‑op for test
//         }

//         @Override
//         public void end(InterpretationContext ic, String name) {
//             // no‑op for test
//         }

//         @Override
//         public void finish(InterpretationContext ic) {
//             // no‑op for test
//         }

        @Override
        public String toString() {
            return "DummyAction(" + id + ")";
        }
    }

    /**
     * Minimal concrete Action used for verification.
     */
//     static class XAction extends Action {

        private final int id;

        XAction() {
            this(0);
        }

        XAction(int id) {
            this.id = id;
        }

        // Action's abstract methods use InterpretationContext, not SaxEventInterpretationContext
        @Override
        public void begin(InterpretationContext ic, String name, Attributes attributes) {
            // no‑op for test
        }

        @Override
        public void end(InterpretationContext ic, String name) {
            // no‑op for test
        }

        @Override
        public void finish(InterpretationContext ic) {
            // no‑op for test
        }

        @Override
        public String toString() {
            return "XAction(" + id + ")";
        }
    }

    /**
     * Minimal concrete Action used for verification.
     */
//     static class DummyAction extends Action {

        private final String id;

        DummyAction() {
            this("default");
        }

        DummyAction(String id) {
            this.id = id;
        }

        @Override
        public void begin(InterpretationContext ic, String name, Attributes attributes) {
            // no‑op for test
        }

        @Override
        public void end(InterpretationContext ic, String name) {
            // no‑op for test
        }

        @Override
        public void finish(InterpretationContext ic) {
            // no‑op for test
        }

        @Override
        public String toString() {
            return "DummyAction(" + id + ")";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // SimpleRuleStore requires a Context; ContextBase is a concrete implementation.
        srs = new SimpleRuleStore(new ContextBase());
    }

    /**
     * Verify that a single prefix rule (ending with '*') is found correctly.
     */
    @Test
    void prefixMatchSingleRule() {
        // rule: a/*
        srs.addRule(new ElementSelector("a/*"), () -> new XAction());
        Supplier<Action> supplier = srs.prefixMatch(new ElementPath(Arrays.asList("a", "b")));
        assertNotNull(supplier, "Expected a matching supplier for path 'a/b'");
        Action action = supplier.get();
        assertTrue(action instanceof XAction, "Returned action should be an instance of XAction");
    }

    /**
     * When several prefix rules match, the longest (most specific) selector must win.
     */
    @Test
    void prefixMatchLongestRuleWins() {
        // two rules: a/*  and  a/b/*
        srs.addRule(new ElementSelector("a/*"), () -> new XAction(1));
        srs.addRule(new ElementSelector("a/b/*"), () -> new XAction(2));
        Supplier<Action> supplier = srs.prefixMatch(new ElementPath(Arrays.asList("a", "b", "c")));
        assertNotNull(supplier, "Expected a matching supplier for path 'a/b/c'");
        Action action = supplier.get();
        assertTrue(action instanceof XAction, "Returned action should be an instance of XAction");
        // The longer selector should have been chosen, i.e. the one that creates XAction(2)
        assertEquals("XAction(2)", action.toString(), "The longest matching selector should be selected");
    }

    /**
     * No prefix rule matches the supplied element path – the method should return {@code null}.
     */
    @Test
    void prefixMatchNoMatchReturnsNull() {
        // rule: a/*
        srs.addRule(new ElementSelector("a/*"), () -> new XAction());
        Supplier<Action> supplier = srs.prefixMatch(new ElementPath(Arrays.asList("b", "c")));
        assertNull(supplier, "Expected null when no prefix rule matches the path");
    }

    /**
     * A selector consisting of only a Kleene star should match any path.
     */
    @Test
    void prefixMatchStarOnlySelectorMatchesAll() {
        // rule: *
        srs.addRule(new ElementSelector("*"), () -> new XAction(99));
        Supplier<Action> supplier = srs.prefixMatch(new ElementPath(Arrays.asList("any", "possible", "path")));
        assertNotNull(supplier, "Star‑only selector should match any element path");
        Action action = supplier.get();
        assertTrue(action instanceof XAction, "Returned action should be an instance of XAction");
        assertEquals("XAction(99)", action.toString(), "The action created by the star‑only selector should be returned");
    }

    /**
     * Matching selector with a Kleene star at the end.
     * Selector: "a/b/*"
     * Path:     a/b/c
     * Expected: the supplier associated with the selector.
     */
    @Test
    void prefixMatch_matchingSelectorWithKleeneStar() {
        Supplier<Action> supplierABStar = () -> new DummyAction("ABStar");
        srs.addRule(new ElementSelector("a/b/*"), supplierABStar);
        Supplier<Action> result = srs.prefixMatch(new ElementPath(Arrays.asList("a", "b", "c")));
        assertNotNull(result, "Expected a matching supplier for path a/b/c");
        assertSame(supplierABStar, result, "Returned supplier should be the one registered for selector a/b/*");
    }

    /**
     * No selector matches the supplied element path.
     * Selector: "x/y/*"
     * Path:     a/b/c
     * Expected: null.
     */
    @Test
    void prefixMatch_noMatchingSelector() {
        Supplier<Action> supplierXStar = () -> new DummyAction("XStar");
        srs.addRule(new ElementSelector("x/y/*"), supplierXStar);
        Supplier<Action> result = srs.prefixMatch(new ElementPath(Arrays.asList("a", "b", "c")));
        assertNull(result, "Expected null when no prefix rule matches the path");
    }

    /**
     * Multiple selectors match; the longest (most specific) wins.
     * Selectors: "a/*" and "a/b/*"
     * Path:      a/b/c
     * Expected: supplier for "a/b/*".
     */
    @Test
    void prefixMatch_multipleMatchingSelectorsChooseLongest() {
        Supplier<Action> supplierAStar = () -> new DummyAction("AStar");
        Supplier<Action> supplierABStar = () -> new DummyAction("ABStar");
        srs.addRule(new ElementSelector("a/*"), supplierAStar);
        srs.addRule(new ElementSelector("a/b/*"), supplierABStar);
        Supplier<Action> result = srs.prefixMatch(new ElementPath(Arrays.asList("a", "b", "c")));
        assertNotNull(result, "Expected a matching supplier for path a/b/c");
        assertSame(supplierABStar, result, "The longest matching selector (a/b/*) should be selected");
    }

    /**
     * Selector has a Kleene star but the element path does not provide a sufficient prefix length.
     * Selector: "a/b/*"
     * Path:     a/x/c (only first part matches)
     * Expected: null.
     */
    @Test
    void prefixMatch_selectorWithKleeneStarInsufficientMatchLength() {
        Supplier<Action> supplierABStar = () -> new DummyAction("ABStar");
        srs.addRule(new ElementSelector("a/b/*"), supplierABStar);
        Supplier<Action> result = srs.prefixMatch(new ElementPath(Arrays.asList("a", "x", "c")));
        assertNull(result, "Expected null because the prefix length is insufficient");
    }

    /**
     * Selector without a Kleene star is ignored by {@code prefixMatch}.
     * Selector: "a/b/c" (exact match, no star)
     * Path:     a/b/c
     * Expected: null.
     */
    @Test
    void prefixMatch_selectorWithoutKleeneStarIgnored() {
        Supplier<Action> supplierExact = () -> new DummyAction("Exact");
        srs.addRule(new ElementSelector("a/b/c"), supplierExact);
        Supplier<Action> result = srs.prefixMatch(new ElementPath(Arrays.asList("a", "b", "c")));
        assertNull(result, "Selectors without a trailing Kleene star must be ignored");
    }

    /**
     * Empty rules map – any element path should yield null.
     */
    @Test
    void prefixMatch_emptyRulesMap() {
        Supplier<Action> result = srs.prefixMatch(new ElementPath(Arrays.asList("any", "path")));
        assertNull(result, "With no rules added, prefixMatch must return null");
    }

    /**
     * Empty {@code ElementPath} with a single‑star selector.
     * Selector: "*"
     * Path:     (empty)
     * Expected: null because the match length (0) is not greater than the initial max (0).
     */
    @Test
    void prefixMatch_emptyElementPathWithSingleStarSelector() {
        Supplier<Action> supplierStar = () -> new DummyAction("Star");
        srs.addRule(new ElementSelector("*"), supplierStar);
        Supplier<Action> result = srs.prefixMatch(new ElementPath(Collections.emptyList()));
        assertNull(result, "Even though the star matches, r is not > max, so null should be returned");
    }

    /**
     * Two identical selectors; the first added wins when the match length ties.
     * Selectors: first "a/b/*" → supplierFirst, then "a/b/*" → supplierSecond
     * Path:      a/b/c
     * Expected: supplierFirst.
     */
    @Test
    void prefixMatch_tieOnPrefixLengthFirstAddedWins() {
        Supplier<Action> supplierFirst = () -> new DummyAction("First");
        Supplier<Action> supplierSecond = () -> new DummyAction("Second");
        srs.addRule(new ElementSelector("a/b/*"), supplierFirst);
        // same selector, later entry
        srs.addRule(new ElementSelector("a/b/*"), supplierSecond);
        Supplier<Action> result = srs.prefixMatch(new ElementPath(Arrays.asList("a", "b", "c")));
        assertNotNull(result, "Expected a matching supplier");
        assertSame(supplierFirst, result, "When lengths tie, the first added selector should win");
    }

    /**
     * Passing {@code null} as the element path must result in a {@link NullPointerException}.
     */
    @Test
    void prefixMatch_nullElementPathThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> srs.prefixMatch(null), "Calling prefixMatch with null should throw NullPointerException");
    }

    /**
     * A {@code null} selector stored in the internal map triggers NPE when iterated.
     */
    @Test
    void prefixMatch_nullSelectorInRulesMapThrowsNullPointerException() throws Exception {
        // Directly manipulate the package‑private map to insert a null key.
        Supplier<Action> dummySupplier = () -> new DummyAction("Dummy");
        // rules field is package‑private, so we can access it directly.
        srs.rules.put(null, dummySupplier);
        assertThrows(NullPointerException.class, () -> srs.prefixMatch(new ElementPath(Arrays.asList("a", "b"))), "Iterating over a null selector should throw NullPointerException");
    }

    /**
     * An empty {@code ElementSelector} causes {@code peekLast()} to return {@code null},
     * which leads to a {@link NullPointerException} inside {@code isKleeneStar}.
     */
    @Test
    void prefixMatch_emptySelectorCausesPeekLastNullNPE() {
        Supplier<Action> dummySupplier = () -> new DummyAction("Dummy");
        // Assuming an empty selector can be created via the empty string.
        ElementSelector emptySelector = new ElementSelector("");
        srs.addRule(emptySelector, dummySupplier);
        assertThrows(NullPointerException.class, () -> srs.prefixMatch(new ElementPath(Arrays.asList("a"))), "An empty selector should cause a NullPointerException during prefixMatch");
    }
}