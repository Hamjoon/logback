package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import org.junit.jupiter.api.*;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import static org.mockito.Mockito.*;
import java.util.ConcurrentModificationException;
import org.xml.sax.Attributes;
import java.util.HashMap;
import ch.qos.logback.core.joran.spi.ActionException;
// added
import static org.mockito.ArgumentMatchers.isNull;

@ExtendWith(MockitoExtension.class)
class SimpleRuleStore_fullPathMatch_Test {

    private SimpleRuleStore ruleStore;

    /**
     * Simple Action implementation used for verification.
     */
    static class DummyAction extends Action {

//         @Override
//         public void begin(InterpretationContext ec, String name, Attributes attributes) throws ActionException {
//             // no‑op
//         }

//         @Override
//         public void end(InterpretationContext ec, String name) throws ActionException {
//             // no‑op
//         }

//         @Override
//         public void finish(InterpretationContext ec) throws ActionException {
//             // no‑op
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // SimpleRuleStore requires a Context; ContextBase is a concrete implementation.
        ruleStore = new SimpleRuleStore(new ContextBase());
    }

    @Test
    void fullPathMatch_exactMatch_returnsSupplier() {
        // given
        ruleStore.addRule(new ElementSelector("a/b"), () -> new DummyAction());
        // when
        Supplier<Action> supplier = ruleStore.fullPathMatch(new ElementPath("a/b"));
        // then
        assertNotNull(supplier, "Supplier should be returned for exact match");
        assertTrue(supplier.get() instanceof DummyAction, "Returned Action should be DummyAction");
    }

    @Test
    void fullPathMatch_noMatch_returnsNull() {
        // given
        ruleStore.addRule(new ElementSelector("a/b"), () -> new DummyAction());
        // when
        Supplier<Action> supplier = ruleStore.fullPathMatch(new ElementPath("a/c"));
        // then
        assertNull(supplier, "Supplier should be null when no selector matches");
    }

    @Test
    void fullPathMatch_wildcardMatch_returnsSupplier() {
        // given
        ruleStore.addRule(new ElementSelector("*/b"), () -> new DummyAction());
        // when
        Supplier<Action> supplier = ruleStore.fullPathMatch(new ElementPath("x/b"));
        // then
        assertNotNull(supplier, "Supplier should be returned for wildcard match");
        assertTrue(supplier.get() instanceof DummyAction);
    }

    @Test
    void fullPathMatch_multipleRules_correctSupplierReturned() {
        // given two distinct selectors
        ruleStore.addRule(new ElementSelector("a/b"), () -> new DummyAction());
        ruleStore.addRule(new ElementSelector("*/c"), () -> new DummyAction());
        // when – path that matches the first selector
        Supplier<Action> supplier1 = ruleStore.fullPathMatch(new ElementPath("a/b"));
        // when – path that matches the second selector
        Supplier<Action> supplier2 = ruleStore.fullPathMatch(new ElementPath("x/c"));
        // then
        assertNotNull(supplier1, "First selector should match");
        assertNotNull(supplier2, "Second selector should match");
        assertTrue(supplier1.get() instanceof DummyAction);
        assertTrue(supplier2.get() instanceof DummyAction);
    }

    @Test
    void fullPathMatch_emptyStore_returnsNull() {
        // No rules added at all
        Supplier<Action> supplier = ruleStore.fullPathMatch(new ElementPath("any/path"));
        assertNull(supplier, "When no rules are present, fullPathMatch must return null");
    }

    @Test
    void fullPathMatch_matchingSelectorReturnsSupplier() {
        // Arrange
        ElementSelector selector = mock(ElementSelector.class);
        when(selector.fullPathMatch(any())).thenReturn(true);
        Supplier<Action> supplier = () -> new DummyAction();
        ruleStore.addRule(selector, supplier);
        // Act
        Supplier<Action> result = ruleStore.fullPathMatch(mock(ElementPath.class));
        // Assert
        assertSame(supplier, result, "The matching selector's supplier must be returned");
        verify(selector, times(1)).fullPathMatch(any());
    }

