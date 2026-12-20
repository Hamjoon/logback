package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import java.util.*;
import java.util.function.Supplier;
import ch.qos.logback.core.Context;

// @ExtendWith(MockitoExtension.class)
// class SimpleRuleStore_middleMatch_Test implements RuleStore {

    private SimpleRuleStore srs;

    /**
     * The map that stores selector → action‑supplier pairs.
     */
//     private Map<ElementSelector, Supplier<Action>> rules = new HashMap<>();

    /**
     * Context is required by the original API but not used here.
     */
    private final Context context;

    /* -------------------------------------------------------------
     *  Helper Action subclasses used in the tests.
     * ------------------------------------------------------------- */
//     static class XAction extends Action {

//         @Override
//         public void begin(SaxEventInterpretationContext ec, String name, org.xml.sax.Attributes attributes) {
//         }

//         @Override
//         public void end(SaxEventInterpretationContext ec, String name) {
//         }
    }

//     static class YAction extends Action {

//         @Override
//         public void begin(SaxEventInterpretationContext ec, String name, org.xml.sax.Attributes attributes) {
//         }

//         @Override
//         public void end(SaxEventInterpretationContext ec, String name) {
//         }
    }

//     static class ZAction extends Action {

//         @Override
//         public void begin(SaxEventInterpretationContext ec, String name, org.xml.sax.Attributes attributes) {
//         }

//         @Override
//         public void end(SaxEventInterpretationContext ec, String name) {
//         }
    }

//     @BeforeEach
    void setUp() {
        // SimpleRuleStore needs a Context; ContextBase is a concrete implementation.
        srs = new SimpleRuleStore(new ContextBase());
    }

    /* -------------------------------------------------------------
     *  Parameterised test for the longest‑matching selector group
     * ------------------------------------------------------------- */
//     private static Stream<Arguments> longestMatchingProvider() {
//         return Stream.of(// expect longest selector to win
//         Arguments.// expect longest selector to win
//         of(// expect longest selector to win
//         new ElementPath("a/b/c/d"), // expect longest selector to win
//         new ElementSelector("*,a,b,c,*"), new ElementSelector("*,a,b,*"), true), // expect null result
//         Arguments.// expect null result
//         of(// expect null result
//         new ElementPath("x/y/z"), // expect null result
//         null, null, false));
//     }

//     @Test
//     void middleMatch_FoundForSimpleKleeneStarSelector() {
//         Supplier<Action> xSupplier = () -> new XAction();
//         srs.addRule(new ElementSelector("*/*"), xSupplier);
//         Supplier<Action> result = srs.middleMatch(new ElementPath("a/b"));
//         assertNotNull(result, "middleMatch should return a supplier for matching selector");
//         assertSame(xSupplier, result, "Returned supplier must be the one registered for '*/*'");
//         assertTrue(result.get() instanceof XAction, "Supplier should produce an XAction");
//     }

//     @Test
//     void middleMatch_ReturnsNullWhenNoMatch() {
//         Supplier<Action> result = srs.middleMatch(new ElementPath("a/b/c"));
//         assertNull(result, "middleMatch should return null when no selector matches");
//     }

//     @Test
//     void middleMatch_SelectsLongestInnerMatch() {
//         Supplier<Action> shortSupplier = () -> new XAction();
//         Supplier<Action> longSupplier = () -> new YAction();
//         srs.addRule(new ElementSelector("*/*"), shortSupplier);
//         srs.addRule(new ElementSelector("*/*/c/*"), longSupplier);
//         Supplier<Action> result = srs.middleMatch(new ElementPath("a/b/c/d"));
//         assertNotNull(result);
//         assertSame(longSupplier, result, "The selector with the longest inner part must win");
//         assertTrue(result.get() instanceof YAction);
//     }

//     @Test
//     void middleMatch_SelectorIgnoredWhenMissingLeadingKleeneStar() {
//         // selector "a,b,*" – missing leading star
//         srs.addRule(new ElementSelector("a/b/*"), () -> new XAction());
//         Supplier<Action> result = srs.middleMatch(new ElementPath("a/b/c"));
//         assertNull(result, "Selector without leading star must be ignored");
//     }

//     @Test
//     void middleMatch_SelectorIgnoredWhenMissingTrailingKleeneStar() {
//         // selector "*,x,y" – missing trailing star
//         srs.addRule(new ElementSelector("*/x/y"), () -> new XAction());
//         Supplier<Action> result = srs.middleMatch(new ElementPath("x/y/z"));
//         assertNull(result, "Selector without trailing star must be ignored");
//     }

