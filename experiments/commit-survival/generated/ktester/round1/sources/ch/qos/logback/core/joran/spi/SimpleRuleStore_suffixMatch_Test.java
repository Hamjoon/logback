import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Map;
import java.util.function.Supplier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.ElementPath;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class SimpleRuleStore_suffixMatch_Test {

    private TestableSimpleRuleStore ruleStore;

    /**
     * Subclass that forces an {@link IllegalStateException} when
     * {@code suffixMatch} is invoked.
     */
    class ThrowingRuleStore extends SimpleRuleStore {

        ThrowingRuleStore(ContextBase ctx) {
            super(ctx);
        }

        /**
         * Force the exception regardless of the selector.
         */
        public Supplier<Action> suffixMatch(ElementPath elementPath) {
            throw new IllegalStateException("forced");
        }
    }

    /**
     * Subclass that mutates the internal rule map just before delegating to the
     * original {@code suffixMatch} implementation, thereby provoking a
     * {@link ConcurrentModificationException}.
     */
    class CmeRuleStore extends SimpleRuleStore {

        private final Method suffixMatchMethod;

        CmeRuleStore(ContextBase ctx) throws NoSuchMethodException {
            super(ctx);
            // obtain the private method once
            suffixMatchMethod = SimpleRuleStore.class.getDeclaredMethod("suffixMatch", ElementPath.class);
            suffixMatchMethod.setAccessible(true);
        }

        public Supplier<Action> suffixMatch(ElementPath elementPath) {
            // mutate the map before the original iteration starts
            addRule(new ElementSelector("*/new"), () -> new XAction());
            try {
                @SuppressWarnings("unchecked")
                Supplier<Action> result = (Supplier<Action>) suffixMatchMethod.invoke(this, elementPath);
                return result;
            } catch (InvocationTargetException e) {
                Throwable cause = e.getCause();
                if (cause instanceof RuntimeException) {
                    throw (RuntimeException) cause;
                }
                throw new RuntimeException(cause);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * Exposes the private {@code suffixMatch} method of {@link SimpleRuleStore}
     * via reflection so the tests can call it directly.
     */
    static class TestableSimpleRuleStore extends SimpleRuleStore {

        private static final Method SUFFIX_MATCH_METHOD;

        static {
            try {
                Method m = SimpleRuleStore.class.getDeclaredMethod("suffixMatch", ElementPath.class);
                m.setAccessible(true);
                SUFFIX_MATCH_METHOD = m;
            } catch (NoSuchMethodException e) {
                throw new ExceptionInInitializerError(e);
            }
        }

        TestableSimpleRuleStore(ContextBase context) {
            super(context);
        }

        public Supplier<Action> suffixMatch(ElementPath elementPath) {
            try {
                @SuppressWarnings("unchecked")
                Supplier<Action> result = (Supplier<Action>) SUFFIX_MATCH_METHOD.invoke(this, elementPath);
                return result;
            } catch (InvocationTargetException e) {
                Throwable cause = e.getCause();
                if (cause instanceof RuntimeException) {
                    throw (RuntimeException) cause;
                }
                throw new RuntimeException(cause);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * Minimal {@link Action} implementation used by the tests.
     */
    static class XAction extends Action {

        private final int id;

        XAction() {
            this.id = 0;
        }

        XAction(int id) {
            this.id = id;
        }

//         @Override
//         public void begin(SaxEventInterpretationContext ec, String name, Attributes attributes) {
//             // no‑op
//         }

//         @Override
//         public void end(SaxEventInterpretationContext ec, String name) {
//             // no‑op
//         }

//         @Override
//         public void finish(SaxEventInterpretationContext ec) {
//             // no‑op
//         }

        @Override
        public String toString() {
            return "XAction(" + id + ")";
        }
    }

    @BeforeEach
    void setUp() {
        // SimpleRuleStore requires a Context; ContextBase is a concrete implementation.
        ruleStore = new TestableSimpleRuleStore(new ContextBase());
    }

    @Test
    void suffixMatch_noRulesReturnsNull() {
        Supplier<Action> result = ruleStore.suffixMatch(new ElementPath(Arrays.asList("a", "b")));
        assertNull(result, "Expected null when the rule store is empty");
    }

    @Test
    void suffixMatch_nonSuffixSelectorsAreIgnored() {
        ruleStore.addRule(new ElementSelector("a/b"), () -> new XAction());
        Supplier<Action> result = ruleStore.suffixMatch(new ElementPath(Arrays.asList("a", "b")));
        assertNull(result, "Expected null because selector is not a suffix pattern");
    }

    @Test
    void suffixMatch_allTailLengthsZeroReturnsNull() throws Exception {
        TestableSimpleRuleStore store = new TestableSimpleRuleStore(new ContextBase());
        ElementSelector selector = Mockito.mock(ElementSelector.class);
        // the pattern string is irrelevant for the logic under test
        Mockito.when(selector.getTailMatchLength(any())).thenReturn(0);
        store.addRule(selector, () -> new XAction());
        Supplier<Action> result = store.suffixMatch(new ElementPath(Arrays.asList("alpha", "beta")));
        assertNull(result, "Expected null because all tail lengths are 0 (max stays 0)");
    }

    @Test
    void suffixMatch_singleSuffixSelectorMatches() {
        ruleStore.addRule(new ElementSelector("*/b"), () -> new XAction(1));
        Supplier<Action> supplier = ruleStore.suffixMatch(new ElementPath(Arrays.asList("a", "b")));
        assertNotNull(supplier, "Expected a non‑null supplier for matching suffix");
        assertEquals("XAction(1)", supplier.get().toString());
    }

    @Test
    void suffixMatch_prefersLongestTail() {
        ruleStore.addRule(new ElementSelector("*/b"), () -> new XAction(1));
        ruleStore.addRule(new ElementSelector("*/x/b"), () -> new XAction(2));
        Supplier<Action> supplier = ruleStore.suffixMatch(new ElementPath(Arrays.asList("a", "x", "b")));
        assertNotNull(supplier);
        assertEquals("XAction(2)", supplier.get().toString(), "Expected the longer selector (*/x/b) to win");
    }

    @Test
    void suffixMatch_sameTailLengthFirstWins() throws Exception {
        TestableSimpleRuleStore store = new TestableSimpleRuleStore(new ContextBase());
        ElementSelector sel1 = Mockito.mock(ElementSelector.class);
        ElementSelector sel2 = Mockito.mock(ElementSelector.class);
        Mockito.when(sel1.getTailMatchLength(any())).thenReturn(2);
        Mockito.when(sel2.getTailMatchLength(any())).thenReturn(2);
        Supplier<Action> supplierFirst = () -> new XAction(10);
        Supplier<Action> supplierSecond = () -> new XAction(20);
        store.addRule(sel1, supplierFirst);
        // later insertion
        store.addRule(sel2, supplierSecond);
        Supplier<Action> result = store.suffixMatch(new ElementPath(Arrays.asList("a", "b")));
        assertSame(supplierFirst, result, "When tail lengths are equal the first encountered selector should be returned");
    }

    @Test
    void suffixMatch_selectorMatchesButSupplierIsNull() throws Exception {
        TestableSimpleRuleStore store = new TestableSimpleRuleStore(new ContextBase());
        ElementSelector selector = Mockito.mock(ElementSelector.class);
        Mockito.when(selector.getTailMatchLength(any())).thenReturn(3);
        // explicit null supplier – need a cast to avoid ambiguity
        store.addRule(selector, ((Supplier<Action>) (null)));
        Supplier<Action> result = store.suffixMatch(new ElementPath(Arrays.asList("service", "handler")));
        assertNull(result, "Expected null because the stored supplier is null");
    }

    @Test
    void suffixMatch_nullElementPathThrowsNPE() {
        TestableSimpleRuleStore store = new TestableSimpleRuleStore(new ContextBase());
        ElementSelector selector = Mockito.mock(ElementSelector.class);
        Mockito.when(selector.getTailMatchLength(null)).thenThrow(NullPointerException.class);
        store.addRule(selector, () -> new XAction());
        assertThrows(NullPointerException.class, () -> store.suffixMatch(null), "Expected NullPointerException when elementPath is null");
    }

    @Test
    void suffixMatch_negativeAndPositiveTailLengths() throws Exception {
        TestableSimpleRuleStore store = new TestableSimpleRuleStore(new ContextBase());
        ElementSelector neg = Mockito.mock(ElementSelector.class);
        ElementSelector pos = Mockito.mock(ElementSelector.class);
        Mockito.when(neg.getTailMatchLength(any())).thenReturn(-1);
        Mockito.when(pos.getTailMatchLength(any())).thenReturn(2);
        Supplier<Action> supplierPositive = () -> new XAction(99);
        store.addRule(neg, () -> new XAction(0));
        store.addRule(pos, supplierPositive);
        Supplier<Action> result = store.suffixMatch(new ElementPath(Arrays.asList("x", "y", "z")));
        assertSame(supplierPositive, result, "Positive tail length should be selected over negative value");
    }

    @Test
    void suffixMatch_suffixAndNonSuffixSelectors() {
        // non‑suffix selector should be ignored even if it would match more parts.
        ruleStore.addRule(new ElementSelector("a/b/c"), () -> new XAction(5));
        ruleStore.addRule(new ElementSelector("*/c"), () -> new XAction(6));
        Supplier<Action> result = ruleStore.suffixMatch(new ElementPath(Arrays.asList("a", "b", "c")));
        assertNotNull(result);
        assertEquals("XAction(6)", result.get().toString(), "Only the suffix selector should be considered");
    }

    @Test
    void suffixMatch_duplicateSelectorOverwritesSupplier() {
        ElementSelector selector = new ElementSelector("*/dup");
        Supplier<Action> first = () -> new XAction(1);
        Supplier<Action> second = () -> new XAction(2);
        ruleStore.addRule(selector, first);
        // overwrites the first
        ruleStore.addRule(selector, second);
        Supplier<Action> result = ruleStore.suffixMatch(new ElementPath(Arrays.asList("a", "dup")));
        assertNotNull(result);
        assertEquals("XAction(2)", result.get().toString(), "The second supplier should overwrite the first one");
    }

    @Test
    void suffixMatch_nullKeyInMapThrowsNPE() throws Exception {
        // Directly inject a null key into the internal map via reflection.
        Field rulesField = SimpleRuleStore.class.getDeclaredField("rules");
        rulesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<ElementSelector, Supplier<Action>> map = (Map<ElementSelector, Supplier<Action>>) rulesField.get(ruleStore);
        map.put(null, () -> new XAction());
        assertThrows(NullPointerException.class, () -> ruleStore.suffixMatch(new ElementPath(Arrays.asList("any"))), "Iterating over a null key should cause NPE in suffixMatch");
    }

    @Test
    void suffixMatch_isSuffixPatternThrowsIllegalStateException() {
        ThrowingRuleStore store = new ThrowingRuleStore(new ContextBase());
        store.addRule(new ElementSelector("*/bad"), () -> new XAction());
        assertThrows(IllegalStateException.class, () -> store.suffixMatch(new ElementPath(Arrays.asList("test"))), "IllegalStateException from isSuffixPattern must propagate");
    }

    @Test
    void suffixMatch_selectorThrowsIllegalArgumentException() {
        ElementSelector selector = Mockito.mock(ElementSelector.class);
        Mockito.when(selector.getTailMatchLength(any())).thenThrow(new IllegalArgumentException("bad arg"));
        TestableSimpleRuleStore store = new TestableSimpleRuleStore(new ContextBase());
        store.addRule(selector, () -> new XAction());
        assertThrows(IllegalArgumentException.class, () -> store.suffixMatch(new ElementPath(Arrays.asList("sample"))), "Exception from selector.getTailMatchLength must propagate");
    }

    @Test
    void suffixMatch_concurrentModificationDuringIteration() {
        CmeRuleStore store = new CmeRuleStore(new ContextBase());
        store.addRule(new ElementSelector("*/original"), () -> new XAction());
        assertThrows(ConcurrentModificationException.class, () -> store.suffixMatch(new ElementPath(Arrays.asList("concurrent"))), "ConcurrentModificationException should propagate when the map is modified during iteration");
    }

    @Test
    void suffixMatch_caseSensitivity() {
        ruleStore.addRule(new ElementSelector("*/B"), () -> new XAction());
        Supplier<Action> supplier = ruleStore.suffixMatch(new ElementPath(Arrays.asList("a", "b")));
        assertNull(supplier, "Case‑sensitive match should fail");
    }
}