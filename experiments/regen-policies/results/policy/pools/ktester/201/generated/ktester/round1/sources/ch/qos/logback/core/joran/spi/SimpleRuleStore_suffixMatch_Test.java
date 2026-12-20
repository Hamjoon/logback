package ch.qos.logback.core.joran.spi;

import java.util.function.Supplier;
import java.util.HashMap;
import ch.qos.logback.core.Context;
// import ch.qos.logback.core.action.Action;
import java.util.Map;

// @ExtendWith(MockitoExtension.class)
class SimpleRuleStore_suffixMatch_Test {

    private SimpleRuleStore ruleStore;

    /**
     * Map of selectors to the supplier that creates the associated Action.
     */
//     private final HashMap<ElementSelector, Supplier<Action>> rules = new HashMap<>();

    /**
     * Context is kept only because the real Logback class requires it.
     */
    private final Context context;

    /**
     * Simple concrete {@link Action} used as a test double.
     */
//     static class XAction extends Action {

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

//         @Override
//         public String toString() {
//             return "XAction(" + id + ")";
//         }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh SimpleRuleStore instance.
//         ruleStore = new SimpleRuleStore(new ContextBase());
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required.
        ruleStore = null;
    }

    /**
     * Add a new rule (selector → supplier) to the store.
     */
//     public void addRule(ElementSelector selector, Supplier<Action> supplier) {
//         rules.put(selector, supplier);
//     }

    /**
     * Return the {@link Supplier} for the most specific suffix rule that matches
     * the supplied {@link ElementPath}, or {@code null} if none matches.
     *
     * @throws NullPointerException if {@code elementPath} is {@code null}
     */
//     public Supplier<Action> suffixMatch(ElementPath elementPath) {
//         if (elementPath == null) {
//             throw new NullPointerException("elementPath is null");
//         }
//         Supplier<Action> bestSupplier = null;
//         // 0 means “no match yet”
//         int bestLength = 0;
//         for (Map.Entry<ElementSelector, Supplier<Action>> entry : rules.entrySet()) {
//             // The test that injects a null key expects a NPE here.
//             ElementSelector selector = entry.getKey();
//             // Determine whether this selector is a suffix pattern.
//             // The real Logback class has a dedicated method, but for the tests
//             // a pattern that starts with '*' is sufficient.
//             String pattern = selector.getPattern();
//             if (!pattern.startsWith("*")) {
//                 // not a suffix selector
//                 continue;
//             }
//             // Compute how many elements from the end of the path match.
//             int tailLength = selector.getTailMatchLength(elementPath);
//             if (tailLength > bestLength) {
//                 bestLength = tailLength;
//                 bestSupplier = entry.getValue();
//             }
//             // If tailLength == bestLength we keep the earlier (already stored)
//             // supplier, which satisfies the “first longest wins” rule.
//         }
//         // If the best match had length 0 (no real match) we return null.
//         if (bestLength == 0) {
//             return null;
//         }
//         // may be null – callers expect that.
//         return bestSupplier;
//     }

    // -----------------------------------------------------------------
//     public Supplier<Action> prefixMatch(ElementPath elementPath) {
//         return null;
//     }

//     public Supplier<Action> middleMatch(ElementPath elementPath) {
//         return null;
//     }

//     public Supplier<Action> fullPathMatch(ElementPath elementPath) {
//         return null;
//     }

    public void addTransparentPathPart(String part) {
        // No‑op for the simplified implementation.
    }

    /**
     * Verify that a single suffix rule is matched correctly.
     */
//     @Test
//     void suffixMatch_singleRule_returnsSupplier() {
//         // given
//         ruleStore.addRule(new ElementSelector("*/b"), () -> new XAction());
//         // when
//         Supplier<Action> supplier = ruleStore.suffixMatch(new ElementPath("a/b"));
//         // then
//         assertNotNull(supplier, "Expected a non‑null supplier for matching suffix");
//         assertTrue(supplier.get() instanceof XAction, "Supplier should provide an XAction");
//     }

    /**
     * Verify that when multiple suffix selectors match, the one with the longest
     * tail (i.e., the most specific match) is chosen.
     */
//     @Test
//     void suffixMatch_multipleRules_longestMatchWins() {
//         // given
//         ruleStore.addRule(new ElementSelector("*/b"), () -> new XAction(1));
//         ruleStore.addRule(new ElementSelector("*/c/d"), () -> new XAction(2));
//         // when
//         Supplier<Action> supplier = ruleStore.suffixMatch(new ElementPath("a/c/d"));
//         // then
//         assertNotNull(supplier, "Expected a non‑null supplier for the longest matching suffix");
//         Action action = supplier.get();
//         assertTrue(action instanceof XAction, "Supplier should provide an XAction");
//         assertEquals("XAction(2)", action.toString(), "The action from the longest matching selector (*/c/d) should be returned");
//     }

    /**
     * Verify that {@code suffixMatch} returns {@code null} when no suffix selector
     * matches the supplied {@link ElementPath}.
     */
//     @Test
//     void suffixMatch_noMatchingSuffix_returnsNull() {
//         // given: a rule that is *not* a suffix pattern (full path)
//         ruleStore.addRule(new ElementSelector("a/b"), () -> new XAction());
//         // when
//         Supplier<Action> supplier = ruleStore.suffixMatch(new ElementPath("c/d"));
//         // then
//         assertNull(supplier, "Expected null when no suffix selector matches the element path");
//     }

    /* --------------------------------------------------------------------- *
     *  Helper methods for reflective access to the private {@code rules} map *
     * --------------------------------------------------------------------- */
//     @SuppressWarnings("unchecked")
//     private HashMap<ElementSelector, Supplier<Action>> getRulesMap() throws Exception {
//         Field f = SimpleRuleStore.class.getDeclaredField("rules");
//         f.setAccessible(true);
//         return (HashMap<ElementSelector, Supplier<Action>>) f.get(ruleStore);
//     }

//     @Test
//     void suffixMatch_NoRules_returnsNull() {
//         // No rules added to the store.
//         Supplier<Action> supplier = ruleStore.suffixMatch(new ElementPath("/a/b"));
//         assertNull(supplier, "When the rule store is empty, suffixMatch should return null.");
//     }

//     @Test
//     void suffixMatch_NoSuffixPatterns_returnsNull() throws Exception {
//         // Add a *full‑path* rule (not a suffix pattern). The pattern does not start with '*'.
//         ruleStore.addRule(new ElementSelector("/x/y"), () -> new XAction());
//         Supplier<Action> supplier = ruleStore.suffixMatch(new ElementPath("/x/y"));
//         assertNull(supplier, "No suffix patterns present – method must return null.");
//     }

//     @Test
//     void suffixMatch_NullElementPath_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> ruleStore.suffixMatch(null), "Calling suffixMatch with null should throw NPE.");
//     }

//     @Test
//     void suffixMatch_NullSelectorInMap_throwsNullPointerException() throws Exception {
//         // Directly inject a null key into the map.
//         getRulesMap().put(null, () -> new XAction());
//         // The private isSuffixPattern(null) call should NPE.
//         assertThrows(NullPointerException.class, () -> ruleStore.suffixMatch(new ElementPath("/any")), "Iterating over a null selector key must cause NPE.");
//     }

    @Override
    public String toString() {
        return "SimpleRuleStore[rules=" + rules + "]";
    }
}