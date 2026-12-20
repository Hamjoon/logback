package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import org.junit.jupiter.api.*;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.HashMap;
import org.xml.sax.Attributes;

@ExtendWith(MockitoExtension.class)
class SimpleRuleStore_prefixMatch_Test {

    private SimpleRuleStore srs;

    /**
     * Minimal stub for the {@code InterpretationContext} type required by
     * {@link Action}.  The real Logback class is not needed for the behaviour
     * exercised by these tests.
     */
    static class InterpretationContext {
        // No behaviour required for the tests.
    }

    /**
     * Simple concrete {@link Action} used as a marker in the tests.
     */
//     static class XAction extends Action {

//         @Override
//         public void begin(InterpretationContext ec, String name, Attributes attributes) {
//             // no‑op for the test
//         }

//         @Override
//         public void end(InterpretationContext ec, String name) {
//             // no‑op for the test
//         }

//         @Override
//         public void finish(InterpretationContext ec) {
//             // no‑op for the test
//         }
    }

    /**
     * Another concrete {@link Action} used to ensure distinct suppliers.
     */
//     static class YAction extends Action {

//         @Override
//         public void begin(InterpretationContext ec, String name, Attributes attributes) {
//             // no‑op for the test
//         }

//         @Override
//         public void end(InterpretationContext ec, String name) {
//             // no‑op for the test
//         }

//         @Override
//         public void finish(InterpretationContext ec) {
//             // no‑op for the test
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh SimpleRuleStore backed by a simple Context.
        srs = new SimpleRuleStore(new ContextBase());
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        srs = null;
    }

    @Test
    void prefixMatch_selectsRuleWhenSelectorEndsWithStar_andPathMatches() {
        // selector "a/*" should match any path that starts with "a/"
        srs.addRule(new ElementSelector("a/*"), () -> new XAction());
        Supplier<Action> supplier = srs.prefixMatch(new ElementPath("a/b"));
        assertNotNull(supplier, "Expected a matching supplier for path 'a/b'");
        assertTrue(supplier.get() instanceof XAction, "Returned supplier should produce XAction");
    }

    @Test
    void prefixMatch_returnsNullWhenPathDoesNotMatchSelector() {
        srs.addRule(new ElementSelector("a/*"), () -> new XAction());
        Supplier<Action> supplier = srs.prefixMatch(new ElementPath("b/c"));
        assertNull(supplier, "No selector should match the path 'b/c'");
    }

    @Test
    void prefixMatch_ignoresSelectorsWithoutTrailingStar() {
        // selector without star must not be considered by prefixMatch
        srs.addRule(new ElementSelector("a/b"), () -> new XAction());
        Supplier<Action> supplier = srs.prefixMatch(new ElementPath("a/b/c"));
        assertNull(supplier, "Selectors without a trailing '*' must be ignored");
    }

    @Test
    void prefixMatch_selectsLongestMatchingPrefixWhenMultipleStarsPresent() {
        // Two selectors ending with '*': a/* and a/b/*
        // shorter
        srs.addRule(new ElementSelector("a/*"), () -> new XAction());
        // longer
        srs.addRule(new ElementSelector("a/b/*"), () -> new YAction());
        // Path matches both; the longer (a/b/*) should win.
        Supplier<Action> supplier = srs.prefixMatch(new ElementPath("a/b/c"));
        assertNotNull(supplier, "Expected a matching supplier for path 'a/b/c'");
        assertTrue(supplier.get() instanceof YAction, "Longest matching selector should be chosen");
    }

    @Test
    void prefixMatch_returnsNullWhenNoSelectorEndsWithStar() {
        // No selector ends with '*', prefixMatch must return null regardless of path.
        srs.addRule(new ElementSelector("a/b"), () -> new XAction());
        Supplier<Action> supplier = srs.prefixMatch(new ElementPath("a/b"));
        assertNull(supplier, "When no selector ends with '*', prefixMatch should return null");
    }

    @Test
    void prefixMatch_returnsNullWhenSelectorStarButPathShorterThanRequiredPrefix() {
        // selector a/b/* expects at least two concrete parts before the star
        srs.addRule(new ElementSelector("a/b/*"), () -> new XAction());
        Supplier<Action> supplier = srs.prefixMatch(new ElementPath("a"));
        assertNull(supplier, "Path shorter than required prefix must not match");
    }

    @Test
    void prefixMatch_strictStarDetection_ignoresSelectorWithWhitespace() {
        // The last part is " *" (note the leading space) – not an exact "*"
        srs.addRule(new ElementSelector("foo/ *"), () -> new XAction());
        Supplier<Action> supplier = srs.prefixMatch(new ElementPath("foo/bar"));
        assertNull(supplier, "Selector whose last part is not exactly \"*\" must be ignored");
    }

    @Test
    void prefixMatch_nullElementPath_throwsNullPointerException() {
        srs.addRule(new ElementSelector("a/*"), () -> new XAction());
        assertThrows(NullPointerException.class, () -> srs.prefixMatch(null), "Calling prefixMatch with a null ElementPath should throw NPE");
    }

    @Test
    void prefixMatch_nullSelectorKeyInRulesMap_throwsNullPointerException() throws Exception {
        // Insert a null key directly into the private 'rules' map via reflection.
        Field rulesField = SimpleRuleStore.class.getDeclaredField("rules");
        rulesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        HashMap<ElementSelector, Supplier<Action>> map = (HashMap<ElementSelector, Supplier<Action>>) rulesField.get(srs);
        map.put(null, () -> new XAction());
        // The iteration inside prefixMatch will encounter the null key and NPE.
        assertThrows(NullPointerException.class, () -> srs.prefixMatch(new ElementPath("a/b")), "A null selector key in the rules map should cause NPE");
    }

    @Test
    void prefixMatch_exactPrefixLengthMatch() {
        // selector p/* matches elementPath ['p','q']
        srs.addRule(new ElementSelector("p/*"), () -> new XAction());
        Supplier<Action> supplier = srs.prefixMatch(new ElementPath("p/q"));
        assertNotNull(supplier, "Exact prefix length match should succeed");
        assertTrue(supplier.get() instanceof XAction);
    }

    @Test
    void prefixMatch_multipleSelectorsOnlyOneQualifies() {
        // Three selectors, only a/b/* qualifies for the given path.
        // qualifies (r=1)
        srs.addRule(new ElementSelector("a/*"), () -> new XAction());
        // qualifies (r=2) – longer
        srs.addRule(new ElementSelector("a/b/*"), () -> new YAction());
        // does not qualify (r=0)
        srs.addRule(new ElementSelector("x/*"), () -> new XAction());
        Supplier<Action> supplier = srs.prefixMatch(new ElementPath("a/b/c/d"));
        assertNotNull(supplier, "Longest qualifying selector should be returned");
        assertTrue(supplier.get() instanceof YAction, "Selector a/b/* should win");
    }
}