    @Test
    void fullPathMatch_noSelectorMatchesReturnsNull() {
        // Arrange
        ElementSelector selector = mock(ElementSelector.class);
        when(selector.fullPathMatch(any())).thenReturn(false);
        ruleStore.addRule(selector, () -> new DummyAction());
        // Act
        Supplier<Action> result = ruleStore.fullPathMatch(mock(ElementPath.class));
        // Assert
        assertNull(result, "When no selector matches, null must be returned");
        verify(selector, times(1)).fullPathMatch(any());
    }

    @Test
    void fullPathMatch_firstMatchingSelectorWins() {
        // Arrange
        ElementSelector first = mock(ElementSelector.class);
        ElementSelector second = mock(ElementSelector.class);
        when(first.fullPathMatch(any())).thenReturn(true);
        // second should never be called
        Supplier<Action> firstSupplier = () -> new DummyAction();
        Supplier<Action> secondSupplier = () -> new DummyAction();
        ruleStore.addRule(first, firstSupplier);
        ruleStore.addRule(second, secondSupplier);
        // Act
        Supplier<Action> result = ruleStore.fullPathMatch(mock(ElementPath.class));
        // Assert
        assertSame(firstSupplier, result, "First matching selector's supplier must be returned");
        verify(first, times(1)).fullPathMatch(any());
        verifyNoInteractions(second);
    }

    @Test
    void fullPathMatch_selectorInvokedExactlyOncePerVisitedEntry() {
        // Arrange 3 selectors: false, false, true
        ElementSelector s1 = mock(ElementSelector.class);
        ElementSelector s2 = mock(ElementSelector.class);
        ElementSelector s3 = mock(ElementSelector.class);
        when(s1.fullPathMatch(any())).thenReturn(false);
        when(s2.fullPathMatch(any())).thenReturn(false);
        when(s3.fullPathMatch(any())).thenReturn(true);
        Supplier<Action> supplier3 = () -> new DummyAction();
        ruleStore.addRule(s1, () -> new DummyAction());
        ruleStore.addRule(s2, () -> new DummyAction());
        ruleStore.addRule(s3, supplier3);
        // Act
        Supplier<Action> result = ruleStore.fullPathMatch(mock(ElementPath.class));
        // Assert
        assertSame(supplier3, result);
        verify(s1, times(1)).fullPathMatch(any());
        verify(s2, times(1)).fullPathMatch(any());
        verify(s3, times(1)).fullPathMatch(any());
    }

    @Test
    void fullPathMatch_nullSupplierReturnsNull() throws Exception {
        // Arrange: put a selector with a null supplier directly into the map via reflection
        ElementSelector selector = mock(ElementSelector.class);
        when(selector.fullPathMatch(any())).thenReturn(true);
        // Access private field 'rules'
        Field rulesField = SimpleRuleStore.class.getDeclaredField("rules");
        rulesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        HashMap<ElementSelector, Supplier<Action>> map = (HashMap<ElementSelector, Supplier<Action>>) rulesField.get(ruleStore);
        // explicit null supplier
        map.put(selector, null);
        // Act
        Supplier<Action> result = ruleStore.fullPathMatch(mock(ElementPath.class));
        // Assert
        assertNull(result, "When the stored supplier is null, the method must return null");
        verify(selector, times(1)).fullPathMatch(any());
    }

