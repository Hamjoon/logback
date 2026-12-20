package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import ch.qos.logback.core.joran.action.Action;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_getApplicableAction_Test {

    // -----------------------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    RuleStore mockRuleStore;

    @Mock
    Action // Action returned by RuleStore
    mockRuleAction;

    @Mock
    Action // Action supplied implicitly
    mockImplicitAction;

    @Mock
    Supplier<Action> // Supplier returned by RuleStore
    mockRuleSupplier;

    @Mock
    Supplier<Action> // Supplier set as implicit action supplier
    mockImplicitSupplier;

    @Mock
    Attributes // Attributes passed to the method
    mockAttributes;

    // -----------------------------------------------------------------------
    SaxEventInterpreter interpreter;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the interpreter with the mocked dependencies.
        // The constructor also needs an initial ElementPath and a list of SaxEvents.
        interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, new ElementPath(), new ArrayList<>());
        // Register the implicit action supplier that the interpreter will fall back to.
        interpreter.setImplicitActionSupplier(mockImplicitSupplier);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions to keep each test isolated.
        reset(mockContext, mockRuleStore, mockRuleAction, mockImplicitAction, mockRuleSupplier, mockImplicitSupplier, mockAttributes);
    }

    // -----------------------------------------------------------------------
    private static Stream<Arguments> nullParamProvider() {
        Attributes attrs = mock(Attributes.class);
        return Stream.of(Arguments.of(null, attrs), Arguments.of(new ElementPath(), null), Arguments.of(null, null));
    }

    @Test
    void getApplicableAction_whenRuleStoreMatches_returnsRuleAction() {
        // GIVEN
        when(mockRuleStore.matchActions(any(ElementPath.class))).thenReturn(mockRuleSupplier);
        when(mockRuleSupplier.get()).thenReturn(mockRuleAction);
        // WHEN
        Action result = interpreter.getApplicableAction(new ElementPath(), mockAttributes);
        // THEN
        assertSame(mockRuleAction, result, "The action returned should be the one supplied by RuleStore");
        verify(mockRuleStore).matchActions(any(ElementPath.class));
        verify(mockRuleSupplier).get();
        verify(mockRuleAction).setContext(mockContext);
        // Implicit supplier must NOT be consulted.
        verify(mockImplicitSupplier, never()).get();
    }

    @Test
    void getApplicableAction_whenRuleStoreDoesNotMatch_returnsImplicitAction() {
        // GIVEN
        when(mockRuleStore.matchActions(any(ElementPath.class))).thenReturn(null);
        when(mockImplicitSupplier.get()).thenReturn(mockImplicitAction);
        // WHEN
        Action result = interpreter.getApplicableAction(new ElementPath(), mockAttributes);
        // THEN
        assertSame(mockImplicitAction, result, "The action returned should be the implicit action");
        verify(mockRuleStore).matchActions(any(ElementPath.class));
        verify(mockImplicitSupplier).get();
        verify(mockImplicitAction).setContext(mockContext);
        // Ensure rule‑specific supplier was never used.
        verify(mockRuleSupplier, never()).get();
    }

    @Test
    void getApplicableAction_contextPropagation_isConsistent() {
        // GIVEN – ruleStore match
        when(mockRuleStore.matchActions(any(ElementPath.class))).thenReturn(mockRuleSupplier);
        when(mockRuleSupplier.get()).thenReturn(mockRuleAction);
        // WHEN
        Action result = interpreter.getApplicableAction(new ElementPath(), mockAttributes);
        // THEN
        assertSame(mockRuleAction, result);
        verify(mockRuleAction).setContext(mockContext);
        // GIVEN – fallback to implicit
        reset(mockRuleStore, mockRuleSupplier, mockRuleAction);
        when(mockRuleStore.matchActions(any(ElementPath.class))).thenReturn(null);
        when(mockImplicitSupplier.get()).thenReturn(mockImplicitAction);
        // WHEN
        Action result2 = interpreter.getApplicableAction(new ElementPath(), mockAttributes);
        // THEN
        assertSame(mockImplicitAction, result2);
        verify(mockImplicitAction).setContext(mockContext);
    }

    @Test
    void getApplicableAction_ruleStoreSupplierProvidesNull_throwsNPE() {
        // GIVEN
        when(mockRuleStore.matchActions(any(ElementPath.class))).thenReturn(mockRuleSupplier);
        // null Action
        when(mockRuleSupplier.get()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> interpreter.getApplicableAction(new ElementPath(), mockAttributes), "Calling setContext on a null Action should throw NPE");
        verify(mockRuleSupplier).get();
        // setContext must never be invoked because the Action is null
        verify(mockRuleAction, never()).setContext(any());
    }

    @Test
    void getApplicableAction_implicitSupplierProvidesNull_throwsNPE() {
        // GIVEN
        when(mockRuleStore.matchActions(any(ElementPath.class))).thenReturn(null);
        // null Action
        when(mockImplicitSupplier.get()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> interpreter.getApplicableAction(new ElementPath(), mockAttributes), "Calling setContext on a null implicit Action should throw NPE");
        verify(mockImplicitSupplier).get();
    }

    @Test
    void getApplicableAction_nullElementPath_isForwardedToRuleStore() {
        // GIVEN – ruleStore returns a supplier
        when(mockRuleStore.matchActions(isNull())).thenReturn(mockRuleSupplier);
        when(mockRuleSupplier.get()).thenReturn(mockRuleAction);
        // WHEN
        Action result = interpreter.getApplicableAction(null, mockAttributes);
        // THEN
        assertSame(mockRuleAction, result);
        verify(mockRuleStore).matchActions(isNull());
        verify(mockRuleAction).setContext(mockContext);
    }

    @Test
    void getApplicableAction_nullElementPath_fallbackToImplicit() {
        // GIVEN – ruleStore returns null for null elementPath
        when(mockRuleStore.matchActions(isNull())).thenReturn(null);
        when(mockImplicitSupplier.get()).thenReturn(mockImplicitAction);
        // WHEN
        Action result = interpreter.getApplicableAction(null, mockAttributes);
        // THEN
        assertSame(mockImplicitAction, result);
        verify(mockRuleStore).matchActions(isNull());
        verify(mockImplicitAction).setContext(mockContext);
    }

    @Test
    void getApplicableAction_nullAttributes_behavesLikeNonNull() {
        // GIVEN – ruleStore match
        when(mockRuleStore.matchActions(any(ElementPath.class))).thenReturn(mockRuleSupplier);
        when(mockRuleSupplier.get()).thenReturn(mockRuleAction);
        // WHEN
        Action result = interpreter.getApplicableAction(new ElementPath(), null);
        // THEN
        assertSame(mockRuleAction, result);
        verify(mockRuleAction).setContext(mockContext);
    }

    @Test
    void getApplicableAction_interpreterContextIsNull_passesNullToAction() {
        // GIVEN – set interpreter's context to null
        interpreter.context = null;
        when(mockRuleStore.matchActions(any(ElementPath.class))).thenReturn(mockRuleSupplier);
        when(mockRuleSupplier.get()).thenReturn(mockRuleAction);
        // WHEN
        Action result = interpreter.getApplicableAction(new ElementPath(), mockAttributes);
        // THEN
        assertSame(mockRuleAction, result);
        verify(mockRuleAction).setContext(null);
    }

    @Test
    void getApplicableAction_supplierInvokedExactlyOnce_ruleStorePath() {
        // GIVEN
        when(mockRuleStore.matchActions(any(ElementPath.class))).thenReturn(mockRuleSupplier);
        when(mockRuleSupplier.get()).thenReturn(mockRuleAction);
        // WHEN
        interpreter.getApplicableAction(new ElementPath(), mockAttributes);
        interpreter.getApplicableAction(new ElementPath(), mockAttributes);
        // THEN – each call should invoke its supplier once
        verify(mockRuleSupplier, times(2)).get();
    }

    @Test
    void getApplicableAction_supplierInvokedExactlyOnce_implicitPath() {
        // GIVEN – ruleStore returns null, so implicit supplier is used
        when(mockRuleStore.matchActions(any(ElementPath.class))).thenReturn(null);
        when(mockImplicitSupplier.get()).thenReturn(mockImplicitAction);
        // WHEN
        interpreter.getApplicableAction(new ElementPath(), mockAttributes);
        interpreter.getApplicableAction(new ElementPath(), mockAttributes);
        // THEN
        verify(mockImplicitSupplier, times(2)).get();
    }

    @Test
    void getApplicableAction_ruleStoreFieldIsNull_throwsNPE() throws Exception {
        // GIVEN – force ruleStore field to null via reflection
        java.lang.reflect.Field rsField = SaxEventInterpreter.class.getDeclaredField("ruleStore");
        rsField.setAccessible(true);
        rsField.set(interpreter, null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> interpreter.getApplicableAction(new ElementPath(), mockAttributes), "Calling matchActions on a null ruleStore should throw NPE");
    }

    @Test
    void getApplicableAction_implicitSupplierIsNull_throwsNPE() throws Exception {
        // GIVEN – make implicitActionSupplier null
        java.lang.reflect.Field impField = SaxEventInterpreter.class.getDeclaredField("implicitActionSupplier");
        impField.setAccessible(true);
        impField.set(interpreter, null);
        // ruleStore returns null to trigger fallback
        when(mockRuleStore.matchActions(any(ElementPath.class))).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> interpreter.getApplicableAction(new ElementPath(), mockAttributes), "Calling get() on a null implicitActionSupplier should throw NPE");
    }

    @Test
    void getApplicableAction_ruleStoreSupplierThrowsRuntimeException_propagates() {
        // GIVEN – ruleStore returns a supplier that throws
        when(mockRuleStore.matchActions(any(ElementPath.class))).thenReturn(mockRuleSupplier);
        when(mockRuleSupplier.get()).thenThrow(new RuntimeException("supplier failure"));
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> interpreter.getApplicableAction(new ElementPath(), mockAttributes));
        assertEquals("supplier failure", ex.getMessage());
    }

    @Test
    void getApplicableAction_applicableActionSupplierThrowsRuntimeException_propagates() {
        // GIVEN – ruleStore returns a supplier whose get() throws
        when(mockRuleStore.matchActions(any(ElementPath.class))).thenReturn(mockRuleSupplier);
        when(mockRuleSupplier.get()).thenThrow(new IllegalStateException("action creation failed"));
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> interpreter.getApplicableAction(new ElementPath(), mockAttributes));
        assertEquals("action creation failed", ex.getMessage());
    }

    @Test
    void getApplicableAction_implicitSupplierThrowsRuntimeException_propagates() {
        // GIVEN – ruleStore returns null, implicit supplier throws
        when(mockRuleStore.matchActions(any(ElementPath.class))).thenReturn(null);
        when(mockImplicitSupplier.get()).thenThrow(new RuntimeException("implicit failure"));
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> interpreter.getApplicableAction(new ElementPath(), mockAttributes));
        assertEquals("implicit failure", ex.getMessage());
    }

    @Test
    void getApplicableAction_actionSetContextThrowsException_propagates() {
        // GIVEN – ruleStore returns a valid action whose setContext throws
        when(mockRuleStore.matchActions(any(ElementPath.class))).thenReturn(mockRuleSupplier);
        when(mockRuleSupplier.get()).thenReturn(mockRuleAction);
        doThrow(new IllegalStateException("setContext failed")).when(mockRuleAction).setContext(any());
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> interpreter.getApplicableAction(new ElementPath(), mockAttributes));
        assertEquals("setContext failed", ex.getMessage());
    }

    @ParameterizedTest
    @MethodSource("nullParamProvider")
    void getApplicableAction_variousNullParameters_behaveConsistently(ElementPath ep, Attributes atts) {
        // GIVEN – ruleStore matches (non‑null supplier)
        when(mockRuleStore.matchActions(eq(ep))).thenReturn(mockRuleSupplier);
        when(mockRuleSupplier.get()).thenReturn(mockRuleAction);
        // WHEN
        Action result = interpreter.getApplicableAction(ep, atts);
        // THEN
        assertSame(mockRuleAction, result);
        verify(mockRuleAction).setContext(mockContext);
        verify(mockRuleSupplier).get();
    }
}
