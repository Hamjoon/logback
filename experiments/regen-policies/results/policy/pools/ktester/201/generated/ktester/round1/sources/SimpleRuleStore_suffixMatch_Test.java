package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.HashMap;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class SimpleRuleStore_suffixMatch_Test {

    private SimpleRuleStore ruleStore;

    /**
     * Simple concrete {@link Action} used as a test double.
     */
    static class XAction extends Action {

        private final int id;

        XAction() {
            this(0);
        }

        XAction(int id) {
            this.id = id;
        }

        // The signatures match those in {@link Action}. No @Override to avoid
        // compilation issues if the super‑type changes.
        public void begin(SaxEventInterpretationContext ec, String name, org.xml.sax.Attributes attributes) {
            // no‑op for test
        }

        public void end(SaxEventInterpretationContext ec, String name) {
            // no‑op for test
        }

        public void finish(SaxEventInterpretationContext ec) {
            // no‑op for test
        }

        @Override
        public String toString() {
            return "XAction(" + id + ")";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh SimpleRuleStore instance.
        ruleStore = new SimpleRuleStore(new ContextBase());
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required.
        ruleStore = null;
    }

    /**
     * Verify that a single suffix rule is matched correctly.
     */
    @Test
    void suffixMatch_singleRule_returnsSupplier() {
        // given
        ruleStore.addRule(new ElementSelector("*/b"), () -> new XAction());
        // when
        Supplier<Action> supplier = ruleStore.suffixMatch(new ElementPath("a/b"));
        // then
        assertNotNull(supplier, "Expected a non‑null supplier for matching suffix");
        assertTrue(supplier.get() instanceof XAction, "Supplier should provide an XAction");
    }

    /**
     * Verify that when multiple suffix selectors match, the one with the longest
     * tail (i.e., the most specific match) is chosen.
     */
    @Test
    void suffixMatch_multipleRules_longestMatchWins() {
        // given
        ruleStore.addRule(new ElementSelector("*/b"), () -> new XAction(1));
        ruleStore.addRule(new ElementSelector("*/c/d"), () -> new XAction(2));
        // when
        Supplier<Action> supplier = ruleStore.suffixMatch(new ElementPath("a/c/d"));
        // then
        assertNotNull(supplier, "Expected a non‑null supplier for the longest matching suffix");
        Action action = supplier.get();
        assertTrue(action instanceof XAction, "Supplier should provide an XAction");
        assertEquals("XAction(2)", action.toString(), "The action from the longest matching selector (*/c/d) should be returned");
    }

    /**
     * Verify that {@code suffixMatch} returns {@code null} when no suffix selector
     * matches the supplied {@link ElementPath}.
     */
    @Test
    void suffixMatch_noMatchingSuffix_returnsNull() {
        // given: a rule that is *not* a suffix pattern (full path)
        ruleStore.addRule(new ElementSelector("a/b"), () -> new XAction());
        // when
        Supplier<Action> supplier = ruleStore.suffixMatch(new ElementPath("c/d"));
        // then
        assertNull(supplier, "Expected null when no suffix selector matches the element path");
    }

    /* --------------------------------------------------------------------- *
     *  Helper methods for reflective access to the private {@code rules} map *
     * --------------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private HashMap<ElementSelector, Supplier<Action>> getRulesMap() throws Exception {
        Field f = SimpleRuleStore.class.getDeclaredField("rules");
        f.setAccessible(true);
        return (HashMap<ElementSelector, Supplier<Action>>) f.get(ruleStore);
    }

    @Test
    void suffixMatch_NoRules_returnsNull() {
        // No rules added to the store.
        Supplier<Action> supplier = ruleStore.suffixMatch(new ElementPath("/a/b"));
        assertNull(supplier, "When the rule store is empty, suffixMatch should return null.");
    }

    @Test
    void suffixMatch_NoSuffixPatterns_returnsNull() throws Exception {
        // Add a *full‑path* rule (not a suffix pattern). The pattern does not start with '*'.
        ruleStore.addRule(new ElementSelector("/x/y"), () -> new XAction());
        Supplier<Action> supplier = ruleStore.suffixMatch(new ElementPath("/x/y"));
        assertNull(supplier, "No suffix patterns present – method must return null.");
    }

//     @Test
//     void suffixMatch_SingleMatch_returnsAssociatedSupplier() throws Exception {
//         // Mock selector that is recognised as a suffix pattern and returns tail length 3.
//         ElementSelector selector = mock(ElementSelector.class);
//         // makes isSuffixPattern true
//         when(selector.getPattern()).thenReturn("*/*");
//         when(selector.getTailMatchLength(any())).thenReturn(3);
//         Supplier<Action> supplierA = () -> new XAction(99);
//         getRulesMap().put(selector, supplierA);
//         Supplier<Action> result = ruleStore.suffixMatch(new ElementPath("/foo/bar"));
//         assertNotNull(result, "Expected a supplier because the single suffix selector matches.");
//         assertSame(supplierA, result, "Returned supplier should be the one that was stored.");
//     }

//     @Test
//     void suffixMatch_MultipleMatchesLongest_returnsFirstLongestWhenTie() throws Exception {
//         // Three selectors: lengths 2, 4, 4 – the first length‑4 selector should win.
//         ElementSelector sel1 = mock(ElementSelector.class);
//         when(sel1.getPattern()).thenReturn("*/*");
//         when(sel1.getTailMatchLength(any())).thenReturn(2);
//         ElementSelector sel2 = mock(ElementSelector.class);
//         when(sel2.getPattern()).thenReturn("*/*");
//         when(sel2.getTailMatchLength(any())).thenReturn(4);
//         ElementSelector sel3 = mock(ElementSelector.class);
//         when(sel3.getPattern()).thenReturn("*/*");
//         when(sel3.getTailMatchLength(any())).thenReturn(4);
//         Supplier<Action> supplierLongest = () -> new XAction(1);
//         Supplier<Action> supplierTie = () -> new XAction(2);
//         Supplier<Action> supplierFirst = () -> new XAction(3);
//         HashMap<ElementSelector, Supplier<Action>> map = getRulesMap();
//         map.put(sel1, supplierFirst);
//         // first length‑4
//         map.put(sel2, supplierLongest);
//         // second length‑4 (should be ignored)
//         map.put(sel3, supplierTie);
//         Supplier<Action> result = ruleStore.suffixMatch(new ElementPath("/alpha/beta/gamma"));
//         assertSame(supplierLongest, result, "When two selectors have the same maximal length, the first encountered should be returned.");
//     }

//     @Test
//     void suffixMatch_TieLength_NoUpdate_returnsFirstSelector() throws Exception {
//         // Two selectors both return length 5.
//         ElementSelector selA = mock(ElementSelector.class);
//         when(selA.getPattern()).thenReturn("*/*");
//         when(selA.getTailMatchLength(any())).thenReturn(5);
//         ElementSelector selB = mock(ElementSelector.class);
//         when(selB.getPattern()).thenReturn("*/*");
//         when(selB.getTailMatchLength(any())).thenReturn(5);
//         Supplier<Action> supplierFirstTie = () -> new XAction(10);
//         Supplier<Action> supplierSecondTie = () -> new XAction(20);
//         HashMap<ElementSelector, Supplier<Action>> map = getRulesMap();
//         map.put(selA, supplierFirstTie);
//         map.put(selB, supplierSecondTie);
//         Supplier<Action> result = ruleStore.suffixMatch(new ElementPath("/p/q"));
//         assertSame(supplierFirstTie, result, "The first selector that sets max should stay selected when later selectors tie.");
//     }

//     @Test
//     void suffixMatch_ZeroLengthIgnored_returnsNull() throws Exception {
//         // Selector returns 0 – should be ignored because max starts at 0 and condition is '>'
//         ElementSelector selector = mock(ElementSelector.class);
//         when(selector.getPattern()).thenReturn("*/*");
//         when(selector.getTailMatchLength(any())).thenReturn(0);
//         getRulesMap().put(selector, () -> new XAction());
//         Supplier<Action> result = ruleStore.suffixMatch(new ElementPath("/ignore"));
//         assertNull(result, "Selector with tail length 0 must not be chosen.");
//     }

//     @Test
//     void suffixMatch_MixedPatterns_ignoresNonSuffix() throws Exception {
//         // Add a non‑suffix selector (full path) and a suffix selector.
//         // non‑suffix
//         ruleStore.addRule(new ElementSelector("/a/b"), () -> new XAction(111));
//         // suffix selector
//         ElementSelector suffixSel = mock(ElementSelector.class);
//         when(suffixSel.getPattern()).thenReturn("*/*");
//         when(suffixSel.getTailMatchLength(any())).thenReturn(1);
//         Supplier<Action> supplierSuffix = () -> new XAction(222);
//         getRulesMap().put(suffixSel, supplierSuffix);
//         Supplier<Action> result = ruleStore.suffixMatch(new ElementPath("/a/b/c"));
//         assertSame(supplierSuffix, result, "Only suffix selectors are considered, so the suffix supplier must be returned.");
//     }

//     @Test
//     void suffixMatch_NegativeTailLength_returnsNull() throws Exception {
//         // Selector returns a negative length.
//         ElementSelector selector = mock(ElementSelector.class);
//         when(selector.getPattern()).thenReturn("*/*");
//         when(selector.getTailMatchLength(any())).thenReturn(-2);
//         getRulesMap().put(selector, () -> new XAction());
//         Supplier<Action> result = ruleStore.suffixMatch(new ElementPath("/neg"));
//         assertNull(result, "Negative tail length must never satisfy the '>' condition.");
//     }

//     @Test
//     void suffixMatch_NullSupplier_returnsNull() throws Exception {
//         // Suffix selector matches but the stored supplier is null.
//         ElementSelector selector = mock(ElementSelector.class);
//         when(selector.getPattern()).thenReturn("*/*");
//         when(selector.getTailMatchLength(any())).thenReturn(3);
//         // explicit null supplier
//         getRulesMap().put(selector, null);
//         Supplier<Action> result = ruleStore.suffixMatch(new ElementPath("/null"));
//         assertNull(result, "When the map contains a null supplier, suffixMatch should return null.");
//     }

//     @Test
//     void suffixMatch_LaterLongestOverrides_returnsLaterSupplier() throws Exception {
//         // First selector length 2, second length 4, third length 6 (added later)
//         ElementSelector selA = mock(ElementSelector.class);
//         when(selA.getPattern()).thenReturn("*/*");
//         when(selA.getTailMatchLength(any())).thenReturn(2);
//         Supplier<Action> supA = () -> new XAction(1);
//         ElementSelector selB = mock(ElementSelector.class);
//         when(selB.getPattern()).thenReturn("*/*");
//         when(selB.getTailMatchLength(any())).thenReturn(4);
//         Supplier<Action> supB = () -> new XAction(2);
//         ElementSelector selC = mock(ElementSelector.class);
//         when(selC.getPattern()).thenReturn("*/*");
//         when(selC.getTailMatchLength(any())).thenReturn(6);
//         Supplier<Action> supC = () -> new XAction(3);
//         HashMap<ElementSelector, Supplier<Action>> map = getRulesMap();
//         map.put(selA, supA);
//         map.put(selB, supB);
//         // added last, longest
//         map.put(selC, supC);
//         Supplier<Action> result = ruleStore.suffixMatch(new ElementPath("/alpha/beta/gamma/delta"));
//         assertSame(supC, result, "The later selector with a longer tail length must replace earlier matches.");
//     }

//     @Test
//     void suffixMatch_RootPath_returnsNull() throws Exception {
//         // Any suffix selector will return 0 for root path.
//         ElementSelector selector = mock(ElementSelector.class);
//         when(selector.getPattern()).thenReturn("*/*");
//         when(selector.getTailMatchLength(any())).thenReturn(0);
//         getRulesMap().put(selector, () -> new XAction());
//         Supplier<Action> result = ruleStore.suffixMatch(new ElementPath("/"));
//         assertNull(result, "Root path yields tail length 0, therefore null should be returned.");
//     }

//     @Test
//     void suffixMatch_TransparentPathIrrelevant_returnsSupplier() throws Exception {
//         // Populate transparentPathParts (not used by suffixMatch)
//         ruleStore.addTransparentPathPart("ignoreMe");
//         // Suffix selector that matches.
//         ElementSelector selector = mock(ElementSelector.class);
//         when(selector.getPattern()).thenReturn("*/*");
//         when(selector.getTailMatchLength(any())).thenReturn(1);
//         Supplier<Action> supplierTransparentIrrelevant = () -> new XAction(999);
//         getRulesMap().put(selector, supplierTransparentIrrelevant);
//         Supplier<Action> result = ruleStore.suffixMatch(new ElementPath("/x/y"));
//         assertSame(supplierTransparentIrrelevant, result, "Transparent path parts must not affect suffix matching.");
//     }

    @Test
    void suffixMatch_NullElementPath_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> ruleStore.suffixMatch(null), "Calling suffixMatch with null should throw NPE.");
    }

    @Test
    void suffixMatch_NullSelectorInMap_throwsNullPointerException() throws Exception {
        // Directly inject a null key into the map.
        getRulesMap().put(null, () -> new XAction());
        // The private isSuffixPattern(null) call should NPE.
        assertThrows(NullPointerException.class, () -> ruleStore.suffixMatch(new ElementPath("/any")), "Iterating over a null selector key must cause NPE.");
    }

//     @Test
//     void suffixMatch_SelectorTailMatchThrows_propagatesException() throws Exception {
//         // Mock selector whose getTailMatchLength throws.
//         ElementSelector selector = mock(ElementSelector.class);
//         when(selector.getPattern()).thenReturn("*/*");
//         when(selector.getTailMatchLength(any())).thenThrow(new IllegalStateException("boom"));
//         getRulesMap().put(selector, () -> new XAction());
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ruleStore.suffixMatch(new ElementPath("/trigger")), "Exception from getTailMatchLength must propagate.");
//         assertEquals("boom", ex.getMessage());
//     }
}