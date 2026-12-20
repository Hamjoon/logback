package ch.qos.logback.core.joran.spi;

import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import org.xml.sax.Attributes;
import ch.qos.logback.core.joran.spi.ActionException;

@ExtendWith(MockitoExtension.class)
class SimpleRuleStore_middleMatch_Test {

    private SimpleRuleStore srs;

    /**
     * Simple {@link Action} implementation used in the tests.
     */
    static class TestAction extends Action {

//         @Override
//         public void begin(InterpretationContext ec, String name, Attributes attributes) throws ActionException {
//             // No‑op for test.
//         }

//         @Override
//         public void end(InterpretationContext ec, String name) throws ActionException {
//             // No‑op for test.
//         }

//         @Override
//         public void finish(InterpretationContext ec) throws ActionException {
//             // No‑op for test.
//         }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh SimpleRuleStore instance.
        srs = new SimpleRuleStore(new ContextBase());
    }

//     @Test
//     void middleMatchSimpleCase() {
//         // selector: */a/*
//         srs.addRule(new ElementSelector("*/a/*"), () -> new TestAction());
//         Supplier<Action> supplier = srs.middleMatch(new ElementPath("x/a/y"));
//         assertNotNull(supplier, "Expected a matching supplier for path x/a/y");
//         assertTrue(supplier.get() instanceof TestAction, "Returned supplier should produce a TestAction instance");
//     }

//     @Test
//     void middleMatchLongestWins() {
//         // shorter middle selector: */b/*
//         srs.addRule(new ElementSelector("*/b/*"), () -> new TestAction());
//         // longer middle selector: */a/b/*
//         srs.addRule(new ElementSelector("*/a/b/*"), () -> new TestAction());
//         // Path contains the longer middle sequence.
//         Supplier<Action> supplier = srs.middleMatch(new ElementPath("x/a/b/y"));
//         assertNotNull(supplier, "Expected a matching supplier for path x/a/b/y");
//         assertTrue(supplier.get() instanceof TestAction, "Returned supplier should produce a TestAction instance");
//     }

//     @Test
//     void middleMatchNoKleeneStarSelector() {
//         // Selector without leading/trailing Kleene stars.
//         srs.addRule(new ElementSelector("a/b"), () -> new TestAction());
//         Supplier<Action> supplier = srs.middleMatch(new ElementPath("a/b"));
//         assertNull(supplier, "Expected null when no selector with leading and trailing * exists");
//     }

//     @Test
//     void middleMatchMiddleNotContained() {
//         // selector: */c/*
//         srs.addRule(new ElementSelector("*/c/*"), () -> new TestAction());
//         // Path does not contain "c" in the middle.
//         Supplier<Action> supplier = srs.middleMatch(new ElementPath("x/y/z"));
//         assertNull(supplier, "Expected null when middle part is not contained in the path");
//     }

    /**
     * No rules present – should return {@code null}.
     */
//     @Test
//     void testNoRulesPresentReturnsNull() {
//         Supplier<Action> supplier = srs.middleMatch(new ElementPath());
//         assertNull(supplier, "With an empty rule store, middleMatch must return null");
//     }

    /**
     * Selector with only two Kleene stars matches the path.
     * The selector is ["*","*"] (size = 2). No part removal occurs.
     */
//     @Test
//     void testTwoStarSelectorMatches() {
//         Supplier<Action> supplierA = () -> new TestAction();
//         // ["*","*"]
//         srs.addRule(new ElementSelector("*/*"), supplierA);
//         Supplier<Action> result = srs.middleMatch(new ElementPath(Arrays.asList("any", "value")));
//         assertNotNull(result, "Expected a supplier for selector ['*','*']");
//         assertSame(supplierA, result, "The returned supplier should be the one registered for ['*','*']");
//     }

    /**
     * Selector with three parts – removal of first and last star.
     * Selector: ["*","y","*"] → after removal inner selector ["y"].
     */
//     @Test
//     void testThreePartSelectorRemoval() {
//         Supplier<Action> supplierB = () -> new TestAction();
//         // ["*","y","*"]
//         srs.addRule(new ElementSelector("*/y/*"), supplierB);
//         Supplier<Action> result = srs.middleMatch(new ElementPath(Arrays.asList("x", "y", "z")));
//         assertNotNull(result, "Expected a supplier for selector ['*','y','*']");
//         assertSame(supplierB, result, "The returned supplier should be the one registered for ['*','y','*']");
//     }

    /**
     * Longest matching selector is chosen when several match.
     */
//     @Test
//     void testLongestMatchingSelectorWins() {
//         // shorter selector
//         Supplier<Action> supplierC = () -> new TestAction();
//         // longer selector
//         Supplier<Action> supplierD = () -> new TestAction();
//         // inner ["a"]
//         srs.addRule(new ElementSelector("*/a/*"), supplierC);
//         // inner ["a","b"]
//         srs.addRule(new ElementSelector("*/a/b/*"), supplierD);
//         Supplier<Action> result = srs.middleMatch(new ElementPath(Arrays.asList("a", "b", "c")));
//         assertNotNull(result, "Expected a matching supplier for path a/b/c");
//         assertSame(supplierD, result, "The longer selector should win");
//     }

