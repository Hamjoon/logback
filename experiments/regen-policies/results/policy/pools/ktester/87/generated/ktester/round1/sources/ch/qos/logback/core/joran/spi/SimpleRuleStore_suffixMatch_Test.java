package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import org.junit.jupiter.api.*;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class SimpleRuleStore_suffixMatch_Test {

    private SimpleRuleStore ruleStore;

    /**
     * Simple Action implementation used in the tests.
     */
    static class XAction extends Action {

        final int id;

        XAction() {
            this.id = 0;
        }

        XAction(int id) {
            this.id = id;
        }

//         @Override
//         public void begin(InterpretationContext ec, String name, org.xml.sax.Attributes attributes) throws ActionException {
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
    }

    /**
     * Another simple Action implementation.
     */
    static class YAction extends Action {

//         @Override
//         public void begin(InterpretationContext ec, String name, org.xml.sax.Attributes attributes) throws ActionException {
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
    }

    @BeforeEach
    void setupBeforeEach() {
        // each test gets a fresh store bound to a fresh context
        ruleStore = new SimpleRuleStore(new ContextBase());
    }

    @AfterEach
    void teardownAfterEach() {
        // clear reference for GC
        ruleStore = null;
    }

    /**
     * Verify that a suffix pattern is matched and that, when several suffix patterns
     * match, the longest (most specific) one wins.
     */
    @Test
    void suffixMatch_returnsLongestMatchingSuffixSupplier() {
        // rule "*/b"  (shorter suffix)
        Supplier<Action> shortSupplier = () -> new XAction(1);
        ruleStore.addRule(new ElementSelector("*/b"), shortSupplier);
        // rule "*/c/b" (longer suffix)
        Supplier<Action> longSupplier = () -> new XAction(2);
        ruleStore.addRule(new ElementSelector("*/c/b"), longSupplier);
        // element path "a/c/b" should match both, but the longer selector wins
        ElementPath path = new ElementPath("a/c/b");
        Supplier<Action> result = ruleStore.suffixMatch(path);
        assertNotNull(result, "suffixMatch should return a supplier");
        assertSame(longSupplier, result, "The longest matching suffix selector must be chosen");
        assertTrue(result.get() instanceof XAction);
        assertEquals(2, ((XAction) result.get()).id);
    }

    /**
     * Verify that suffixMatch returns {@code null} when no suffix pattern matches.
     */
    @Test
    void suffixMatch_returnsNullWhenNoMatch() {
        // only a non‑matching suffix rule
        ruleStore.addRule(new ElementSelector("*/x"), () -> new XAction());
        ElementPath path = new ElementPath("a/b");
        Supplier<Action> result = ruleStore.suffixMatch(path);
        assertNull(result, "suffixMatch should return null when there is no matching suffix selector");
    }

    /**
     * Verify that suffixMatch ignores non‑suffix (full‑path) selectors.
     */
    @Test
    void suffixMatch_ignoresFullPathSelectors() {
        // full‑path rule (not a suffix pattern)
        ruleStore.addRule(new ElementSelector("a/b"), () -> new XAction());
        // suffix rule that does not match the path
        ruleStore.addRule(new ElementSelector("*/c"), () -> new YAction());
        ElementPath path = new ElementPath("a/b");
        Supplier<Action> result = ruleStore.suffixMatch(path);
        // Neither rule is a suffix pattern that matches, so result must be null
        assertNull(result, "suffixMatch should ignore full‑path selectors and return null when no suffix matches");
    }

    /* --------------------------------------------------------------- */
    @Test
    void suffixMatch_noRulesDefined_returnsNull() {
        ElementPath path = new ElementPath("root");
        Supplier<Action> result = ruleStore.suffixMatch(path);
        assertNull(result, "When no rules are present suffixMatch must return null");
    }

    /* --------------------------------------------------------------- */
    @Test
    void suffixMatch_noSuffixPatterns_returnsNull() {
        // full‑path rule – not a suffix pattern
        ruleStore.addRule(new ElementSelector("a/b"), () -> new XAction());
        // another full‑path rule
        ruleStore.addRule(new ElementSelector("c/d/e"), () -> new YAction());
        ElementPath path = new ElementPath("app/logger");
        Supplier<Action> result = ruleStore.suffixMatch(path);
        assertNull(result, "Only full‑path selectors exist – suffixMatch must ignore them and return null");
    }

    /* --------------------------------------------------------------- */
    @Test
    void suffixMatch_singleMatchingSuffix_returnsSupplier() {
        Supplier<Action> supplierA = () -> new XAction(99);
        ruleStore.addRule(new ElementSelector("*/appender/file"), supplierA);
        ElementPath path = new ElementPath("configuration/appender/file");
        Supplier<Action> result = ruleStore.suffixMatch(path);
        assertSame(supplierA, result, "The only matching suffix selector should be returned");
    }

    /* --------------------------------------------------------------- */
    @Test
    void suffixMatch_multipleSuffixes_longestWins() {
        Supplier<Action> shortSup = () -> new XAction(1);
        Supplier<Action> longSup = () -> new XAction(2);
        // tail length 2
        ruleStore.addRule(new ElementSelector("*/c/b"), shortSup);
        // tail length 3
        ruleStore.addRule(new ElementSelector("*/b/c/d"), longSup);
        ElementPath path = new ElementPath("a/b/c/d");
        Supplier<Action> result = ruleStore.suffixMatch(path);
        assertSame(longSup, result, "The selector with the longest matching tail must win");
    }

    /* --------------------------------------------------------------- */
    @Test
    void suffixMatch_tieOnLength_firstEncounteredWins() {
        Supplier<Action> firstSup = () -> new XAction(10);
        Supplier<Action> secondSup = () -> new XAction(20);
        // both selectors match the last two parts ("y","z")
        ruleStore.addRule(new ElementSelector("*/y/z"), firstSup);
        // also matches last 2 parts
        ruleStore.addRule(new ElementSelector("*/x/y/z"), secondSup);
        ElementPath path = new ElementPath("x/y/z");
        Supplier<Action> result = ruleStore.suffixMatch(path);
        assertSame(firstSup, result, "When lengths are equal the first selector encountered should be kept");
    }

    /* --------------------------------------------------------------- */
//     @Test
//     void suffixMatch_zeroTailMatchLength_returnsNull() {
//         // spy a real selector so that we can stub getTailMatchLength to 0
//         ElementSelector selector = spy(new ElementSelector("*/unrelated"));
//         doReturn(0).when(selector).getTailMatchLength(any());
//         ruleStore.addRule(selector, () -> new XAction());
//         ElementPath path = new ElementPath("unrelated");
//         Supplier<Action> result = ruleStore.suffixMatch(path);
//         assertNull(result, "Tail match length 0 must not be considered a match");
//     }

    /* --------------------------------------------------------------- */
    @Test
    void suffixMatch_nullElementPath_throwsNPE() {
        assertThrows(NullPointerException.class, () -> ruleStore.suffixMatch(null), "Calling suffixMatch with null should throw NullPointerException");
    }

    /* --------------------------------------------------------------- */
    @Test
    void suffixMatch_suffixSelectorWithNullSupplier_returnsNull() {
        // add a suffix selector whose supplier is null
        ruleStore.addRule(new ElementSelector("*/service/database"), (Supplier<Action>) null);
        ElementPath path = new ElementPath("service/database");
        Supplier<Action> result = ruleStore.suffixMatch(path);
        assertNull(result, "When the matching selector maps to a null supplier the method must return null");
    }

    /* --------------------------------------------------------------- */
    @Test
    void suffixMatch_laterLongerMatchOverridesEarlier() {
        Supplier<Action> earlySup = () -> new XAction(5);
        Supplier<Action> laterSup = () -> new XAction(6);
        // early selector matches last 2 parts
        ruleStore.addRule(new ElementSelector("*/b/c"), earlySup);
        // later selector matches last 4 parts
        ruleStore.addRule(new ElementSelector("*/a/b/c/d"), laterSup);
        ElementPath path = new ElementPath("a/b/c/d/e");
        Supplier<Action> result = ruleStore.suffixMatch(path);
        assertSame(laterSup, result, "A later selector with a longer tail must replace the earlier match");
    }

    /* --------------------------------------------------------------- */
    @Test
    void suffixMatch_mixedSelectors_suffixWins() {
        Supplier<Action> suffixSup = () -> new XAction(7);
        Supplier<Action> fullSup = () -> new XAction(8);
        // full‑path rule that would match the whole path
        ruleStore.addRule(new ElementSelector("root/module/component"), fullSup);
        // suffix rule that matches the last two parts
        ruleStore.addRule(new ElementSelector("*/module/component"), suffixSup);
        ElementPath path = new ElementPath("root/module/component");
        Supplier<Action> result = ruleStore.suffixMatch(path);
        assertSame(suffixSup, result, "Suffix selector must be chosen over a full‑path selector");
    }

    /* --------------------------------------------------------------- */
//     @Test
//     void suffixMatch_negativeTailMatchLength_ignored() {
//         ElementSelector selector = spy(new ElementSelector("*/beta"));
//         doReturn(-1).when(selector).getTailMatchLength(any());
//         ruleStore.addRule(selector, () -> new XAction());
//         ElementPath path = new ElementPath("alpha/beta");
//         Supplier<Action> result = ruleStore.suffixMatch(path);
//         assertNull(result, "Negative tail match lengths must be ignored");
//     }

    /* --------------------------------------------------------------- */
    @Test
    void suffixMatch_nullSelectorKey_throwsNPE() throws Exception {
        // Insert a null key directly via reflection
        Field rulesField = SimpleRuleStore.class.getDeclaredField("rules");
        rulesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        HashMap<ElementSelector, Supplier<Action>> map = (HashMap<ElementSelector, Supplier<Action>>) rulesField.get(ruleStore);
        map.put(null, () -> new XAction());
        ElementPath path = new ElementPath("any");
        assertThrows(NullPointerException.class, () -> ruleStore.suffixMatch(path), "Iterating over a null selector key must cause NPE");
    }

    /* --------------------------------------------------------------- */
//     @Test
//     void suffixMatch_selectorThrowsException_propagates() {
//         ElementSelector selector = spy(new ElementSelector("*/api"));
//         doThrow(new IllegalArgumentException("boom")).when(selector).getTailMatchLength(any());
//         ruleStore.addRule(selector, () -> new XAction());
//         ElementPath path = new ElementPath("service/api");
//         assertThrows(IllegalArgumentException.class, () -> ruleStore.suffixMatch(path), "Exception from getTailMatchLength must propagate");
//     }

    /* --------------------------------------------------------------- */
//     @Test
//     void suffixMatch_concurrentModification_throwsCME() {
//         // selector that mutates the rule store while getTailMatchLength is executed
//         ElementSelector mutatingSelector = spy(new ElementSelector("*/module"));
//         doAnswer(invocation -> {
//             // modify the underlying map – this will trigger CME in the iterator
//             ruleStore.addRule(new ElementSelector("*/new"), () -> new XAction());
//             // pretend we matched length 1
//             return 1;
//         }).when(mutatingSelector).getTailMatchLength(any());
//         ruleStore.addRule(mutatingSelector, () -> new XAction());
//         ElementPath path = new ElementPath("root/module");
//         assertThrows(ConcurrentModificationException.class, () -> ruleStore.suffixMatch(path), "Modifying the rules map during iteration must cause ConcurrentModificationException");
//     }
}