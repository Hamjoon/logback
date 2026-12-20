package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.function.Supplier;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link SimpleRuleStore#middleMatch(ElementPath)}.
 *
 * <p>The test class follows the framework that was already provided.
 * New test methods cover all scenarios described in the JSON test‑case
 * specification, using parameterised tests where it makes the code clearer.</p>
 */
@ExtendWith(MockitoExtension.class)
class SimpleRuleStore_middleMatch_Test {

    private SimpleRuleStore ruleStore;

    /** Simple Action implementation used as a marker in the tests. */
    static class DummyAction extends Action {
        @Override public void begin(SaxEventInterpretationContext ec, String name,
                                   org.xml.sax.Attributes attributes) {}
//         @Override public void end(SaxEventInterpretationContext ec, String name) {}
//         @Override public void finish(SaxEventInterpretationContext ec) {}
    }

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources required for these tests.
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global resources to clean up.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh SimpleRuleStore instance.
        ruleStore = new SimpleRuleStore(new ContextBase());
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed; the ruleStore will be garbage‑collected.
    }

    /* --------------------------------------------------------------------- */
    /* Existing tests (kept unchanged)                                      */
    /* --------------------------------------------------------------------- */

    /**
     * Verify that a selector with leading and trailing kleene stars matches the middle part of the path.
     */
    @Test
    void middleMatchSimple() {
        // selector: */middle/*  → middle part is ["middle"]
        ElementSelector selector = new ElementSelector("*/middle/*");
        Supplier<Action> supplier = () -> new DummyAction();
        ruleStore.addRule(selector, supplier);

        // Path that contains the middle part "middle"
        ElementPath path = new ElementPath("foo/middle/bar");

        Supplier<Action> result = ruleStore.middleMatch(path);
        assertNotNull(result, "middleMatch should return a supplier for matching selector");
        assertSame(supplier, result, "Returned supplier should be the one associated with the selector");
    }

    /**
     * When several selectors match, the one with the longest middle part should be chosen.
     */
    @Test
    void middleMatchLongestMiddleWins() {
        // Shorter middle selector */a/b/*  (middle size = 2)
        ElementSelector shortSel = new ElementSelector("*/a/b/*");
        Supplier<Action> shortSup = () -> new DummyAction();
        ruleStore.addRule(shortSel, shortSup);

        // Longer middle selector */a/b/c/* (middle size = 3)
        ElementSelector longSel = new ElementSelector("*/a/b/c/*");
        Supplier<Action> longSup = () -> new DummyAction();
        ruleStore.addRule(longSel, longSup);

        // Path that contains the longer middle sequence a/b/c
        ElementPath path = new ElementPath("x/a/b/c/y");

        Supplier<Action> result = ruleStore.middleMatch(path);
        assertNotNull(result, "middleMatch should return a supplier when a selector matches");
        assertSame(longSup, result, "The selector with the longest middle part should win");
    }

    /**
     * If no selector with leading and trailing kleene stars matches, middleMatch should return null.
     */
    @Test
    void middleMatchNoMatchReturnsNull() {
        // Selector that would match only if the middle part is "z"
        ElementSelector selector = new ElementSelector("*/z/*");
        ruleStore.addRule(selector, () -> new DummyAction());

        // Path does not contain "z" in the middle
        ElementPath path = new ElementPath("a/b/c");

        Supplier<Action> result = ruleStore.middleMatch(path);
        assertNull(result, "middleMatch should return null when no selector matches");
    }

    /**
     * Edge case: selector consisting only of two kleene stars ("*&#47;*") should never match
     * because after copying the parts the list size is not reduced and the clone contains
     * the literal "*" entries, which cannot be contained in a concrete ElementPath.
     */
    @Test
    void middleMatchOnlyStarsDoesNotMatch() {
        ElementSelector selector = new ElementSelector("*/*");
        ruleStore.addRule(selector, () -> new DummyAction());

        ElementPath path = new ElementPath("any/value");

        Supplier<Action> result = ruleStore.middleMatch(path);
        assertNull(result, "Selector \"*/*\" should not produce a match in middleMatch");
    }

    /* --------------------------------------------------------------------- */
    /* New tests derived from the JSON specification                         */
    /* --------------------------------------------------------------------- */

    /** --------------------------------------------------------------------
     *  Group: middleMatch - basic kleene‑star matching
     *  ----------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: path={0}, expectsNonNull={1}")
    @MethodSource("basicKleeneStarProvider")
    void middleMatchBasicKleeneStar(String pathString, boolean expectsNonNull) {
        // selector "*","a","b","*"
        ElementSelector selector = new ElementSelector("*/a/b/*");
        Supplier<Action> supplier = () -> new DummyAction();
        ruleStore.addRule(selector, supplier);

        ElementPath path = new ElementPath(pathString);
        Supplier<Action> result = ruleStore.middleMatch(path);

        if (expectsNonNull) {
            assertNotNull(result, "Expected a non‑null supplier for path " + pathString);
            assertSame(supplier, result, "Returned supplier should be the one bound to the selector");
        } else {
            assertNull(result, "Expected null for path " + pathString);
        }
    }

    private static Stream<Arguments> basicKleeneStarProvider() {
        return Stream.of(
                Arguments.of("a/b", true),   // inner part a,b is contained
                Arguments.of("x/y", false)   // inner part a,b not contained
        );
    }

    /** --------------------------------------------------------------------
     *  Group: middleMatch - non‑kleene selectors ignored
     *  ----------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: selector={0}, path={1}")
    @MethodSource("nonKleeneSelectorProvider")
    void middleMatchNonKleeneSelectorsIgnored(String selectorPattern, String pathString) {
        ElementSelector selector = new ElementSelector(selectorPattern);
        Supplier<Action> supplier = () -> new DummyAction();
        ruleStore.addRule(selector, supplier);

        ElementPath path = new ElementPath(pathString);
        Supplier<Action> result = ruleStore.middleMatch(path);
        assertNull(result,
                "Selectors that are not *…* should be ignored – selector: " + selectorPattern);
    }

    private static Stream<Arguments> nonKleeneSelectorProvider() {
        return Stream.of(
                Arguments.of("a/*/b", "a/b"),   // first part not a star
                Arguments.of("*/a/b", "a/b")    // last part not a star
        );
    }

    /** --------------------------------------------------------------------
     *  Group: middleMatch - selector with only stars
     *  ----------------------------------------------------------------- */
    @Test
    void middleMatchSelectorOnlyStars() {
        // selector "*","*" (represented as "*/*")
        ElementSelector selector = new ElementSelector("*/*");
        Supplier<Action> supplier = () -> new DummyAction();
        ruleStore.addRule(selector, supplier);

        ElementPath path = new ElementPath("any/thing");
        Supplier<Action> result = ruleStore.middleMatch(path);
        assertNull(result, "A selector consisting only of stars must not match any concrete path");
    }

    /** --------------------------------------------------------------------
     *  Group: middleMatch - longest inner match selection
     *  ----------------------------------------------------------------- */
    @Test
    void middleMatchSelectsLongestInnerMatch() {
        // short selector "*","a","b","*"
        ElementSelector shortSel = new ElementSelector("*/a/b/*");
        Supplier<Action> shortSup = () -> new DummyAction();
        ruleStore.addRule(shortSel, shortSup);

        // long selector "*","a","b","c","*"
        ElementSelector longSel = new ElementSelector("*/a/b/c/*");
        Supplier<Action> longSup = () -> new DummyAction();
        ruleStore.addRule(longSel, longSup);

        // Path that contains a,b,c in order
        ElementPath path = new ElementPath("a/b/c/d");

        Supplier<Action> result = ruleStore.middleMatch(path);
        assertNotNull(result, "A matching selector should be returned");
        assertSame(longSup, result, "The selector with the larger inner match must win");
    }

    /** --------------------------------------------------------------------
     *  Group: middleMatch - tie handling (first wins)
     *  ----------------------------------------------------------------- */
    @Test
    void middleMatchTieFirstWins() {
        // Two identical selectors added in order
        ElementSelector first = new ElementSelector("*/x/*");
        Supplier<Action> firstSup = () -> new DummyAction();
        ruleStore.addRule(first, firstSup);

        ElementSelector second = new ElementSelector("*/x/*");
        Supplier<Action> secondSup = () -> new DummyAction();
        ruleStore.addRule(second, secondSup);

        // Path that contains "x"
        ElementPath path = new ElementPath("x");

        Supplier<Action> result = ruleStore.middleMatch(path);
        assertNotNull(result, "Result must not be null when a selector matches");
        assertSame(firstSup, result,
                "When two selectors have the same inner length, the first inserted one must be returned");
    }

    /** --------------------------------------------------------------------
     *  Group: middleMatch - empty rule set
     *  ----------------------------------------------------------------- */
    @Test
    void middleMatchEmptyRuleSetReturnsNull() {
        ElementPath path = new ElementPath("a");
        Supplier<Action> result = ruleStore.middleMatch(path);
        assertNull(result, "With no selectors present the method must return null");
    }

    /** --------------------------------------------------------------------
     *  Group: middleMatch - null path argument
     *  ----------------------------------------------------------------- */
    @Test
    void middleMatchNullPathThrowsNPE() {
        // Add a valid selector so that the method actually reaches the containment check
        ruleStore.addRule(new ElementSelector("*/a/*"), () -> new DummyAction());

        assertThrows(NullPointerException.class,
                () -> ruleStore.middleMatch(null),
                "Passing a null ElementPath should result in NullPointerException");
    }

    /** --------------------------------------------------------------------
     *  Group: middleMatch - empty selector in rule set
     *  ----------------------------------------------------------------- */
    @Test
    void middleMatchEmptySelectorThrowsNPE() {
        // An empty selector (size 0)
        ElementSelector emptySelector = new ElementSelector("");
        Supplier<Action> supplier = () -> new DummyAction();
        ruleStore.addRule(emptySelector, supplier);

        ElementPath path = new ElementPath("any");

        assertThrows(NullPointerException.class,
                () -> ruleStore.middleMatch(path),
                "A selector with no parts should cause NPE when peekLast()/get(0) return null");
    }

    /** --------------------------------------------------------------------
     *  Group: middleMatch - selector with null inner list
     *  ----------------------------------------------------------------- */
    @Test
    void middleMatchSelectorWithNullInnerListThrowsNPE(@Mock ElementSelector malformedSelector) {
        // Configure the mock to behave like a selector with leading/trailing stars
        when(malformedSelector.peekLast()).thenReturn("*");
        when(malformedSelector.get(0)).thenReturn("*");
        when(malformedSelector.size()).thenReturn(4); // > 1 so the method will enter the branch
        // Return null for the copy‑of‑part‑list to trigger the NPE
        when(malformedSelector.getCopyOfPartList()).thenReturn(null);

        // Add the malformed selector to the store
        Supplier<Action> supplier = () -> new DummyAction();
        ruleStore.addRule(malformedSelector, supplier);

        ElementPath path = new ElementPath("a/b/c");

        assertThrows(NullPointerException.class,
                () -> ruleStore.middleMatch(path),
                "If getCopyOfPartList() returns null, middleMatch must throw NPE");
    }
}