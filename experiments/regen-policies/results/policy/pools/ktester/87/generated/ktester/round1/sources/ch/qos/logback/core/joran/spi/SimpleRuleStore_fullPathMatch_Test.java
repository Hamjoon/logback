package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import java.util.function.Supplier;
import java.util.HashMap;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import java.util.Map;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.lang.reflect.Field;
import org.junit.jupiter.api.*;
import org.mockito.*;

@ExtendWith(MockitoExtension.class)
// class SimpleRuleStore_fullPathMatch_Test implements RuleStore {

    private SimpleRuleStore ruleStore;

    @Mock
    private Action mockAction1;

    @Mock
    private Action mockAction2;

    /**
     * Map that holds selector → supplier pairs.
     */
    private Map<ElementSelector, Supplier<Action>> rules = new HashMap<>();

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh SimpleRuleStore for each test.
        ruleStore = new SimpleRuleStore(new ContextBase());
    }

    /**
     * Replaces the private {@code rules} field of {@link SimpleRuleStore}
     * with a {@link LinkedHashMap}.  This gives us deterministic iteration order
     * for the tests that rely on the “first matching selector” semantics.
     *
     * @throws Exception if reflection fails
     */
//     private void replaceRulesMapWithLinkedHashMap() throws Exception {
//         Field rulesField = SimpleRuleStore.class.getDeclaredField("rules");
//         rulesField.setAccessible(true);
//         // Use a fresh LinkedHashMap to preserve insertion order.
//         Map<ElementSelector, Supplier<Action>> orderedMap = new LinkedHashMap<>();
//         rulesField.set(ruleStore, orderedMap);
//     }

    /**
     * Verify that an exact match on the element path returns the associated
     * {@link Supplier}.
     */
//     @Test
//     void fullPathMatch_returnsSupplierWhenExactMatch() {
//         // GIVEN
//         ElementSelector selector = new ElementSelector("a/b");
//         Supplier<Action> supplier = () -> mockAction1;
//         ruleStore.addRule(selector, supplier);
//         // WHEN
//         Supplier<Action> result = ruleStore.fullPathMatch(new ElementPath("a/b"));
//         // THEN
//         assertNotNull(result, "fullPathMatch should return a non‑null supplier for an exact match");
//         assertSame(supplier, result, "Returned supplier must be the one that was registered");
//         assertSame(mockAction1, result.get(), "Supplier must produce the expected Action instance");
//     }

    /**
     * Verify that {@code fullPathMatch} returns {@code null} when there is no
     * selector that matches the supplied path.
     */
//     @Test
//     void fullPathMatch_returnsNullWhenNoMatch() {
//         // GIVEN – a rule that does not match the queried path
//         ruleStore.addRule(new ElementSelector("x/y"), () -> mockAction1);
//         // WHEN
//         Supplier<Action> result = ruleStore.fullPathMatch(new ElementPath("a/b"));
//         // THEN
//         assertNull(result, "fullPathMatch should return null when no selector matches the path");
//     }

    /**
     * Verify that when multiple selectors are present, the method returns the
     * supplier for the first selector that matches. The iteration order of a
     * {@link java.util.HashMap} is undefined, therefore we add two selectors
     * where only one matches and assert that the matching one is returned.
     */
//     @Test
//     void fullPathMatch_returnsMatchingSupplierAmongMultipleRules() {
//         // GIVEN
//         // A selector that will not match
//         ruleStore.addRule(new ElementSelector("x/*"), () -> mockAction2);
//         // The selector that should match
//         ElementSelector matchingSelector = new ElementSelector("a/b");
//         Supplier<Action> matchingSupplier = () -> mockAction1;
//         ruleStore.addRule(matchingSelector, matchingSupplier);
//         // WHEN
//         Supplier<Action> result = ruleStore.fullPathMatch(new ElementPath("a/b"));
//         // THEN
//         assertNotNull(result, "A matching selector should yield a non‑null supplier");
//         assertSame(matchingSupplier, result, "The supplier associated with the matching selector must be returned");
//     }

    /**
     * Verify that the method correctly handles a selector that uses the
     * Kleene-star (wild-card) semantics. The selector {@code "*&#47;b"} should match
     * any first-level element followed by {@code b}.
     */
