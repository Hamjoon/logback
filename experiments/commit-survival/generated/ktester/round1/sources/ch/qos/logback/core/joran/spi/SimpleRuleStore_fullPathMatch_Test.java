package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import org.junit.jupiter.api.*;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SimpleRuleStore_fullPathMatch_Test {

    private SimpleRuleStore ruleStore;

    /**
     * Simple Action implementation that can be distinguished by its id.
     */
    static class XAction extends Action {

        private final int id;

        XAction() {
            this(0);
        }

        XAction(int id) {
            this.id = id;
        }

//         @Override
//         public void begin(InterpretationContext ec, String name, org.xml.sax.Attributes attributes) {
//             // No‑op for test purposes
//         }

//         @Override
//         public void end(InterpretationContext ec, String name) {
//             // No‑op for test purposes
//         }

//         @Override
//         public void finish(InterpretationContext ec) {
//             // No‑op for test purposes
//         }

        @Override
        public String toString() {
            return "XAction(" + id + ")";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh SimpleRuleStore with a fresh Context.
        ruleStore = new SimpleRuleStore(new ContextBase());
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required.
        ruleStore = null;
    }

    private static Stream<Arguments> matchingSelectorProvider() {
        return Stream.of(Arguments.of(new ElementPath("/appender")));
    }

    private static Stream<Arguments> noMatchingSelectorProvider() {
        return Stream.of(Arguments.of(new ElementPath("/logger")));
    }

    private static Stream<Arguments> multipleSelectorsFirstMatchesProvider() {
        return Stream.of(Arguments.of(new ElementPath("/first")));
    }

    private static Stream<Arguments> multipleSelectorsLaterMatchesProvider() {
        return Stream.of(Arguments.of(new ElementPath("/third")));
    }

    /**
     * Verify that a rule added with an exact selector is found by fullPathMatch.
     */
    @Test
    void fullPathMatch_returnsSupplierWhenExactMatch() {
        // given
        ElementSelector selector = new ElementSelector("a/b");
        ruleStore.addRule(selector, () -> new XAction());
        // when
        Supplier<Action> supplier = ruleStore.fullPathMatch(new ElementPath("a/b"));
        // then
        assertNotNull(supplier, "Supplier should be returned for exact match");
        assertTrue(supplier.get() instanceof XAction, "Returned Action should be XAction");
    }

    /**
     * Verify that a non‑matching path yields null.
     */
    @Test
    void fullPathMatch_returnsNullWhenNoMatch() {
        // given
        ruleStore.addRule(new ElementSelector("a/b"), () -> new XAction());
        // when
        Supplier<Action> supplier = ruleStore.fullPathMatch(new ElementPath("a/c"));
        // then
        assertNull(supplier, "Supplier should be null when selector does not match");
    }

    /**
     * Verify that matching is case‑sensitive.
     */
    @Test
    void fullPathMatch_isCaseSensitive() {
        // given
        ruleStore.addRule(new ElementSelector("a/b"), () -> new XAction());
        // when
        Supplier<Action> supplier = ruleStore.fullPathMatch(new ElementPath("A/B"));
        // then
        assertNull(supplier, "Selector matching should be case‑sensitive");
    }

    /**
     * Verify that when multiple selectors are present, the correct one is returned.
     */
    @Test
    void fullPathMatch_returnsFirstMatchingSupplier() {
        // given
        ruleStore.addRule(new ElementSelector("x/y"), () -> new XAction(1));
        ruleStore.addRule(new ElementSelector("a/b"), () -> new XAction(2));
        ruleStore.addRule(new ElementSelector("c/d"), () -> new XAction(3));
        // when
        Supplier<Action> supplier = ruleStore.fullPathMatch(new ElementPath("a/b"));
        // then
        assertNotNull(supplier);
        Action action = supplier.get();
        assertTrue(action instanceof XAction);
        assertEquals("XAction(2)", action.toString(), "The supplier associated with selector \"a/b\" should be returned");
    }

    /**
     * Verify that a selector containing a Kleene star does NOT match via fullPathMatch,
     * because fullPathMatch requires an exact match.
     */
    @Test
    void fullPathMatch_doesNotMatchWildcardSelector() {
        // given
        ruleStore.addRule(new ElementSelector("*/b"), () -> new XAction());
        // when
        Supplier<Action> supplier = ruleStore.fullPathMatch(new ElementPath("a/b"));
        // then
        assertNull(supplier, "Wildcard selectors (e.g., \"*/b\") should not be considered a full path match");
    }

    /**
     * Parameterised test covering the "FullPathMatch - Matching selector" case.
     */
    @ParameterizedTest(name = "{index} => elementPath={0}")
    @MethodSource("matchingSelectorProvider")
    void fullPathMatch_matchingSelector(ElementPath elementPath) {
        // given – a rule whose selector matches exactly the supplied path
        String selectorString = elementPath.toString().replace("ElementPath[path=", "").replace("]", "");
        ElementSelector selector = new ElementSelector(selectorString);
        ruleStore.addRule(selector, () -> new XAction());
        // when
        Supplier<Action> supplier = ruleStore.fullPathMatch(elementPath);
        // then
        assertNotNull(supplier, "Supplier should be returned for a matching selector");
        assertTrue(supplier.get() instanceof XAction);
    }

    /**
     * Parameterised test covering the "FullPathMatch - No matching selector" case.
     */
    @ParameterizedTest(name = "{index} => elementPath={0}")
    @MethodSource("noMatchingSelectorProvider")
    void fullPathMatch_noMatchingSelector(ElementPath elementPath) {
        // given – a rule that does NOT match the supplied path
        ruleStore.addRule(new ElementSelector("/different"), () -> new XAction());
        // when
        Supplier<Action> supplier = ruleStore.fullPathMatch(elementPath);
        // then
        assertNull(supplier, "Supplier should be null when no selector matches");
    }

    /**
     * Test for the "FullPathMatch - Empty rule set" scenario.
     */
    @Test
    void fullPathMatch_emptyRuleSet_returnsNull() {
        // given – ruleStore is freshly created and contains no rules
        // when
        Supplier<Action> supplier = ruleStore.fullPathMatch(new ElementPath("/any"));
        // then
        assertNull(supplier, "With an empty rule set the method must return null");
    }

    /**
     * Parameterised test for "FullPathMatch - Multiple selectors, first matches".
     */
    @ParameterizedTest(name = "{index} => elementPath={0}")
    @MethodSource("multipleSelectorsFirstMatchesProvider")
    void fullPathMatch_multipleSelectorsFirstMatches(ElementPath elementPath) {
        // given – several selectors, the first one matches
        ruleStore.addRule(new ElementSelector("/first"), () -> new XAction(1));
        ruleStore.addRule(new ElementSelector("/second"), () -> new XAction(2));
        ruleStore.addRule(new ElementSelector("/third"), () -> new XAction(3));
        // when
        Supplier<Action> supplier = ruleStore.fullPathMatch(elementPath);
        // then
        assertNotNull(supplier, "First matching selector should yield a supplier");
        assertEquals("XAction(1)", supplier.get().toString(), "Supplier must correspond to the first matching selector");
    }

    /**
     * Parameterised test for "FullPathMatch - Multiple selectors, later matches".
     */
    @ParameterizedTest(name = "{index} => elementPath={0}")
    @MethodSource("multipleSelectorsLaterMatchesProvider")
    void fullPathMatch_multipleSelectorsLaterMatches(ElementPath elementPath) {
        // given – selectors where earlier ones do not match, a later one does
        ruleStore.addRule(new ElementSelector("/first"), () -> new XAction(1));
        ruleStore.addRule(new ElementSelector("/second"), () -> new XAction(2));
        ruleStore.addRule(new ElementSelector("/third"), () -> new XAction(3));
        // when
        Supplier<Action> supplier = ruleStore.fullPathMatch(elementPath);
        // then
        assertNotNull(supplier, "Later matching selector should yield a supplier");
        assertEquals("XAction(3)", supplier.get().toString(), "Supplier must correspond to the later matching selector");
    }

    /**
     * Test for "FullPathMatch - Null elementPath" – expect {@link NullPointerException}.
     */
    @Test
    void fullPathMatch_nullElementPath_throwsNPE() {
        // given – at least one rule (so that the method actually iterates)
        ruleStore.addRule(new ElementSelector("/any"), () -> new XAction());
        // when / then
        assertThrows(NullPointerException.class, () -> ruleStore.fullPathMatch(null), "Calling fullPathMatch with null should throw NullPointerException");
    }

    /**
     * Test for "FullPathMatch - Null selector in rule set".
     *
     * <p>
     * The internal {@code rules} map is manipulated via reflection to insert a {@code null}
     * key. The subsequent call to {@code fullPathMatch} must throw {@link NullPointerException}
     * because the method attempts to invoke {@code selector.fullPathMatch(...)} on a null reference.
     * </p>
     */
    @Test
    void fullPathMatch_nullSelectorInRuleSet_throwsNPE() throws Exception {
        // given – inject a null selector into the internal map
        Field rulesField = SimpleRuleStore.class.getDeclaredField("rules");
        rulesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<ElementSelector, Supplier<Action>> rulesMap = (Map<ElementSelector, Supplier<Action>>) rulesField.get(ruleStore);
        rulesMap.put(null, () -> new XAction());
        // when / then
        assertThrows(NullPointerException.class, () -> ruleStore.fullPathMatch(new ElementPath("/any")), "A null selector key should cause NullPointerException");
    }
}