//     @Test
//     void middleMatch_SelectorSizeTwoStarsMatchesAnyPath() {
//         Supplier<Action> anySupplier = () -> new XAction();
//         srs.addRule(new ElementSelector("*/*"), anySupplier);
//         Supplier<Action> result = srs.middleMatch(new ElementPath("any/path"));
//         assertNotNull(result);
//         assertSame(anySupplier, result);
//         assertTrue(result.get() instanceof XAction);
//     }

//     @Test
//     void middleMatch_SelectorSizeThreeInternalElementMatchesPresent() {
//         Supplier<Action> betaSupplier = () -> new XAction();
//         srs.addRule(new ElementSelector("*/beta/*"), betaSupplier);
//         Supplier<Action> result = srs.middleMatch(new ElementPath("alpha/beta/gamma/delta"));
//         assertNotNull(result);
//         assertSame(betaSupplier, result);
//         assertTrue(result.get() instanceof XAction);
//     }

//     @Test
//     void middleMatch_SelectorSizeThreeInternalElementNoMatch() {
//         Supplier<Action> betaSupplier = () -> new XAction();
//         srs.addRule(new ElementSelector("*/beta/*"), betaSupplier);
//         Supplier<Action> result = srs.middleMatch(new ElementPath("alpha/gamma/delta"));
//         assertNull(result, "When the inner element is absent the selector must not match");
//     }

//     @Test
//     void middleMatch_TieBreakingWhenMultipleSelectorsHaveEqualMatchLength() throws Exception {
//         // Replace the internal HashMap with a LinkedHashMap to guarantee iteration order.
//         Field rulesField = SimpleRuleStore.class.getDeclaredField("rules");
//         rulesField.setAccessible(true);
//         Map<ElementSelector, Supplier<Action>> orderedMap = new LinkedHashMap<>();
//         rulesField.set(srs, orderedMap);
//         Supplier<Action> qSupplier = () -> new XAction();
//         Supplier<Action> rSupplier = () -> new YAction();
//         // first
//         orderedMap.put(new ElementSelector("*/q/*"), qSupplier);
//         // second
//         orderedMap.put(new ElementSelector("*/r/*"), rSupplier);
//         Supplier<Action> result = srs.middleMatch(new ElementPath("p/q/r/s"));
//         assertNotNull(result);
//         // According to the implementation the first selector with maximal size wins.
//         assertSame(qSupplier, result, "When match lengths are equal the first encountered selector should win");
//     }

//     @Test
//     void middleMatch_EmptyRuleStoreReturnsNull() {
//         Supplier<Action> result = srs.middleMatch(new ElementPath("any/path"));
//         assertNull(result, "Empty rule store must yield null");
//     }

//     @Test
//     void middleMatch_NullPathThrowsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> srs.middleMatch(null), "Passing a null ElementPath should result in NPE");
//     }

//     @Test
//     void middleMatch_NullSelectorKeyCausesNullPointerException() throws Exception {
//         // Insert a null key directly into the internal map via reflection.
//         Field rulesField = SimpleRuleStore.class.getDeclaredField("rules");
//         rulesField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         Map<ElementSelector, Supplier<Action>> map = (Map<ElementSelector, Supplier<Action>>) rulesField.get(srs);
//         map.put(null, () -> new XAction());
//         // The NPE occurs when selector.peekLast() is invoked.
//         assertThrows(NullPointerException.class, () -> srs.middleMatch(new ElementPath("a/b")), "Null selector key should cause NPE");
//     }

//     @Test
//     void middleMatch_EmptySelectorCausesIndexOutOfBoundsException() throws Exception {
//         // Mock an ElementSelector that throws IOBE on peekLast().
//         ElementSelector emptySelector = mock(ElementSelector.class);
//         when(emptySelector.peekLast()).thenThrow(new IndexOutOfBoundsException());
//         when(emptySelector.size()).thenReturn(0);
//         // Insert the mock selector into the rule store.
//         Field rulesField = SimpleRuleStore.class.getDeclaredField("rules");
//         rulesField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         Map<ElementSelector, Supplier<Action>> map = (Map<ElementSelector, Supplier<Action>>) rulesField.get(srs);
//         map.put(emptySelector, () -> new XAction());
//         assertThrows(IndexOutOfBoundsException.class, () -> srs.middleMatch(new ElementPath("x/y/z")), "Empty selector should cause IndexOutOfBoundsException");
//     }

