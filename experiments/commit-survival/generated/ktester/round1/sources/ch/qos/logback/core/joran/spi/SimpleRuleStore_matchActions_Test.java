package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.lang.reflect.Field;
import java.util.*;
import static org.mockito.Mockito.*;
import org.xml.sax.Attributes;

@ExtendWith(MockitoExtension.class)
class SimpleRuleStore_matchActions_Test {

    private SimpleRuleStore ruleStore;

    /* --------------------------------------------------------------- */
    static class XAction extends Action {

//         @Override
//         public void begin(InterpretationContext ec, String name, Attributes attributes) {
//         }

//         @Override
//         public void end(InterpretationContext ec, String name) {
//         }

//         @Override
//         public void finish(InterpretationContext ec) {
//         }
    }

    static class YAction extends Action {

//         @Override
//         public void begin(InterpretationContext ec, String name, Attributes attributes) {
//         }

//         @Override
//         public void end(InterpretationContext ec, String name) {
//         }

//         @Override
//         public void finish(InterpretationContext ec) {
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // each test gets a fresh store bound to a new context
        ruleStore = new SimpleRuleStore(new ContextBase());
    }

    @Test
    void directMatchReturnsSupplier() {
        ruleStore.addRule(new ElementSelector("a/b"), () -> new XAction());
        Supplier<Action> supplier = ruleStore.matchActions(new ElementPath("a/b"));
        assertNotNull(supplier, "Supplier should be found for exact path");
        assertTrue(supplier.get() instanceof XAction, "Returned Action should be XAction");
    }

    @Test
    void noMatchReturnsNull() {
        ruleStore.addRule(new ElementSelector("a/b"), () -> new XAction());
        Supplier<Action> supplier = ruleStore.matchActions(new ElementPath("c/d"));
        assertNull(supplier, "No rule matches, should return null");
    }