    /**
     * Selector where first part is not a Kleene star – should be ignored.
     */
//     @Test
//     void testFirstPartNotStarIgnored() {
//         // first part = "x"
//         srs.addRule(new ElementSelector("x/*"), () -> new TestAction());
//         Supplier<Action> result = srs.middleMatch(new ElementPath(Arrays.asList("x", "y")));
//         assertNull(result, "Selector without leading * must be ignored");
//     }

    /**
     * Selector where last part is not a Kleene star – should be ignored.
     */
//     @Test
//     void testLastPartNotStarIgnored() {
//         // last part = "b"
//         srs.addRule(new ElementSelector("*/b"), () -> new TestAction());
//         Supplier<Action> result = srs.middleMatch(new ElementPath(Arrays.asList("a", "b")));
//         assertNull(result, "Selector without trailing * must be ignored");
//     }

    /**
     * Selector with both stars but inner selector not contained in path.
     */
//     @Test
//     void testStarsButInnerNotContained() {
//         // inner ["z"]
//         srs.addRule(new ElementSelector("*/z/*"), () -> new TestAction());
//         Supplier<Action> result = srs.middleMatch(new ElementPath(Arrays.asList("x", "y")));
//         assertNull(result, "Selector should be ignored because inner part is not in the path");
//     }

    /**
     * Two selectors with equal inner size – the first encountered wins.
     * Because {@code SimpleRuleStore.rules} is a {@link java.util.HashMap},
     * iteration order is undefined. To make the test deterministic we replace
     * the internal map with a {@link LinkedHashMap} that preserves insertion
     * order.
     */
//     @Test
//     void testEqualInnerSizeFirstWins() throws Exception {
//         // first selector
//         Supplier<Action> supplierE = () -> new TestAction();
//         // second selector
//         Supplier<Action> supplierF = () -> new TestAction();
//         // Replace the internal map with a LinkedHashMap to control order.
//         Field rulesField = SimpleRuleStore.class.getDeclaredField("rules");
//         rulesField.setAccessible(true);
//         Map<ElementSelector, Supplier<Action>> orderedMap = new LinkedHashMap<>();
//         // inner ["p"]
//         orderedMap.put(new ElementSelector("*/p/*"), supplierE);
//         // inner ["q"]
//         orderedMap.put(new ElementSelector("*/q/*"), supplierF);
//         rulesField.set(srs, orderedMap);
//         Supplier<Action> result = srs.middleMatch(new ElementPath(Arrays.asList("p", "q")));
//         assertNotNull(result, "Expected a matching supplier");
//         assertSame(supplierE, result, "When inner sizes are equal, the first inserted selector should win");
//     }

    /**
     * Calling {@code middleMatch(null)} must throw {@link NullPointerException}.
     */
//     @Test
//     void testMiddleMatch_NullPath_ThrowsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> srs.middleMatch(null), "Passing null as ElementPath should result in NPE");
//     }

    /**
     * Adding a rule with an empty {@link ElementSelector} (size == 0) leads to
     * a {@link NullPointerException} when {@code middleMatch} is invoked.
     */
//     @Test
//     void testMiddleMatch_EmptySelector_ThrowsNullPointerException() {
//         // An empty selector – the constructor with an empty string yields size 0.
//         ElementSelector emptySelector = new ElementSelector("");
//         srs.addRule(emptySelector, () -> new TestAction());
//         assertThrows(NullPointerException.class, () -> srs.middleMatch(new ElementPath(Arrays.asList("a", "b"))), "Empty selector should cause NPE inside middleMatch");
//     }

    /**
     * Adding a {@code null} selector key to the internal map triggers a
     * {@link NullPointerException} when {@code middleMatch} iterates over the
     * entries.
     */
//     @Test
//     void testMiddleMatch_NullSelectorKey_ThrowsNullPointerException() throws Exception {
//         // Directly manipulate the internal map to insert a null key.
//         Field rulesField = SimpleRuleStore.class.getDeclaredField("rules");
//         rulesField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         Map<ElementSelector, Supplier<Action>> map = (Map<ElementSelector, Supplier<Action>>) rulesField.get(srs);
//         map.put(null, () -> new TestAction());
//         assertThrows(NullPointerException.class, () -> srs.middleMatch(new ElementPath(Arrays.asList("x"))), "Null selector key should cause NPE during iteration");
//     }

    /**
     * A selector containing a {@code null} part causes a
     * {@link NullPointerException} when {@code middleMatch} evaluates it.
     */
//     @Test
//     void testMiddleMatch_SelectorWithNullPart_ThrowsNullPointerException() throws Exception {
//         // Create a selector with parts ["*","null","*"] via reflection.
//         // start with a valid selector
//         ElementSelector selector = new ElementSelector("*/*");
//         // internal list name in Logback
//         Field partsField = ElementSelector.class.getDeclaredField("parts");
//         partsField.setAccessible(true);
//         List<String> brokenList = new ArrayList<>(Arrays.asList("*", null, "*"));
//         partsField.set(selector, brokenList);
//         // Insert the malformed selector directly into the rule map.
//         Field rulesField = SimpleRuleStore.class.getDeclaredField("rules");
//         rulesField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         Map<ElementSelector, Supplier<Action>> map = (Map<ElementSelector, Supplier<Action>>) rulesField.get(srs);
//         map.put(selector, () -> new TestAction());
//         assertThrows(NullPointerException.class, () -> srs.middleMatch(new ElementPath(Arrays.asList("alpha", "beta"))), "Selector with a null part should cause NPE during matching");
//     }
}