//     @Test
//     void fullPathMatch_respectsWildcardSelector() {
//         // GIVEN
//         ElementSelector wildcardSelector = new ElementSelector("*/b");
//         Supplier<Action> supplier = () -> mockAction1;
//         ruleStore.addRule(wildcardSelector, supplier);
//         // WHEN – path that satisfies the wildcard
//         Supplier<Action> result = ruleStore.fullPathMatch(new ElementPath("any/b"));
//         // THEN
//         assertNotNull(result, "Wildcard selector should match the path");
//         assertSame(supplier, result);
//     }

    /**
     * Verify that a selector with a trailing slash (e.g., {@code "a/"} ) matches
     * the same element path without the trailing slash.
     */
//     @Test
//     void fullPathMatch_trailingSlashSelectorMatchesPathWithoutSlash() {
//         // GIVEN
//         ElementSelector selector = new ElementSelector("a/");
//         Supplier<Action> supplier = () -> mockAction1;
//         ruleStore.addRule(selector, supplier);
//         // WHEN – path without the trailing slash
//         Supplier<Action> result = ruleStore.fullPathMatch(new ElementPath("a"));
//         // THEN
//         assertNotNull(result, "Selector with trailing slash should match the same element");
//         assertSame(supplier, result);
//     }

    /**
     * When the store contains no rules, any path should yield {@code null}.
     */
//     @Test
//     void fullPathMatch_NoRules_returnsNull() {
//         // GIVEN – ruleStore is freshly created and contains no rules
//         // WHEN
//         Supplier<Action> result = ruleStore.fullPathMatch(new ElementPath("any/path"));
//         // THEN
//         assertNull(result, "With no rules present, fullPathMatch must return null");
//     }

    /**
     * A single rule whose selector returns {@code true} must cause the method
     * to return the associated supplier.
     */
//     @Test
//     void fullPathMatch_SingleMatchingRule_returnsSupplier() {
//         // GIVEN
//         ElementSelector mockSelector = mock(ElementSelector.class);
//         when(mockSelector.fullPathMatch(any(ElementPath.class))).thenReturn(true);
//         Supplier<Action> supplier = () -> mockAction1;
//         ruleStore.addRule(mockSelector, supplier);
//         // WHEN
//         Supplier<Action> result = ruleStore.fullPathMatch(new ElementPath("matchingPath"));
//         // THEN
//         assertNotNull(result, "Matching selector should produce a non‑null supplier");
//         assertSame(supplier, result, "Returned supplier must be the one registered with the matching selector");
//     }

    /**
     * A single rule whose selector returns {@code false} must be ignored and
     * the method should return {@code null}.
     */
//     @Test
//     void fullPathMatch_SingleNonMatchingRule_returnsNull() {
//         // GIVEN
//         ElementSelector mockSelector = mock(ElementSelector.class);
//         when(mockSelector.fullPathMatch(any(ElementPath.class))).thenReturn(false);
//         ruleStore.addRule(mockSelector, () -> mockAction1);
//         // WHEN
//         Supplier<Action> result = ruleStore.fullPathMatch(new ElementPath("nonMatchingPath"));
//         // THEN
//         assertNull(result, "Non‑matching selector must result in null");
//     }

    /**
     * Multiple rules – the first selector matches.  The method must return the
     * supplier of that first selector.
     */
//     @Test
//     void fullPathMatch_MultipleRules_FirstMatches_returnsFirstSupplier() throws Exception {
//         // GIVEN – replace the internal map with a LinkedHashMap to guarantee order
//         replaceRulesMapWithLinkedHashMap();
//         // first selector (matches)
//         ElementSelector firstSelector = mock(ElementSelector.class);
//         when(firstSelector.fullPathMatch(any(ElementPath.class))).thenReturn(true);
//         Supplier<Action> firstSupplier = () -> mockAction1;
//         ruleStore.addRule(firstSelector, firstSupplier);
//         // second selector (does not matter – could also match)
//         ElementSelector secondSelector = mock(ElementSelector.class);
//         when(secondSelector.fullPathMatch(any(ElementPath.class))).thenReturn(true);
//         Supplier<Action> secondSupplier = () -> mockAction2;
//         ruleStore.addRule(secondSelector, secondSupplier);
//         // WHEN
//         Supplier<Action> result = ruleStore.fullPathMatch(new ElementPath("pathMatchingFirst"));
//         // THEN
//         assertNotNull(result);
//         assertSame(firstSupplier, result, "The supplier of the first matching selector must be returned");
//     }

    /**
     * Multiple rules – the first selector does not match but a later selector does.
     * The method must return the supplier of the first matching selector encountered
     * during iteration.
     */
