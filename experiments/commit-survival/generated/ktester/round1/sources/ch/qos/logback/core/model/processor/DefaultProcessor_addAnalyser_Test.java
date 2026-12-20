package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DefaultProcessor_addAnalyser_Test {

    // ----- collaborators ----------------------------------------------------
    @Mock
    Context // mock of the Logback Context
    mockContext;

    // the class we are testing
    DefaultProcessor processor;

    // required for the constructor
    ModelInterpretationContext mic;

    // supplier that will be stored
    Supplier<ModelHandlerBase> dummySupplier;

    /**
     * Minimal concrete {@link Model} implementation for test purposes.
     */
    static class DummyModel extends Model {
        // No additional behaviour required.
    }

    /**
     * Minimal concrete {@link ModelHandlerBase} implementation for test purposes.
     */
    static class DummyHandler extends ModelHandlerBase {

        // ModelHandlerBase requires a Context in its constructor.
        // For the purpose of these tests the context is not used, so we
        // simply pass {@code null}.
        public DummyHandler() {
            super(null);
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // No‑op implementation for testing.
        }
    }

    /**
     * Another concrete {@link Model} implementation used for multi‑key tests.
     */
    static class AnotherModel extends Model {
        // No additional behaviour required.
    }

    /**
     * Second version of a handler – used to verify that a different supplier
     * replaces the previous one.
     */
    static class DummyHandlerV2 extends ModelHandlerBase {

        public DummyHandlerV2() {
            super(null);
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // No‑op implementation for testing.
        }
    }

    /**
     * Handler for {@link AnotherModel}.
     */
    static class AnotherHandler extends ModelHandlerBase {

        public AnotherHandler() {
            super(null);
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // No‑op implementation for testing.
        }
    }

    // Helper holder for the parameterised test
    private static class ArgumentsHolder {

        final Class<? extends Model> modelClass;

        final Supplier<ModelHandlerBase> supplier;

        final boolean modelClassIsNull;

        final boolean supplierIsNull;

        ArgumentsHolder(Class<? extends Model> modelClass, Supplier<ModelHandlerBase> supplier, boolean modelClassIsNull, boolean supplierIsNull) {
            this.modelClass = modelClass;
            this.supplier = supplier;
            this.modelClassIsNull = modelClassIsNull;
            this.supplierIsNull = supplierIsNull;
        }

        @Override
        public String toString() {
            return "modelClass=" + modelClass + ", supplierIsNull=" + supplierIsNull;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Build a real ModelInterpretationContext – it only needs a Context.
        mic = new ModelInterpretationContext(mockContext);
        // Create the processor instance under test.
        processor = new DefaultProcessor(mockContext, mic);
        // Prepare a simple supplier that returns a new DummyHandler each time.
        dummySupplier = DummyHandler::new;
    }

    // -----------------------------------------------------------------------
    static Stream<ArgumentsHolder> nullCasesProvider() {
        return Stream.of(new ArgumentsHolder(null, DummyHandler::new, true, false), new ArgumentsHolder(DummyModel.class, null, false, true), new ArgumentsHolder(null, null, true, true));
    }

    // -----------------------------------------------------------------------
    @Test
    @DisplayName("addAnalyser should store the supplied analyser for the given model class")
    void testAddAnalyserStoresSupplier() {
        // GIVEN – the internal map is initially empty
        assertTrue(processor.modelClassToDependencyAnalyserMap.isEmpty(), "Pre‑condition: the analyser map should be empty");
        // WHEN – we add an analyser for DummyModel
        processor.addAnalyser(DummyModel.class, dummySupplier);
        // THEN – the map contains exactly one entry with the correct key and value
        assertEquals(1, processor.modelClassToDependencyAnalyserMap.size(), "Exactly one analyser should have been registered");
        Supplier<ModelHandlerBase> storedSupplier = processor.modelClassToDependencyAnalyserMap.get(DummyModel.class);
        assertNotNull(storedSupplier, "A supplier must be stored for the model class");
        assertSame(dummySupplier, storedSupplier, "The stored supplier must be the same instance that was supplied");
    }

    @Test
    @DisplayName("addAnalyser overwrites an existing entry for the same model class")
    void testAddAnalyserOverridesExisting() {
        // GIVEN – an initial analyser is registered
        Supplier<ModelHandlerBase> firstSupplier = () -> new DummyHandler();
        processor.addAnalyser(DummyModel.class, firstSupplier);
        assertSame(firstSupplier, processor.modelClassToDependencyAnalyserMap.get(DummyModel.class));
        // WHEN – we register a second analyser for the same model class
        Supplier<ModelHandlerBase> secondSupplier = () -> new DummyHandler();
        processor.addAnalyser(DummyModel.class, secondSupplier);
        // THEN – the map still contains a single entry, now pointing to the second supplier
        assertEquals(1, processor.modelClassToDependencyAnalyserMap.size(), "Map size must remain one after overriding");
        assertSame(secondSupplier, processor.modelClassToDependencyAnalyserMap.get(DummyModel.class), "The supplier should have been replaced by the new one");
    }

    @Test
    @DisplayName("addAnalyser accepts a null modelClass key")
    void testAddAnalyserNullModelClass() {
        // WHEN – null key is provided
        processor.addAnalyser(null, dummySupplier);
        // THEN – map contains a null key mapping to the supplied supplier
        assertTrue(processor.modelClassToDependencyAnalyserMap.containsKey(null), "Map should contain a null key");
        assertSame(dummySupplier, processor.modelClassToDependencyAnalyserMap.get(null), "The supplier stored for null key must be the same instance");
    }

    @Test
    @DisplayName("addAnalyser accepts a null supplier value")
    void testAddAnalyserNullSupplier() {
        // WHEN – a null supplier is supplied
        processor.addAnalyser(DummyModel.class, null);
        // THEN – map contains the key with a null value
        assertTrue(processor.modelClassToDependencyAnalyserMap.containsKey(DummyModel.class), "Key should be present even when value is null");
        assertNull(processor.modelClassToDependencyAnalyserMap.get(DummyModel.class), "The stored value must be null");
    }

    @Test
    @DisplayName("addAnalyser accepts both parameters as null")
    void testAddAnalyserBothNull() {
        // WHEN – both arguments are null
        processor.addAnalyser(null, null);
        // THEN – map contains a null key with a null value
        assertTrue(processor.modelClassToDependencyAnalyserMap.containsKey(null), "Map must contain a null key");
        assertNull(processor.modelClassToDependencyAnalyserMap.get(null), "Value for null key must be null");
    }

    @Test
    @DisplayName("addAnalyser stores a supplier that returns null")
    void testAddAnalyserSupplierReturnsNull() {
        Supplier<ModelHandlerBase> returnsNull = () -> null;
        processor.addAnalyser(DummyModel.class, returnsNull);
        Supplier<ModelHandlerBase> stored = processor.modelClassToDependencyAnalyserMap.get(DummyModel.class);
        assertNotNull(stored, "Supplier instance itself must be stored");
        assertNull(stored.get(), "Calling get() on the stored supplier should return null");
    }

    @Test
    @DisplayName("addAnalyser stores a supplier that would throw when invoked")
    void testAddAnalyserSupplierThrowsException() {
        Supplier<ModelHandlerBase> throwingSupplier = () -> {
            throw new RuntimeException("boom");
        };
        // The method must not invoke the supplier, therefore no exception should be thrown here.
        assertDoesNotThrow(() -> processor.addAnalyser(DummyModel.class, throwingSupplier));
        Supplier<ModelHandlerBase> stored = processor.modelClassToDependencyAnalyserMap.get(DummyModel.class);
        assertSame(throwingSupplier, stored, "The exact supplier instance must be stored");
    }

    @Test
    @DisplayName("addAnalyser stores the same Supplier instance for different model classes")
    void testAddAnalyserSharedSupplierMultipleKeys() {
        Supplier<ModelHandlerBase> sharedSupplier = () -> new DummyHandler();
        processor.addAnalyser(DummyModel.class, sharedSupplier);
        processor.addAnalyser(AnotherModel.class, sharedSupplier);
        assertEquals(2, processor.modelClassToDependencyAnalyserMap.size(), "Map should contain two distinct keys");
        assertSame(sharedSupplier, processor.modelClassToDependencyAnalyserMap.get(DummyModel.class), "DummyModel should map to the shared supplier");
        assertSame(sharedSupplier, processor.modelClassToDependencyAnalyserMap.get(AnotherModel.class), "AnotherModel should map to the same shared supplier");
    }

    @Test
    @DisplayName("addAnalyser works with the base Model class as a key")
    void testAddAnalyserBaseModelClassKey() {
        Supplier<ModelHandlerBase> supplier = () -> new DummyHandler();
        processor.addAnalyser(Model.class, supplier);
        assertTrue(processor.modelClassToDependencyAnalyserMap.containsKey(Model.class), "Map must contain the Model.class key");
        assertSame(supplier, processor.modelClassToDependencyAnalyserMap.get(Model.class), "Stored supplier must match the supplied one");
    }

    @Test
    @DisplayName("addAnalyser can store two distinct model classes with their own suppliers")
    void testAddAnalyserTwoDistinctEntries() {
        Supplier<ModelHandlerBase> supplier1 = () -> new DummyHandler();
        Supplier<ModelHandlerBase> supplier2 = () -> new AnotherHandler();
        processor.addAnalyser(DummyModel.class, supplier1);
        processor.addAnalyser(AnotherModel.class, supplier2);
        assertEquals(2, processor.modelClassToDependencyAnalyserMap.size(), "Map size should be two after adding two distinct keys");
        assertSame(supplier1, processor.modelClassToDependencyAnalyserMap.get(DummyModel.class), "DummyModel must map to its supplier");
        assertSame(supplier2, processor.modelClassToDependencyAnalyserMap.get(AnotherModel.class), "AnotherModel must map to its supplier");
    }

    @ParameterizedTest(name = "{index} – modelClass={0}, supplierIsNull={2}")
    @MethodSource("nullCasesProvider")
    @DisplayName("addAnalyser parameterised null handling")
    void testAddAnalyserNullParameters(ArgumentsHolder holder) {
        // WHEN
        processor.addAnalyser(holder.modelClass, holder.supplier);
        // THEN – verify map state according to the supplied nulls
        assertTrue(processor.modelClassToDependencyAnalyserMap.containsKey(holder.modelClass), "Map must contain the provided key (even if null)");
        if (holder.supplierIsNull) {
            assertNull(processor.modelClassToDependencyAnalyserMap.get(holder.modelClass), "Stored value must be null when supplier is null");
        } else {
            assertSame(holder.supplier, processor.modelClassToDependencyAnalyserMap.get(holder.modelClass), "Stored supplier must be the same instance supplied");
        }
    }
}
