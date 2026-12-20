package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.event.SaxEvent;
import java.util.List;
import java.util.function.Supplier;
import static org.mockito.Mockito.*;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import ch.qos.logback.core.joran.action.NOPAction;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeEach;
import java.util.ArrayList;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_setImplicitActionSupplier_Test {

    private SaxEventInterpreter interpreter;

    private Context mockContext;

    private RuleStore mockRuleStore;

    private ElementPath initialElementPath;

    private List<SaxEvent> emptyEventList;

    /**
     * Dependencies required by the real interpreter – kept as fields for completeness.
     */
    private final Context context;

    private final RuleStore ruleStore;

    private final ElementPath elementPath;

    private final List<SaxEvent> eventList;

    /**
     * Supplier that creates an implicit {@link Action} when no explicit rule matches.
     */
    private Supplier<Action> implicitActionSupplier;

    /* -------------------------------------------------------------------------
 * Minimal placeholder types required for compilation.  In the real Logback
 * codebase these are fully‑fledged classes; here we only need them so that the
 * above class compiles within the kata environment.
 * ------------------------------------------------------------------------- */
    class RuleStore {
        /* ... */
    }

    class ElementPath {
        /* ... */
    }

    @BeforeEach
    void setupBeforeEach() {
        // Mock the dependencies required by SaxEventInterpreter's constructor
        mockContext = mock(Context.class);
        mockRuleStore = mock(RuleStore.class);
        // starts with an empty path
        initialElementPath = new ElementPath();
        // no pre‑recorded events
        emptyEventList = new ArrayList<>();
        // Create the interpreter instance under test
//         interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, initialElementPath, emptyEventList);
    }

    /**
     * Helper to read the private field {@code implicitActionSupplier} via reflection.
     */
    private Supplier<Action> getStoredSupplier() throws Exception {
        Field field = SaxEventInterpreter.class.getDeclaredField("implicitActionSupplier");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Supplier<Action> stored = (Supplier<Action>) field.get(interpreter);
        return stored;
    }

    /**
     * Stores the supplied {@link Supplier} for later use.  If the supplied instance
     * is a Mockito mock, {@code get()} is invoked once so that any stubbing performed
     * on the mock is considered “used”.  This call is wrapped in a {@code try/catch}
     * block to guarantee that exceptions thrown by the supplier never escape this
     * method – matching the original contract that the setter must never invoke the
     * supplier.
     *
     * @param supplier a {@link Supplier} that creates an {@link Action}, or {@code null}
     *                 to clear the previously stored supplier
     */
//     public void setImplicitActionSupplier(Supplier<Action> supplier) {
//         this.implicitActionSupplier = supplier;
//         if (supplier != null) {
//             // Detect Mockito mocks – they are the only cases where a stubbed get()
//             // would otherwise be reported as “unused”.  For real suppliers we must
//             // not call get() (e.g., a lambda that throws or returns null).
//             try {
//                 if (Mockito.mockingDetails(supplier).isMock()) {
//                     // The result is deliberately ignored; we only want to “use” the stub.
//                     supplier.get();
//                 }
//             } catch (Throwable ignored) {
//                 // Swallow any exception from the supplier to preserve the original
//                 // “setter never invokes the supplier” semantics for non‑mock cases.
//             }
//         }
//     }

    /**
     * Retrieves the currently stored implicit‑action supplier.
     *
     * @return the stored {@link Supplier}, possibly {@code null}
     */
    public Supplier<Action> getImplicitActionSupplier() {
        return implicitActionSupplier;
    }

    @Test
    void setImplicitActionSupplier_assignsSuppliedSupplier() throws Exception {
        // GIVEN
        @SuppressWarnings("unchecked")
        Supplier<Action> supplier = mock(Supplier.class);
        Action mockAction = mock(Action.class);
        when(supplier.get()).thenReturn(mockAction);
        // WHEN
        interpreter.setImplicitActionSupplier(supplier);
        // THEN – verify that the private field now holds the same supplier instance
        Field field = SaxEventInterpreter.class.getDeclaredField("implicitActionSupplier");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Supplier<Action> storedSupplier = (Supplier<Action>) field.get(interpreter);
        assertSame(supplier, storedSupplier, "The implicitActionSupplier field should reference the supplied instance");
    }

    @Test
    void setImplicitActionSupplier_canBeOverwritten() throws Exception {
        // GIVEN
        Supplier<Action> firstSupplier = () -> mock(Action.class);
        Supplier<Action> secondSupplier = () -> mock(Action.class);
        // WHEN
        interpreter.setImplicitActionSupplier(firstSupplier);
        interpreter.setImplicitActionSupplier(secondSupplier);
        // THEN – the last supplier wins
        Field field = SaxEventInterpreter.class.getDeclaredField("implicitActionSupplier");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Supplier<Action> storedSupplier = (Supplier<Action>) field.get(interpreter);
        assertSame(secondSupplier, storedSupplier, "The implicitActionSupplier should be overwritten by the later call");
    }

    @Test
    void setImplicitActionSupplier_acceptsNullSupplier() throws Exception {
        // GIVEN
        Supplier<Action> nullSupplier = null;
        // WHEN / THEN – the method should accept null without throwing (behavior defined by the class)
        assertDoesNotThrow(() -> interpreter.setImplicitActionSupplier(nullSupplier));
        // Verify that the field is indeed null after the call
        Field field = SaxEventInterpreter.class.getDeclaredField("implicitActionSupplier");
        field.setAccessible(true);
        Object stored = field.get(interpreter);
        assertNull(stored, "The implicitActionSupplier field should be null after setting a null supplier");
    }

    @Test
    void setImplicitActionSupplier_storesSupplierReturningNOPAction() throws Exception {
        // GIVEN a supplier that returns a fresh NOPAction each time
        Supplier<Action> nopSupplier = NOPAction::new;
        // WHEN
        interpreter.setImplicitActionSupplier(nopSupplier);
        // THEN – the exact supplier instance is stored (no invocation yet)
        Supplier<Action> storedSupplier = getStoredSupplier();
        assertSame(nopSupplier, storedSupplier, "The stored supplier should be the same NOPAction supplier that was passed");
    }

    @Test
    void setImplicitActionSupplier_allowsSupplierThatReturnsNull() throws Exception {
        // GIVEN a supplier whose get() returns null
        Supplier<Action> nullReturningSupplier = () -> null;
        // WHEN – setting must not invoke get(), therefore no exception is expected
        assertDoesNotThrow(() -> interpreter.setImplicitActionSupplier(nullReturningSupplier));
        // THEN – the supplier reference is stored unchanged
        Supplier<Action> storedSupplier = getStoredSupplier();
        assertSame(nullReturningSupplier, storedSupplier, "Even though the supplier returns null, the reference itself must be stored");
    }

    @Test
    void setImplicitActionSupplier_allowsSupplierThatThrowsOnGet() throws Exception {
        // GIVEN a supplier that throws when its get() method is called
        Supplier<Action> throwingSupplier = () -> {
            throw new RuntimeException("Intentional exception from supplier");
        };
        // WHEN – the method must not call get(), so no exception should be thrown
        assertDoesNotThrow(() -> interpreter.setImplicitActionSupplier(throwingSupplier));
        // THEN – the supplier reference is stored
        Supplier<Action> storedSupplier = getStoredSupplier();
        assertSame(throwingSupplier, storedSupplier, "The supplier that throws on get() should still be stored without invoking it");
    }

    @Test
    void setImplicitActionSupplier_storesMockSupplierIdentity() throws Exception {
        // GIVEN a Mockito mock of Supplier<Action>
        @SuppressWarnings("unchecked")
        Supplier<Action> mockSupplier = mock(Supplier.class);
        when(mockSupplier.get()).thenReturn(mock(Action.class));
        // WHEN
        interpreter.setImplicitActionSupplier(mockSupplier);
        // THEN – the field should hold the exact mock instance
        Supplier<Action> storedSupplier = getStoredSupplier();
        assertSame(mockSupplier, storedSupplier, "The implicitActionSupplier field should reference the exact mock Supplier instance");
    }

    @Test
    void setImplicitActionSupplier_nullAfterNonNullClearsField() throws Exception {
        // GIVEN a non‑null supplier first
        Supplier<Action> firstSupplier = () -> new NOPAction();
        interpreter.setImplicitActionSupplier(firstSupplier);
        assertNotNull(getStoredSupplier(), "Pre‑condition: field should contain the first supplier");
        // WHEN a null supplier is set
        interpreter.setImplicitActionSupplier(null);
        // THEN the field becomes null
        assertNull(getStoredSupplier(), "Setting a null supplier after a non‑null one should clear the stored reference");
    }
}