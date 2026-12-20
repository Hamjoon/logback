package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.*;
import static org.junit.jupiter.params.provider.ArgumentsProvider.*;
import static org.junit.jupiter.params.provider.ArgumentsSource.*;

@ExtendWith(MockitoExtension.class)
class DefaultProcessor_addAnalyser_Test {

    private Context context;

    private ModelInterpretationContext mic;

    private DefaultProcessor processor;

    /* --------------------------------------------------------------------- */
    private static class ArgumentsHolder {

        final Class<? extends Model> modelClass;

        final Supplier<ModelHandlerBase> supplier;

        final String description;

        ArgumentsHolder(Class<? extends Model> modelClass, Supplier<ModelHandlerBase> supplier, String description) {
            this.modelClass = modelClass;
            this.supplier = supplier;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    /* --------------------------------------------------------------------- */
    static class TestModel extends Model {
    }

    static class AnotherModel extends Model {
    }

    static class DummyModel extends Model {
    }

    static class DuplicateModel extends Model {
    }

    static class LazyModel extends Model {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a mock Context – the real Context has no behaviour needed for addAnalyser.
//         context = mock(Context.class);
        // Real ModelInterpretationContext can be used; it only stores the Context.
        mic = new ModelInterpretationContext(context);
        // Instantiate the class under test.
        processor = new DefaultProcessor(context, mic);
    }

    @AfterEach
    void teardownAfterEach() {
        context = null;
        mic = null;
        processor = null;
    }

    /**
     * Parameter provider for the basic functionality group.
     * Each element contains: model class, supplier mock, description.
     */
//     private static Stream<ArgumentsHolder> basicFunctionalityProvider() {
//         Supplier<ModelHandlerBase> testSupplier = mock(Supplier.class);
//         Supplier<ModelHandlerBase> anotherSupplier = mock(Supplier.class);
//         return Stream.of(new ArgumentsHolder(TestModel.class, testSupplier, "TestModel → testSupplier"), new ArgumentsHolder(AnotherModel.class, anotherSupplier, "AnotherModel → anotherSupplier"));
//     }

//     @Test
//     void addAnalyser_putsSupplierInMap() {
//         // GIVEN – a supplier that returns a mock ModelHandlerBase
//         @SuppressWarnings("unchecked")
//         Supplier<ModelHandlerBase> supplier = mock(Supplier.class);
//         ModelHandlerBase handler = mock(ModelHandlerBase.class);
//         when(supplier.get()).thenReturn(handler);
//         // WHEN – we add the analyser for the Model class
//         processor.addAnalyser(Model.class, supplier);
//         // THEN – the internal map must contain the entry
//         assertTrue(processor.modelClassToDependencyAnalyserMap.containsKey(Model.class), "Map should contain the Model class as a key");
//         assertEquals(supplier, processor.modelClassToDependencyAnalyserMap.get(Model.class), "The stored supplier must be the same as the one supplied");
//     }

//     @Test
//     void addAnalyser_overwritesExistingSupplier() {
//         // GIVEN – two different suppliers for the same model class
//         @SuppressWarnings("unchecked")
//         Supplier<ModelHandlerBase> firstSupplier = mock(Supplier.class);
//         @SuppressWarnings("unchecked")
//         Supplier<ModelHandlerBase> secondSupplier = mock(Supplier.class);
//         ModelHandlerBase firstHandler = mock(ModelHandlerBase.class);
//         ModelHandlerBase secondHandler = mock(ModelHandlerBase.class);
//         when(firstSupplier.get()).thenReturn(firstHandler);
//         when(secondSupplier.get()).thenReturn(secondHandler);
//         // first addition
//         processor.addAnalyser(Model.class, firstSupplier);
//         assertEquals(firstSupplier, processor.modelClassToDependencyAnalyserMap.get(Model.class), "First supplier should be stored");
//         // WHEN – we add another analyser for the same model class
//         processor.addAnalyser(Model.class, secondSupplier);
//         // THEN – the map entry must be replaced by the second supplier
//         assertEquals(secondSupplier, processor.modelClassToDependencyAnalyserMap.get(Model.class), "Second supplier should overwrite the first one");
//     }

    @ParameterizedTest(name = "{index} => {2}")
    @MethodSource("basicFunctionalityProvider")
    void addAnalyser_basicFunctionality(ArgumentsHolder holder) {
        // GIVEN – a supplier (already mocked) for a specific model class
        // WHEN – addAnalyser is called
        processor.addAnalyser(holder.modelClass, holder.supplier);
        // THEN – map contains the exact mapping
        assertTrue(processor.modelClassToDependencyAnalyserMap.containsKey(holder.modelClass), "Map should contain the key: " + holder.modelClass.getSimpleName());
        assertSame(holder.supplier, processor.modelClassToDependencyAnalyserMap.get(holder.modelClass), "Stored supplier must be the same instance supplied");
    }

//     @Test
//     void addAnalyser_multipleDistinctEntries_doNotInterfere() {
//         // GIVEN – two distinct model classes each with its own supplier
//         Supplier<ModelHandlerBase> supplier1 = mock(Supplier.class);
//         Supplier<ModelHandlerBase> supplier2 = mock(Supplier.class);
//         // WHEN – both are added
//         processor.addAnalyser(TestModel.class, supplier1);
//         processor.addAnalyser(AnotherModel.class, supplier2);
//         // THEN – both entries exist and are independent
//         assertEquals(2, processor.modelClassToDependencyAnalyserMap.size(), "Map should contain exactly two entries");
//         assertSame(supplier1, processor.modelClassToDependencyAnalyserMap.get(TestModel.class));
//         assertSame(supplier2, processor.modelClassToDependencyAnalyserMap.get(AnotherModel.class));
//     }

//     @Test
//     void addAnalyser_nullModelClass_isAccepted() {
//         // GIVEN – a valid supplier
//         Supplier<ModelHandlerBase> validSupplier = mock(Supplier.class);
//         // WHEN – null model class is supplied
//         processor.addAnalyser(null, validSupplier);
//         // THEN – map contains a null key pointing to the supplier
//         assertTrue(processor.modelClassToDependencyAnalyserMap.containsKey(null), "Map should contain a null key");
//         assertSame(validSupplier, processor.modelClassToDependencyAnalyserMap.get(null));
//     }

    @Test
    void addAnalyser_nullSupplier_isAccepted() {
        // GIVEN – a concrete model class
        Class<? extends Model> dummyModel = DummyModel.class;
        // WHEN – null supplier is supplied
        processor.addAnalyser(dummyModel, null);
        // THEN – map contains the key with a null value
        assertTrue(processor.modelClassToDependencyAnalyserMap.containsKey(dummyModel), "Map should contain the DummyModel key");
        assertNull(processor.modelClassToDependencyAnalyserMap.get(dummyModel), "The stored value for DummyModel should be null");
    }

//     @Test
//     void addAnalyser_duplicateKey_overwritesPreviousSupplier() {
//         // GIVEN – first supplier for DuplicateModel
//         Supplier<ModelHandlerBase> firstSupplier = mock(Supplier.class);
//         Supplier<ModelHandlerBase> secondSupplier = mock(Supplier.class);
//         processor.addAnalyser(DuplicateModel.class, firstSupplier);
//         assertSame(firstSupplier, processor.modelClassToDependencyAnalyserMap.get(DuplicateModel.class), "Initial mapping should be present");
//         // WHEN – second supplier with the same key is added
//         processor.addAnalyser(DuplicateModel.class, secondSupplier);
//         // THEN – the map now points to the second supplier
//         assertSame(secondSupplier, processor.modelClassToDependencyAnalyserMap.get(DuplicateModel.class), "Second supplier should have overwritten the first one");
//     }

//     @Test
//     void addAnalyser_supplierIsNotInvokedDuringRegistration() {
//         // GIVEN – a supplier that would throw if get() is called
//         Supplier<ModelHandlerBase> throwingSupplier = mock(Supplier.class);
//         when(throwingSupplier.get()).thenThrow(new RuntimeException("Supplier should not be invoked"));
//         // WHEN – we register the supplier (no get() call should happen)
//         processor.addAnalyser(LazyModel.class, throwingSupplier);
//         // THEN – map contains the supplier and no exception was thrown
//         assertSame(throwingSupplier, processor.modelClassToDependencyAnalyserMap.get(LazyModel.class), "Supplier should be stored even if it would throw on get()");
//         // Verify that get() was never called during addAnalyser
//         verify(throwingSupplier, never()).get();
//     }
}