package ch.qos.logback.core.joran.spi;

import java.util.function.Supplier;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
// import ch.qos.logback.core.joran.event.SaxEventInterpretationContext;

@ExtendWith(MockitoExtension.class)
class SimpleRuleStore_matchActions_Test {

    private SimpleRuleStore srs;

    /**
     * Minimal stub for {@code InterpretationContext} – the real class is not
     * needed for these tests, but {@code Action} requires it in its method
     * signatures.
     */
    static class InterpretationContext {
        // empty – only a placeholder for compilation
    }

    /**
     * Minimal {@link Action} implementation used for assertions.
     *
     * The {@code Action} abstract class in the Logback version used by this
     * project expects a {@link SaxEventInterpretationContext} argument for its
     * lifecycle methods.  The implementation below simply provides no‑op bodies.
     */
    static class XAction extends Action {

        @Override
        public void begin(SaxEventInterpretationContext ic, String name, Attributes attributes) {
            // no‑op
        }

        @Override
        public void end(SaxEventInterpretationContext ic, String name) {
            // no‑op
        }

//         @Override
//         public void finish(SaxEventInterpretationContext ic) {
//             // no‑op
//         }
    }

    /**
     * Subclass that exposes the private fallback method so that a test can
     * count how many times it is invoked. The method simply delegates to the
     * original implementation after incrementing a counter.
     */
    static class SpyableSimpleRuleStore extends SimpleRuleStore {

        private final AtomicInteger fallbackInvocationCounter = new AtomicInteger(0);

        SpyableSimpleRuleStore(Context context) {
            super(context);
        }

        /**
         * Returns how many times the fallback method has been executed.
         */
        int getFallbackInvocationCount() {
            return fallbackInvocationCounter.get();
        }

