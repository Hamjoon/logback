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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import java.lang.reflect.Field;
import ch.qos.logback.core.joran.event.SaxEvent;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_setImplicitActionSupplier_Test {

    // ---- collaborators -------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    RuleStore mockRuleStore;

    @Mock
    Attributes mockAttributes;

    // ---- system under test --------------------------------------------------
    SaxEventInterpreter interpreter;

    // ---- test fixtures ------------------------------------------------------
    Supplier<Action> implicitSupplier;

    Action implicitAction;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the mocks that are not created by @Mock annotation.
        MockitoAnnotations.openMocks(this);
        // Create a minimal list of SaxEvents – the interpreter does not use it
        // for the behaviour we are testing.
        List<SaxEvent> emptyEvents = new ArrayList<>();
        // Initialise the interpreter with the mocked Context, RuleStore and an
        // empty initial ElementPath.
        interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, new ElementPath(), emptyEvents);
        // Prepare a mock Action that will be supplied by the implicit supplier.
        implicitAction = mock(Action.class);
        implicitSupplier = mock(Supplier.class);
        // Use lenient stubbing because not every test needs these stubs.
        lenient().when(implicitSupplier.get()).thenReturn(implicitAction);
        // By default the RuleStore returns no matching actions.
        // The concrete method name in RuleStore is `matchActions(ElementPath)`.
        // We stub it to return null (no explicit actions) to force the interpreter
        // to fall back to the implicit supplier.
        lenient().when(mockRuleStore.matchActions(any(ElementPath.class))).thenReturn(null);
    }

    @Test
    void setImplicitActionSupplier_isUsedWhenNoExplicitRuleMatches() {
        // GIVEN – the interpreter is configured with an implicit action supplier
        interpreter.setImplicitActionSupplier(implicitSupplier);
        // WHEN – we ask the interpreter for an applicable action for a path that
        // has no explicit rule in the RuleStore
        // empty path is fine for the test
        ElementPath somePath = new ElementPath();
        Action result = interpreter.getApplicableAction(somePath, mockAttributes);
        // THEN – the interpreter should have consulted the implicit supplier
        // and returned the Action produced by it.
        assertNotNull(result, "Resulting Action should not be null");
        assertSame(implicitAction, result, "The Action returned must be the one supplied by the implicit supplier");
        verify(implicitSupplier, times(1)).get();
    }

    @Test
    void setImplicitActionSupplier_canBeReplaced() {
        // GIVEN – first supplier
        Supplier<Action> firstSupplier = mock(Supplier.class);
        Action firstAction = mock(Action.class);
        when(firstSupplier.get()).thenReturn(firstAction);
        interpreter.setImplicitActionSupplier(firstSupplier);
        // WHEN – request an action (first supplier should be used)
        Action firstResult = interpreter.getApplicableAction(new ElementPath(), mockAttributes);
        // THEN
        assertSame(firstAction, firstResult);
        verify(firstSupplier, times(1)).get();
        // GIVEN – second supplier replaces the first one
        Supplier<Action> secondSupplier = mock(Supplier.class);
        Action secondAction = mock(Action.class);
        when(secondSupplier.get()).thenReturn(secondAction);
        interpreter.setImplicitActionSupplier(secondSupplier);
        // WHEN – request an action again
        Action secondResult = interpreter.getApplicableAction(new ElementPath(), mockAttributes);
        // THEN – the new supplier is now used
        assertSame(secondAction, secondResult);
        verify(secondSupplier, times(1)).get();
        // The first supplier should not be invoked again.
        verifyNoMoreInteractions(firstSupplier);
    }

    /**
     * Verify that a non‑null Supplier passed to {@code setImplicitActionSupplier}
     * is stored unchanged in the private field {@code implicitActionSupplier}.
     */
    @Test
    void setImplicitActionSupplier_storesSuppliedInstance() throws Exception {
        // GIVEN – a supplier that returns a fresh NOPAction
        Supplier<Action> supplier = () -> new NOPAction();
        // WHEN
        interpreter.setImplicitActionSupplier(supplier);
        // THEN – use reflection to read the private field and compare references
        Field field = SaxEventInterpreter.class.getDeclaredField("implicitActionSupplier");
        field.setAccessible(true);
        Object stored = field.get(interpreter);
        assertSame(supplier, stored, "The implicitActionSupplier field must reference the supplied instance");
    }

    /**
     * Ensure that passing {@code null} clears the previously stored supplier.
     */
    @Test
    void setImplicitActionSupplier_nullClearsField() throws Exception {
        // GIVEN – first set a non‑null supplier
        Supplier<Action> first = () -> new NOPAction();
        interpreter.setImplicitActionSupplier(first);
        // sanity check
        Field field = SaxEventInterpreter.class.getDeclaredField("implicitActionSupplier");
        field.setAccessible(true);
        assertNotNull(field.get(interpreter), "Pre‑condition: field should be non‑null");
        // WHEN – set null
        interpreter.setImplicitActionSupplier(null);
        // THEN – field becomes null
        assertNull(field.get(interpreter), "The implicitActionSupplier field should be null after setting null");
    }

    /**
     * Confirm that {@code setImplicitActionSupplier} does **not** invoke the
     * supplied {@link Supplier}. The supplier is deliberately made to throw
     * an exception if its {@code get()} method is called.
     */
    @Test
    void setImplicitActionSupplier_doesNotInvokeSupplier() {
        // GIVEN – a mock supplier that throws when get() is called
        @SuppressWarnings("unchecked")
        Supplier<Action> dangerousSupplier = mock(Supplier.class);
        doThrow(new RuntimeException("Should not be called")).when(dangerousSupplier).get();
        // WHEN – call the setter (no exception should be propagated)
        assertDoesNotThrow(() -> interpreter.setImplicitActionSupplier(dangerousSupplier), "Setter must not invoke the supplier");
        // THEN – verify get() was never called
        verify(dangerousSupplier, never()).get();
    }

    /**
     * Verify that a second call to {@code setImplicitActionSupplier} overwrites
     * the previously stored supplier.
     */
    @Test
    void setImplicitActionSupplier_overwritesPreviousSupplier() throws Exception {
        // GIVEN – first supplier
        Supplier<Action> supplierA = () -> new NOPAction();
        interpreter.setImplicitActionSupplier(supplierA);
        // WHEN – second supplier replaces the first one
        Supplier<Action> supplierB = () -> new NOPAction();
        interpreter.setImplicitActionSupplier(supplierB);
        // THEN – the private field now references supplierB
        Field field = SaxEventInterpreter.class.getDeclaredField("implicitActionSupplier");
        field.setAccessible(true);
        Object stored = field.get(interpreter);
        assertSame(supplierB, stored, "After overwriting, the field must reference the second supplier");
        assertNotSame(supplierA, stored, "The first supplier should no longer be referenced");
    }
}