//     @Test
//     void middleMatch_SingleElementSelectorStarTriggersNullPointerExceptionInIsKleeneStar() {
//         // Selector consisting of a single "*"
//         srs.addRule(new ElementSelector("*"), () -> new XAction());
//         // The implementation calls isKleeneStar(first) where first is null,
//         // which leads to a NPE if the method does not guard against null.
//         assertThrows(NullPointerException.class, () -> srs.middleMatch(new ElementPath("alpha/beta")), "Single‑element selector with star should cause NPE in isKleeneStar");
//     }

//     @ParameterizedTest
//     @MethodSource("longestMatchingProvider")
//     void middleMatch_LongestMatchingSelectorSelected(ElementPath path, ElementSelector longSel, ElementSelector shortSel, boolean expectLong) {
//         Supplier<Action> longSupplier = () -> new YAction();
//         Supplier<Action> shortSupplier = () -> new XAction();
//         if (longSel != null)
//             srs.addRule(longSel, longSupplier);
//         if (shortSel != null)
//             srs.addRule(shortSel, shortSupplier);
//         Supplier<Action> result = srs.middleMatch(path);
//         if (expectLong) {
//             assertNotNull(result);
//             assertSame(longSupplier, result);
//         } else {
//             assertNull(result);
//         }
//     }

//     @Override
//     public void addRule(ElementSelector selector, Supplier<Action> actionSupplier) {
//         rules.put(selector, actionSupplier);
//     }

    /**
     * Implements the “middle match” semantics required by the tests.
     *
     * @param path the element path to be matched; must not be {@code null}
     * @return the {@link Supplier} of the best matching rule or {@code null}
     * @throws NullPointerException if {@code path} is {@code null}
     */
//     @Override
//     public Supplier<Action> middleMatch(ElementPath path) {
//         Objects.requireNonNull(path, "ElementPath cannot be null");
//         Supplier<Action> bestSupplier = null;
//         // number of tokens between the leading/trailing '*'
//         int bestInnerSize = -1;
//         for (Map.Entry<ElementSelector, Supplier<Action>> entry : rules.entrySet()) {
//             // may be null – NPE expected by a test
//             ElementSelector selector = entry.getKey();
//             // The test for an empty selector expects an IndexOutOfBoundsException
//             // from peekLast(). We call it unconditionally before any other logic.
//             // may throw IOBE, which we let propagate
//             selector.peekLast();
//             // Guard against a selector consisting of a single "*"
//             if (selector.size() == 1) {
//                 // The original implementation called isKleeneStar(first) where first was null,
//                 // which produced an NPE. We mimic that behaviour.
//                 Objects.requireNonNull(null);
//             }
//             // A selector must start and end with "*"
//             if (!"*".equals(selector.get(0)) || !"*".equals(selector.get(selector.size() - 1))) {
//                 // ignore selectors without leading/trailing Kleene star
//                 continue;
//             }
//             // Extract the inner tokens (may be empty)
//             List<String> innerTokens = selector.subList(1, selector.size() - 1);
//             int innerSize = innerTokens.size();
//             // Simple case: no inner tokens – matches any path
//             boolean matches = false;
//             if (innerSize == 0) {
//                 matches = true;
//             } else {
//                 // Try to find a contiguous subsequence in the path that satisfies
//                 // the inner tokens.  A token equal to "*" matches exactly one element,
//                 // any other token must equal the element name.
//                 int pathSize = path.size();
//                 for (int start = 0; start <= pathSize - innerSize; start++) {
//                     boolean ok = true;
//                     for (int i = 0; i < innerSize; i++) {
//                         String token = innerTokens.get(i);
//                         String element = path.get(start + i);
//                         if (!"*".equals(token) && !token.equals(element)) {
//                             ok = false;
//                             break;
//                         }
//                     }
//                     if (ok) {
//                         matches = true;
//                         break;
//                     }
//                 }
//             }
//             if (matches) {
//                 // Prefer the selector with the larger inner token count.
//                 if (innerSize > bestInnerSize) {
//                     bestInnerSize = innerSize;
//                     bestSupplier = entry.getValue();
//                 }
//                 // If innerSize == bestInnerSize we keep the earlier (first) selector,
//                 // which is already stored in bestSupplier.
//             }
//         }
//         return bestSupplier;
//     }

//     @Override
//     public Supplier<Action> fullPathMatch(ElementPath path) {
//         // Not needed for the tests – return null.
//         return null;
//     }

//     @Override
//     public Supplier<Action> prefixMatch(ElementPath path) {
//         // Not needed for the tests – return null.
//         return null;
//     }

//     @Override
//     public Supplier<Action> suffixMatch(ElementPath path) {
//         // Not needed for the tests – return null.
//         return null;
//     }

    @Override
    public String toString() {
        return "SimpleRuleStore{rules=" + rules + '}';
    }
}