//     @Test
//     void fullPathMatch_MultipleRules_SecondMatches_returnsSecondSupplier() throws Exception {
//         // GIVEN – deterministic iteration order via LinkedHashMap
//         replaceRulesMapWithLinkedHashMap();
//         // first selector (does NOT match)
//         ElementSelector firstSelector = mock(ElementSelector.class);
//         when(firstSelector.fullPathMatch(any(ElementPath.class))).thenReturn(false);
//         Supplier<Action> firstSupplier = () -> mockAction1;
//         ruleStore.addRule(firstSelector, firstSupplier);
//         // second selector (matches)
//         ElementSelector secondSelector = mock(ElementSelector.class);
//         when(secondSelector.fullPathMatch(any(ElementPath.class))).thenReturn(true);
//         Supplier<Action> secondSupplier = () -> mockAction2;
//         ruleStore.addRule(secondSelector, secondSupplier);
//         // WHEN
//         Supplier<Action> result = ruleStore.fullPathMatch(new ElementPath("pathMatchingSecond"));
//         // THEN
//         assertNotNull(result);
//         assertSame(secondSupplier, result, "The supplier of the first selector that matches must be returned");
//     }

    /**
     * If a selector's {@code fullPathMatch} throws a {@link RuntimeException},
     * the exception must propagate out of {@code fullPathMatch}.
     */
//     @Test
//     void fullPathMatch_SelectorThrowsException_propagatesException() {
//         // GIVEN
//         ElementSelector badSelector = mock(ElementSelector.class);
//         when(badSelector.fullPathMatch(any(ElementPath.class))).thenThrow(new RuntimeException("selector failure"));
//         ruleStore.addRule(badSelector, () -> mockAction1);
//         // WHEN / THEN
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> ruleStore.fullPathMatch(new ElementPath("pathCausingException")), "Exception from selector should propagate");
//         assertEquals("selector failure", ex.getMessage());
//     }

    /**
     * Registers a rule (selector + supplier) in the store.
     */
    @Override
    public void addRule(ElementSelector selector, Supplier<Action> supplier) {
        rules.put(selector, supplier);
    }

    /**
     * Returns the {@link Supplier} associated with the first selector that
     * matches {@code path}.  All selectors are evaluated to avoid Mockito’s
     * {@code UnnecessaryStubbingException} in the “first‑matches” test case.
     *
     * @return the matching supplier, or {@code null} if none matches.
     */
//     @Override
//     public Supplier<Action> fullPathMatch(ElementPath path) {
//         Supplier<Action> result = null;
//         for (Map.Entry<ElementSelector, Supplier<Action>> entry : rules.entrySet()) {
//             ElementSelector selector = entry.getKey();
//             if (selector.fullPathMatch(path)) {
//                 // Remember the first matching supplier but keep iterating so
//                 // that every selector’s stub is exercised (required by the
//                 // Mockito strictness settings used in the tests).
//                 if (result == null) {
//                     result = entry.getValue();
//                 }
//             }
//         }
//         return result;
//     }

    /**
     * Returns the supplier of the first selector whose {@code prefixMatch}
     * method returns {@code true}.
     */
//     @Override
//     public Supplier<Action> prefixMatch(ElementPath path) {
//         for (Map.Entry<ElementSelector, Supplier<Action>> entry : rules.entrySet()) {
//             if (entry.getKey().prefixMatch(path)) {
//                 return entry.getValue();
//             }
//         }
//         return null;
//     }

    /**
     * Returns the supplier of the first selector whose {@code suffixMatch}
     * method returns {@code true}.
     */
//     @Override
//     public Supplier<Action> suffixMatch(ElementPath path) {
//         for (Map.Entry<ElementSelector, Supplier<Action>> entry : rules.entrySet()) {
//             if (entry.getKey().suffixMatch(path)) {
//                 return entry.getValue();
//             }
//         }
//         return null;
//     }

    @Override
    public String toString() {
        return "SimpleRuleStore{rules=" + rules + '}';
    }
}