    @Test
    void fullPathMatch_selectorThrowsRuntimeExceptionPropagates() {
        // Arrange
        ElementSelector selector = mock(ElementSelector.class);
        when(selector.fullPathMatch(any())).thenThrow(new RuntimeException("boom"));
        ruleStore.addRule(selector, () -> new DummyAction());
        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ruleStore.fullPathMatch(mock(ElementPath.class)));
        assertEquals("boom", ex.getMessage());
        verify(selector, times(1)).fullPathMatch(any());
    }

    @Test
    void fullPathMatch_duplicateSelectorOverridesEarlier() {
        // Arrange
        ElementSelector selector = new ElementSelector("a/b");
        Supplier<Action> firstSupplier = () -> new DummyAction();
        Supplier<Action> secondSupplier = () -> new DummyAction();
        ruleStore.addRule(selector, firstSupplier);
        // overrides
        ruleStore.addRule(selector, secondSupplier);
        // Act
        Supplier<Action> result = ruleStore.fullPathMatch(new ElementPath("a/b"));
        // Assert
        assertSame(secondSupplier, result, "The later insertion must overwrite the earlier one");
    }

    @Test
    void fullPathMatch_elementPathNullReturnsNullWhenSelectorReturnsFalse() {
        // Arrange
        ElementSelector selector = mock(ElementSelector.class);
        when(selector.fullPathMatch(isNull())).thenReturn(false);
        ruleStore.addRule(selector, () -> new DummyAction());
        // Act
        Supplier<Action> result = ruleStore.fullPathMatch(null);
        // Assert
        assertNull(result);
        verify(selector, times(1)).fullPathMatch(isNull());
    }

    @Test
    void fullPathMatch_manyNonMatchingSelectorsThenMatch() {
        // Arrange 20 false selectors + 1 true selector
        List<ElementSelector> falseSelectors = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            ElementSelector s = mock(ElementSelector.class);
            when(s.fullPathMatch(any())).thenReturn(false);
            falseSelectors.add(s);
            ruleStore.addRule(s, () -> new DummyAction());
        }
        ElementSelector trueSelector = mock(ElementSelector.class);
        when(trueSelector.fullPathMatch(any())).thenReturn(true);
        Supplier<Action> trueSupplier = () -> new DummyAction();
        ruleStore.addRule(trueSelector, trueSupplier);
        // Act
        Supplier<Action> result = ruleStore.fullPathMatch(mock(ElementPath.class));
        // Assert
        assertSame(trueSupplier, result);
        // Verify each false selector called once
        for (ElementSelector s : falseSelectors) {
            verify(s, times(1)).fullPathMatch(any());
        }
        verify(trueSelector, times(1)).fullPathMatch(any());
    }

    @Test
    void fullPathMatch_nullSelectorKeyCausesNullPointerException() throws Exception {
        // Arrange: insert a null key into the internal map
        Field rulesField = SimpleRuleStore.class.getDeclaredField("rules");
        rulesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        HashMap<ElementSelector, Supplier<Action>> map = (HashMap<ElementSelector, Supplier<Action>>) rulesField.get(ruleStore);
        map.put(null, () -> new DummyAction());
        // Act & Assert
        assertThrows(NullPointerException.class, () -> ruleStore.fullPathMatch(mock(ElementPath.class)));
    }

    @Test
    void fullPathMatch_concurrentModificationThrowsConcurrentModificationException() {
        // Arrange: selector that adds a new rule during fullPathMatch
        ElementSelector mutatingSelector = mock(ElementSelector.class);
        when(mutatingSelector.fullPathMatch(any())).thenAnswer(invocation -> {
            // Mutate the rule store while iteration is in progress
            ruleStore.addRule(new ElementSelector("new/path"), () -> new DummyAction());
            return false;
        });
        ruleStore.addRule(mutatingSelector, () -> new DummyAction());
        // Adding another selector to ensure the iterator has more than one element
        ruleStore.addRule(new ElementSelector("dummy"), () -> new DummyAction());
        // Act & Assert
        assertThrows(ConcurrentModificationException.class, () -> ruleStore.fullPathMatch(mock(ElementPath.class)));
    }

    @Test
    void fullPathMatch_selectorThrowsIllegalArgumentExceptionPropagates() {
        // Arrange
        ElementSelector selector = mock(ElementSelector.class);
        when(selector.fullPathMatch(any())).thenThrow(new IllegalArgumentException("bad arg"));
        ruleStore.addRule(selector, () -> new DummyAction());
        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ruleStore.fullPathMatch(mock(ElementPath.class)));
        assertEquals("bad arg", ex.getMessage());
        verify(selector, times(1)).fullPathMatch(any());
    }
}