package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.RuleStore;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_setConfiguratorSupplier_Test {

    @Mock
    Context mockContext;

    @Mock
    Supplier<GenericXMLConfigurator> mockSupplier;

    private ModelInterpretationContext mic;

    /**
     * Custom subclass used to verify that a supplier returning a subclass of
     * {@link GenericXMLConfigurator} is accepted.
     */
    static class CustomXMLConfigurator extends GenericXMLConfigurator {

        // Minimal implementation required to make the class concrete
        @Override
        public void setImplicitRuleSupplier(SaxEventInterpreter implicitRuleSupplier) {
            // No‑op – behaviour not needed for the tests
        }

        @Override
        public void addElementSelectorAndActionAssociations(RuleStore ruleStore) {
            // No‑op – behaviour not needed for the tests
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid cross‑test interference
        mic = new ModelInterpretationContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the GC in large test suites
        mic = null;
    }

    @Test
    void setConfiguratorSupplier_assignsSupplier() {
        // GIVEN – a fresh ModelInterpretationContext (created in @BeforeEach)
        // WHEN
        mic.setConfiguratorSupplier(mockSupplier);
        // THEN
        Supplier<? extends GenericXMLConfigurator> retrieved = mic.getConfiguratorSupplier();
        assertSame(mockSupplier, retrieved, "The supplier returned by getConfiguratorSupplier() should be the same instance that was set");
    }

    @Test
    void setConfiguratorSupplier_allowsNull() {
        // GIVEN – a fresh ModelInterpretationContext (created in @BeforeEach)
        // WHEN
        mic.setConfiguratorSupplier(null);
        // THEN
        assertNull(mic.getConfiguratorSupplier(), "When a null supplier is set, getConfiguratorSupplier() should return null");
    }

    @Test
    void setConfiguratorSupplier_supplierThatThrowsOnGet_isStoredWithoutInvocation() {
        // GIVEN – a supplier that throws when its get() method is called
        Supplier<GenericXMLConfigurator> throwingSupplier = () -> {
            throw new RuntimeException("supplier failure");
        };
        // WHEN – we set the supplier (the method must NOT invoke get())
        mic.setConfiguratorSupplier(throwingSupplier);
        // THEN – the supplier is stored unchanged
        Supplier<? extends GenericXMLConfigurator> stored = mic.getConfiguratorSupplier();
        assertSame(throwingSupplier, stored, "The throwing supplier must be stored unchanged");
        // AND – invoking get() later produces the expected exception
        RuntimeException ex = assertThrows(RuntimeException.class, stored::get, "Calling get() on the stored supplier should re‑throw the RuntimeException");
        assertEquals("supplier failure", ex.getMessage());
    }

    @Test
    void setConfiguratorSupplier_replacesExistingSupplier() {
        // GIVEN – first supplier
        Supplier<GenericXMLConfigurator> first = () -> new CustomXMLConfigurator();
        mic.setConfiguratorSupplier(first);
        assertSame(first, mic.getConfiguratorSupplier(), "First supplier should be stored");
        // WHEN – a second, different supplier is set
        Supplier<GenericXMLConfigurator> second = () -> new CustomXMLConfigurator();
        mic.setConfiguratorSupplier(second);
        // THEN – the field now holds the second supplier
        assertSame(second, mic.getConfiguratorSupplier(), "Second supplier should overwrite the first one");
    }

    @Test
    void setConfiguratorSupplier_supplierReturningSubclass_isAccepted() {
        // GIVEN – a supplier that creates a subclass instance
        Supplier<GenericXMLConfigurator> subclassSupplier = CustomXMLConfigurator::new;
        // WHEN
        mic.setConfiguratorSupplier(subclassSupplier);
        // THEN – the supplier is stored and produces the correct type when invoked
        Supplier<? extends GenericXMLConfigurator> stored = mic.getConfiguratorSupplier();
        assertSame(subclassSupplier, stored, "Supplier returning a subclass must be stored unchanged");
        // should not throw
        GenericXMLConfigurator cfg = stored.get();
        assertTrue(cfg instanceof CustomXMLConfigurator, "The configurator returned by the supplier must be an instance of CustomXMLConfigurator");
    }

    @Test
    void setConfiguratorSupplier_supplierReturningNull_isStored() {
        // GIVEN – a supplier that returns null
        Supplier<GenericXMLConfigurator> nullReturningSupplier = () -> null;
        // WHEN
        mic.setConfiguratorSupplier(nullReturningSupplier);
        // THEN – the supplier itself is stored
        Supplier<? extends GenericXMLConfigurator> stored = mic.getConfiguratorSupplier();
        assertSame(nullReturningSupplier, stored, "The null‑returning supplier must be stored unchanged");
        // AND – invoking get() yields null without throwing
        assertNull(stored.get(), "Calling get() on the stored supplier should return null");
    }

    @Test
    void setConfiguratorSupplier_sequentialNullAndNonNullSuppliers_behaveAsExpected() {
        // FIRST CALL – set null
        mic.setConfiguratorSupplier(null);
        assertNull(mic.getConfiguratorSupplier(), "After setting null, the supplier should be null");
        // SECOND CALL – set a real supplier
        Supplier<GenericXMLConfigurator> realSupplier = () -> new CustomXMLConfigurator();
        mic.setConfiguratorSupplier(realSupplier);
        assertSame(realSupplier, mic.getConfiguratorSupplier(), "After setting a non‑null supplier, it should be stored");
    }

    @Test
    void setConfiguratorSupplier_mockSupplier_noInteractionOccurs() {
        // GIVEN – a Mockito mock of Supplier<GenericXMLConfigurator>
        // (mockSupplier is injected by Mockito)
        // WHEN – set the mock supplier
        mic.setConfiguratorSupplier(mockSupplier);
        // THEN – the same mock instance is stored
        Supplier<? extends GenericXMLConfigurator> stored = mic.getConfiguratorSupplier();
        assertSame(mockSupplier, stored, "The mock supplier should be stored unchanged");
        // AND – verify that no method on the mock was called during setConfiguratorSupplier
        verifyNoInteractions(mockSupplier);
    }
}