    @Test
    void duplicateRuleThrowsIllegalStateException() {
        ruleStore.addRule(new ElementSelector("a/b"), () -> new XAction());
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ruleStore.addRule(new ElementSelector("a/b"), () -> new YAction()));
        assertEquals("[a][b] already has an associated action supplier", ex.getMessage());
    }

    @Test
    void transparentPathPartsAreRemovedBeforeMatching() {
        // "a" is declared transparent, rule is for "b/c"
        ruleStore.addTransparentPathPart("a");
        ruleStore.addRule(new ElementSelector("b/c"), () -> new XAction());
        // Path contains the transparent part at the beginning
        Supplier<Action> supplier = ruleStore.matchActions(new ElementPath("a/b/c"));
        assertNotNull(supplier, "Supplier should be found after removing transparent part");
        assertTrue(supplier.get() instanceof XAction);
    }

    @Test
    void wildcardTailMatchesAnyFirstSegment() {
        // selector "*/b" should match "x/b", "y/b", etc.
        ruleStore.addRule(new ElementSelector("*/b"), () -> new XAction());
        Supplier<Action> supplier = ruleStore.matchActions(new ElementPath("anyValue/b"));
        assertNotNull(supplier);
        assertTrue(supplier.get() instanceof XAction);
    }

    @Test
    void wildcardPrefixMatchesAnyLastSegment() {
        // selector "a/*" should match "a/x", "a/y", etc.
        ruleStore.addRule(new ElementSelector("a/*"), () -> new XAction());
        Supplier<Action> supplier = ruleStore.matchActions(new ElementPath("a/something"));
        assertNotNull(supplier);
        assertTrue(supplier.get() instanceof XAction);
    }

    @Test
    void slashSuffixRuleMatchesPathWithoutTrailingSlash() {
        // rule "a/" should match just "a"
        ruleStore.addRule(new ElementSelector("a/"), () -> new XAction());
        Supplier<Action> supplier = ruleStore.matchActions(new ElementPath("a"));
        assertNotNull(supplier);
        assertTrue(supplier.get() instanceof XAction);
    }

    /**
     * Direct match without any transparent path processing.
     */
    @Test
    void directMatchWithoutTransparentProcessing() {
        // rule for "root/child"
        ruleStore.addRule(new ElementSelector("root/child"), () -> new XAction());
        Supplier<Action> supplier = ruleStore.matchActions(new ElementPath("root/child"));
        assertNotNull(supplier, "Supplier should be returned directly from internalMatchAction");
        assertTrue(supplier.get() instanceof XAction);
    }

    /**
     * Transparent part removal – single occurrence.
     */
    @Test
    void transparentPartRemovedAndMatchFound() {
        ruleStore.addTransparentPathPart("transparent");
        ruleStore.addRule(new ElementSelector("root/leaf"), () -> new XAction());
        Supplier<Action> supplier = ruleStore.matchActions(new ElementPath("root/transparent/leaf"));
        assertNotNull(supplier, "Supplier should be found after removing transparent part");
        assertTrue(supplier.get() instanceof XAction);
    }

    /**
     * No rule matches even after transparent parts are stripped.
     */
    @Test
    void noMatchEvenAfterTransparentRemoval() {
        ruleStore.addTransparentPathPart("transparent");
        ruleStore.addRule(new ElementSelector("some/other"), () -> new XAction());
        Supplier<Action> supplier = ruleStore.matchActions(new ElementPath("unmatched/path"));
        assertNull(supplier, "Should return null when nothing matches");
    }

    /**
     * Two transparent parts in the path are both removed before matching.
     */
    @Test
    void multipleTransparentPartsRemoved() {
        ruleStore.addTransparentPathPart("transparent");
        ruleStore.addRule(new ElementSelector("root/child/grand"), () -> new XAction());
        Supplier<Action> supplier = ruleStore.matchActions(new ElementPath("root/transparent/child/transparent/grand"));
        assertNotNull(supplier, "Supplier should be returned after removing both transparent parts");
        assertTrue(supplier.get() instanceof XAction);
    }

    /**
     * Transparent part appears as the first segment.
     */
    @Test
    void leadingTransparentPartStripped() {
        ruleStore.addTransparentPathPart("transparent");
        ruleStore.addRule(new ElementSelector("root/leaf"), () -> new XAction());
        Supplier<Action> supplier = ruleStore.matchActions(new ElementPath("transparent/root/leaf"));
        assertNotNull(supplier, "Supplier should be found after stripping leading transparent part");
        assertTrue(supplier.get() instanceof XAction);
    }

    /**
     * Passing a null ElementPath should result in NPE (method does not guard against null).
     */
    @Test
    void nullElementPathThrowsNPE() {
        assertThrows(NullPointerException.class, () -> ruleStore.matchActions(null));
    }

    /**
     * Wild‑card selector "*" matches any path; the first internalMatchAction call should succeed.
     */
    @Test
    void wildcardSelectorMatchesAnyPath() {
        ruleStore.addRule(new ElementSelector(SimpleRuleStore.KLEENE_STAR), () -> new XAction());
        Supplier<Action> supplier = ruleStore.matchActions(new ElementPath("any/random/path"));
        assertNotNull(supplier, "Wildcard rule should match any path");
        assertTrue(supplier.get() instanceof XAction);
    }

    /**
     * Verify that an exception thrown by {@code internalMatchAction} propagates unchanged.
     *
     * <p>We inject a custom {@code Map} that throws {@link IllegalStateException}
     * when {@code internalMatchAction} tries to iterate over it.</p>
     */
    @Test
    void internalMatchActionExceptionPropagates() throws Exception {
        // Replace the private 'rules' field with a throwing map
        Map<ElementSelector, Supplier<Action>> throwingMap = new AbstractMap<>() {

            @Override
            public Set<Entry<ElementSelector, Supplier<Action>>> entrySet() {
                throw new IllegalStateException("simulated internalMatchAction failure");
            }
        };
        Field rulesField = SimpleRuleStore.class.getDeclaredField("rules");
        rulesField.setAccessible(true);
        rulesField.set(ruleStore, throwingMap);
        // The path does not matter – the internalMatchAction will throw when it accesses the map
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ruleStore.matchActions(new ElementPath("trigger/internalException")));
        assertEquals("simulated internalMatchAction failure", ex.getMessage());
    }

    /**
     * Verify that an exception thrown by {@code removeTransparentPathParts}
     * propagates unchanged.
     *
     * <p>We spy on the store and stub {@code removeTransparentPathParts} to throw.</p>
     */
    @Test
    void removeTransparentPathPartsExceptionPropagates() {
        // Spy the store to stub the package‑private method
        SimpleRuleStore spyStore = spy(new SimpleRuleStore(new ContextBase()));
        // Stub removeTransparentPathParts to throw an IllegalArgumentException
        doThrow(new IllegalArgumentException("mocked removeTransparentPathParts failure")).when(spyStore).removeTransparentPathParts(any());
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> spyStore.matchActions(new ElementPath("trigger/removeException")));
        assertEquals("mocked removeTransparentPathParts failure", ex.getMessage());
    }

    @ParameterizedTest(name = "[{index}] path={0} → expected={1}")
    @CsvSource({ // path,                     expectedResult (true = match)
    // no transparent part, direct match
    // no transparent part, direct match
    // no transparent part, direct match
    "'root/transparent/leaf',   true", "'transparent/root/leaf',   true", "'root/transparent/child/transparent/grand', true", "'root/leaf',               true", "'root/unknown',            false" })
    void transparentPathParameterized(String pathString, boolean expectedMatch) {
        // common rule for "root/leaf" and "root/child/grand"
        ruleStore.addTransparentPathPart("transparent");
        ruleStore.addRule(new ElementSelector("root/leaf"), () -> new XAction());
        ruleStore.addRule(new ElementSelector("root/child/grand"), () -> new XAction());
        ElementPath path = new ElementPath(pathString);
        Supplier<Action> supplier = ruleStore.matchActions(path);
        if (expectedMatch) {
            assertNotNull(supplier, "Expected a matching supplier for path: " + pathString);
            assertTrue(supplier.get() instanceof XAction);
        } else {
            assertNull(supplier, "Expected no matching supplier for path: " + pathString);
        }
    }
}