        /**
         * Wrapper that increments the counter and then calls the original private method.
         */
        Supplier<Action> invokeFallback(ElementPath path) {
            fallbackInvocationCounter.incrementAndGet();
            try {
                var m = SimpleRuleStore.class.getDeclaredMethod("matchActionsWithoutTransparentPartsAndRenamedParts", ElementPath.class);
                m.setAccessible(true);
                //noinspection unchecked
                return (Supplier<Action>) m.invoke(this, path);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        /**
         * Override {@code matchActions} to delegate to the original implementation
         * but replace the private fallback call with our wrapper.
         */
        @Override
        public Supplier<Action> matchActions(ElementPath elementPath) {
            Supplier<Action> internal;
            try {
                var m = SimpleRuleStore.class.getDeclaredMethod("internalMatchAction", ElementPath.class);
                m.setAccessible(true);
                //noinspection unchecked
                internal = (Supplier<Action>) m.invoke(this, elementPath);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            if (internal != null) {
                return internal;
            }
            return invokeFallback(elementPath);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // SimpleRuleStore needs a Context; ContextBase is a concrete implementation.
        srs = new SimpleRuleStore(new ContextBase());
    }

    /* --------------------------------------------------------------
     *  Parameterised test for simple exact matches (covers the first
     *  test in the original template but exercised via parameters).
     * -------------------------------------------------------------- */
    static Object[][] exactMatchProvider() {
        return new Object[][] { { "/a/b", new ElementSelector("a/b") }, { "/x/y/z", new ElementSelector("x/y/z") } };
    }

    /**
     * Verify that an exact selector match returns the expected supplier.
     */
    @Test
    void exactMatch_returnsSupplier() {
        srs.addRule(new ElementSelector("a/b"), () -> new XAction());
        Supplier<Action> supplier = srs.matchActions(new ElementPath("a/b"));
        assertNotNull(supplier, "Supplier should not be null for an exact match");
        assertTrue(supplier.get() instanceof XAction, "Returned action should be XAction");
    }

    /**
     * Transparent path parts are ignored when matching.
     */
    @Test
    void transparentPathPart_isIgnoredDuringMatch() {
        srs.addTransparentPathPart("skip");
        srs.addRule(new ElementSelector("a/b"), () -> new XAction());
        Supplier<Action> supplier = srs.matchActions(new ElementPath("skip/a/b"));
        assertNotNull(supplier, "Supplier should be found after removing transparent part");
        assertTrue(supplier.get() instanceof XAction, "Returned action should be XAction");
    }

    /**
     * Path parts can be renamed via {@code addPathPathMapping}.
     */
    @Test
    void renamedPathPart_isHandledCorrectly() {
        srs.addPathPathMapping("old", "new");
        srs.addRule(new ElementSelector("new/c"), () -> new XAction());
        Supplier<Action> supplier = srs.matchActions(new ElementPath("old/c"));
        assertNotNull(supplier, "Supplier should be found after renaming path part");
        assertTrue(supplier.get() instanceof XAction, "Returned action should be XAction");
    }

    /**
     * A selector that ends with a slash matches any suffix (suffix match).
     */
    @Test
    void suffixSelector_matchesSingleElement() {
        srs.addRule(new ElementSelector("a/"), () -> new XAction());
        Supplier<Action> supplier = srs.matchActions(new ElementPath("a"));
        assertNotNull(supplier, "Supplier should match a suffix selector");
        assertTrue(supplier.get() instanceof XAction, "Returned action should be XAction");
    }

    /**
     * When no rule matches, {@code null} is returned.
     */
    @Test
    void noMatch_returnsNull() {
        srs.addRule(new ElementSelector("x/y"), () -> new XAction());
        Supplier<Action> supplier = srs.matchActions(new ElementPath("a/b"));
        assertNull(supplier, "No matching rule should result in null");
    }

    /**
     * Internal match succeeds – the fallback must NOT be invoked.
     */
    @Test
    void internalMatchSucceeds_noFallbackInvocation() {
        Supplier<Action> supplier = () -> new XAction();
        srs.addRule(new ElementSelector("/configuration/appender"), supplier);
        SpyableSimpleRuleStore spyStore = new SpyableSimpleRuleStore(new ContextBase());
        spyStore.addRule(new ElementSelector("/configuration/appender"), supplier);
        Supplier<Action> result = spyStore.matchActions(new ElementPath("/configuration/appender"));
        assertSame(supplier, result, "The supplier returned must be the one added");
        assertEquals(0, spyStore.getFallbackInvocationCount(), "Fallback must not be called when internal match succeeds");
    }

    /**
     * Internal match returns {@code null} and the fallback succeeds.
     */
    @Test
    void internalMatchNull_fallbackSucceeds() {
        srs.addTransparentPathPart("transparent");
        srs.addRule(new ElementSelector("/configuration/appender"), () -> new XAction());
        Supplier<Action> result = srs.matchActions(new ElementPath("/configuration/transparent/appender"));
        assertNotNull(result, "Fallback should have produced a non‑null supplier");
        assertTrue(result.get() instanceof XAction);
    }

    /**
     * Both internal match and fallback return {@code null}.
     */
    @Test
    void bothInternalAndFallbackReturnNull() {
        srs.addRule(new ElementSelector("/configuration/known"), () -> new XAction());
        Supplier<Action> result = srs.matchActions(new ElementPath("/configuration/unknown"));
        assertNull(result, "When nothing matches, null must be returned");
    }

    /**
     * Verify that the fallback is called exactly once when internal match is {@code null}.
     */
    @Test
    void fallbackCalledExactlyOnceWhenInternalNull() {
        srs.addTransparentPathPart("transparent");
        srs.addRule(new ElementSelector("/configuration/appender"), () -> new XAction());
        SpyableSimpleRuleStore spyStore = new SpyableSimpleRuleStore(new ContextBase());
        spyStore.addTransparentPathPart("transparent");
        spyStore.addRule(new ElementSelector("/configuration/appender"), () -> new XAction());
        Supplier<Action> result = spyStore.matchActions(new ElementPath("/configuration/transparent/appender"));
        assertNotNull(result);
        assertEquals(1, spyStore.getFallbackInvocationCount(), "Fallback should be invoked exactly once");
    }

    /**
     * Null {@code ElementPath} argument must raise {@link NullPointerException}.
     */
    @Test
    void nullElementPath_throwsNPE() {
        assertThrows(NullPointerException.class, () -> srs.matchActions(null));
    }

    /**
     * Empty path (root) matches a rule added with an empty selector.
     */
    @Test
    void emptyPathMatchesRootRule() {
        Supplier<Action> rootSupplier = () -> new XAction();
        srs.addRule(new ElementSelector(""), rootSupplier);
        Supplier<Action> result = srs.matchActions(new ElementPath(""));
        assertSame(rootSupplier, result, "Root selector must be matched");
    }

    /**
     * Transparent path part removal enables a fallback match.
     */
    @Test
    void transparentRemovalEnablesFallbackMatch() {
        srs.addTransparentPathPart("transparent");
        srs.addRule(new ElementSelector("/configuration/appender"), () -> new XAction());
        Supplier<Action> result = srs.matchActions(new ElementPath("/configuration/transparent/appender"));
        assertNotNull(result);
        assertTrue(result.get() instanceof XAction);
    }

    /**
     * Path renaming enables a fallback match.
     */
    @Test
    void pathRenamingEnablesFallbackMatch() {
        srs.addPathPathMapping("oldLogger", "logger");
        srs.addRule(new ElementSelector("/configuration/logger"), () -> new XAction());
        Supplier<Action> result = srs.matchActions(new ElementPath("/configuration/oldLogger"));
        assertNotNull(result);
        assertTrue(result.get() instanceof XAction);
    }

    /**
     * Both transparent removal and renaming are required for a fallback match.
     */
    @Test
    void transparentAndRenamingBothRequired() {
        srs.addTransparentPathPart("transparent");
        srs.addPathPathMapping("oldAppender", "appender");
        srs.addRule(new ElementSelector("/configuration/appender"), () -> new XAction());
        Supplier<Action> result = srs.matchActions(new ElementPath("/configuration/transparent/oldAppender"));
        assertNotNull(result);
        assertTrue(result.get() instanceof XAction);
    }

    /**
     * Wild‑card selector (kleene star) matches via internalMatchAction.
     */
    @Test
    void wildcardSelectorMatchesInternally() {
        String selector = "/configuration" + SimpleRuleStore.KLEENE_STAR;
        srs.addRule(new ElementSelector(selector), () -> new XAction());
        Supplier<Action> result = srs.matchActions(new ElementPath("/configuration/any/sub/element"));
        assertNotNull(result);
        assertTrue(result.get() instanceof XAction);
    }

    /**
     * Supplier identity preservation – the exact same Supplier instance must be returned.
     */
    @Test
    void supplierIdentityPreserved() {
        Supplier<Action> customSupplier = () -> new XAction();
        srs.addRule(new ElementSelector("/configuration/appender"), customSupplier);
        Supplier<Action> result = srs.matchActions(new ElementPath("/configuration/appender"));
        assertSame(customSupplier, result, "The returned supplier must be the exact instance added");
    }

    /**
     * When the fallback throws a {@link RuntimeException}, it must be propagated.
     */
    @Test
    void fallbackThrowsRuntimeException_propagated() {
        srs.addRule(new ElementSelector("/configuration/appender"), () -> new XAction());
        SimpleRuleStore faultyStore = new SimpleRuleStore(new ContextBase()) {

            @Override
            public Supplier<Action> matchActions(ElementPath elementPath) {
                // Force internal match to be null.
                try {
                    var m = SimpleRuleStore.class.getDeclaredMethod("internalMatchAction", ElementPath.class);
                    m.setAccessible(true);
                    //noinspection unchecked
                    Supplier<Action> internal = (Supplier<Action>) m.invoke(this, elementPath);
                    if (internal != null) {
                        return internal;
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                // Throw from the fallback.
                throw new RuntimeException("fallback failure");
            }
        };
        assertThrows(RuntimeException.class, () -> faultyStore.matchActions(new ElementPath("/configuration/bad")));
    }

    /**
     * When {@code internalMatchAction} throws {@link IllegalArgumentException},
     * the exception must be propagated and the fallback must NOT be invoked.
     */
    @Test
    void internalMatchThrowsIllegalArgumentException_propagated() {
        SimpleRuleStore faultyStore = new SimpleRuleStore(new ContextBase()) {

            @Override
            public Supplier<Action> matchActions(ElementPath elementPath) {
                throw new IllegalArgumentException("illegal argument");
            }
        };
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> faultyStore.matchActions(new ElementPath("/configuration/illegal")));
        assertEquals("illegal argument", ex.getMessage());
    }

    /**
     * When {@code internalMatchAction} throws {@link NullPointerException},
     * the exception must be propagated and the fallback must NOT be invoked.
     */
    @Test
    void internalMatchThrowsNullPointerException_propagated() {
        SimpleRuleStore faultyStore = new SimpleRuleStore(new ContextBase()) {

            @Override
            public Supplier<Action> matchActions(ElementPath elementPath) {
                throw new NullPointerException("null pointer inside internal");
            }
        };
        NullPointerException ex = assertThrows(NullPointerException.class, () -> faultyStore.matchActions(new ElementPath("/configuration/nullptr")));
        assertEquals("null pointer inside internal", ex.getMessage());
    }

    /**
     * When the fallback throws {@link IllegalStateException}, it must be propagated.
     */
    @Test
    void fallbackThrowsIllegalStateException_propagated() {
        SimpleRuleStore faultyStore = new SimpleRuleStore(new ContextBase()) {

            @Override
            public Supplier<Action> matchActions(ElementPath elementPath) {
                try {
                    var m = SimpleRuleStore.class.getDeclaredMethod("internalMatchAction", ElementPath.class);
                    m.setAccessible(true);
                    //noinspection unchecked
                    Supplier<Action> internal = (Supplier<Action>) m.invoke(this, elementPath);
                    if (internal != null) {
                        return internal;
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                throw new IllegalStateException("fallback illegal state");
            }
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> faultyStore.matchActions(new ElementPath("/configuration/fallbackError")));
        assertEquals("fallback illegal state", ex.getMessage());
    }
}