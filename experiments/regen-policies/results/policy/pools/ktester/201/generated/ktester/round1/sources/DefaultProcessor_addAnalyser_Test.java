import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.function.Supplier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import java.lang.reflect.Field;
import java.util.Map;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelHandlerBase;

@ExtendWith(MockitoExtension.class)
class DefaultProcessor_addAnalyser_Test {

    // mocked Context – no real behaviour needed
    @Mock
    Context mockContext;

    // real MIC – it only needs a Context instance
    ModelInterpretationContext mic;

    // the class under test
    DefaultProcessor processor;

    /* --------------------------------------------------------------------- */
    static class ModelA extends Model {
    }

    static class ModelB extends Model {
    }

    /**
     * Simple {@link Model} implementation for test purposes.
     */
    private static class DummyModel extends Model {
    }

    private static class AnotherModel extends Model {
    }

    private static class ModelC extends Model {
    }

    private static class LambdaModel extends Model {
    }

    private static class ExceptionModel extends Model {
    }

    /**
     * Minimal {@link ModelHandlerBase} implementation – the abstract
     * {@code handle} method is a no‑op.
     */
    private static class DummyHandler extends ModelHandlerBase {

        /**
         * Create a handler without a real {@link Context}.
         */
        public DummyHandler() {
            // The superclass requires a Context; passing {@code null} is sufficient for the tests.
            super(null);
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // no‑op for testing
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Build a real ModelInterpretationContext that uses the mocked Context
        mic = new ModelInterpretationContext(mockContext);
        // Create the DefaultProcessor instance under test
        processor = new DefaultProcessor(mockContext, mic);
    }

    @Test
    void addAnalyser_storesSupplierInMap() {
        // GIVEN
        @SuppressWarnings("unchecked")
        Supplier<ModelHandlerBase> analyserSupplier = mock(Supplier.class);
        ModelHandlerBase dummyHandler = mock(ModelHandlerBase.class);
        when(analyserSupplier.get()).thenReturn(dummyHandler);
        // WHEN
        processor.addAnalyser(DummyModel.class, analyserSupplier);
        // THEN
        Map<Class<? extends Model>, Supplier<ModelHandlerBase>> map = getAnalyserMap();
        assertTrue(map.containsKey(DummyModel.class), "The map should contain the supplied model class as a key");
        assertSame(analyserSupplier, map.get(DummyModel.class), "The stored supplier must be the same instance that was supplied");
        assertEquals(1, map.size(), "Map size must be 1 after a single insertion");
    }

    @Test
    void addAnalyser_overwritesExistingSupplier() {
        // GIVEN
        @SuppressWarnings("unchecked")
        Supplier<ModelHandlerBase> firstSupplier = mock(Supplier.class);
        @SuppressWarnings("unchecked")
        Supplier<ModelHandlerBase> secondSupplier = mock(Supplier.class);
        processor.addAnalyser(ModelA.class, firstSupplier);
        Map<Class<? extends Model>, Supplier<ModelHandlerBase>> map = getAnalyserMap();
        assertSame(firstSupplier, map.get(ModelA.class), "Pre‑condition: first supplier must be stored");
        // WHEN
        processor.addAnalyser(ModelA.class, secondSupplier);
        // THEN
        assertEquals(1, map.size(), "Map size must remain 1 after overwriting the existing entry");
        assertSame(secondSupplier, map.get(ModelA.class), "The supplier should be replaced by the second one");
    }

    @Test
    void addAnalyser_allowsMultipleDifferentModelClasses() {
        // GIVEN
        @SuppressWarnings("unchecked")
        Supplier<ModelHandlerBase> supplierA = mock(Supplier.class);
        @SuppressWarnings("unchecked")
        Supplier<ModelHandlerBase> supplierB = mock(Supplier.class);
        // WHEN
        processor.addAnalyser(ModelA.class, supplierA);
        processor.addAnalyser(ModelB.class, supplierB);
        // THEN
        Map<Class<? extends Model>, Supplier<ModelHandlerBase>> map = getAnalyserMap();
        assertEquals(2, map.size(), "Map must contain two distinct entries");
        assertSame(supplierA, map.get(ModelA.class));
        assertSame(supplierB, map.get(ModelB.class));
    }

    @Test
    void addAnalyser_allowsNullSupplier() {
        // GIVEN
        Supplier<ModelHandlerBase> nullSupplier = null;
        // WHEN
        processor.addAnalyser(AnotherModel.class, nullSupplier);
        // THEN
        Map<Class<? extends Model>, Supplier<ModelHandlerBase>> map = getAnalyserMap();
        assertTrue(map.containsKey(AnotherModel.class), "Map should contain the key even when the supplier is null");
        assertNull(map.get(AnotherModel.class), "Stored value must be null");
        assertEquals(1, map.size(), "Map size should increase by 1");
    }

    @Test
    void addAnalyser_allowsNullModelClassKey() {
        // GIVEN
        @SuppressWarnings("unchecked")
        Supplier<ModelHandlerBase> supplier = mock(Supplier.class);
        // WHEN
        processor.addAnalyser(null, supplier);
        // THEN
        Map<Class<? extends Model>, Supplier<ModelHandlerBase>> map = getAnalyserMap();
        assertTrue(map.containsKey(null), "HashMap permits a null key and it should be present");
        assertSame(supplier, map.get(null));
        assertEquals(1, map.size(), "Map size should increase by 1");
    }

    @Test
    void addAnalyser_nullKeyAndNullSupplier() {
        // GIVEN
        Supplier<ModelHandlerBase> nullSupplier = null;
        // WHEN
        processor.addAnalyser(null, nullSupplier);
        // THEN
        Map<Class<? extends Model>, Supplier<ModelHandlerBase>> map = getAnalyserMap();
        assertTrue(map.containsKey(null), "Map must contain a null key");
        assertNull(map.get(null), "The value for the null key must also be null");
        assertEquals(1, map.size(), "Map size should be 1 after inserting a null‑key/null‑value entry");
    }

    @Test
    void addAnalyser_idempotentSameSupplier() {
        // GIVEN
        @SuppressWarnings("unchecked")
        Supplier<ModelHandlerBase> supplier = mock(Supplier.class);
        processor.addAnalyser(ModelA.class, supplier);
        Map<Class<? extends Model>, Supplier<ModelHandlerBase>> map = getAnalyserMap();
        assertEquals(1, map.size(), "Pre‑condition: map size is 1 after first insertion");
        // WHEN – add the same key/supplier again
        processor.addAnalyser(ModelA.class, supplier);
        // THEN
        assertEquals(1, map.size(), "Map size must remain 1 when the same entry is added again");
        assertSame(supplier, map.get(ModelA.class), "Stored supplier reference must be unchanged");
    }

    @Test
    void addAnalyser_multipleDistinctModelClasses() {
        // GIVEN
        @SuppressWarnings("unchecked")
        Supplier<ModelHandlerBase> supplierA = mock(Supplier.class);
        @SuppressWarnings("unchecked")
        Supplier<ModelHandlerBase> supplierB = mock(Supplier.class);
        @SuppressWarnings("unchecked")
        Supplier<ModelHandlerBase> supplierC = mock(Supplier.class);
        // WHEN
        processor.addAnalyser(ModelA.class, supplierA);
        processor.addAnalyser(ModelB.class, supplierB);
        processor.addAnalyser(ModelC.class, supplierC);
        // THEN
        Map<Class<? extends Model>, Supplier<ModelHandlerBase>> map = getAnalyserMap();
        assertEquals(3, map.size(), "Map size must be 3 after three distinct insertions");
        assertSame(supplierA, map.get(ModelA.class));
        assertSame(supplierB, map.get(ModelB.class));
        assertSame(supplierC, map.get(ModelC.class));
    }

    @Test
    void addAnalyser_lambdaSupplierIsStored() {
        // GIVEN
        Supplier<ModelHandlerBase> lambdaSupplier = () -> new DummyHandler();
        // WHEN
        processor.addAnalyser(LambdaModel.class, lambdaSupplier);
        // THEN
        Map<Class<? extends Model>, Supplier<ModelHandlerBase>> map = getAnalyserMap();
        assertTrue(map.containsKey(LambdaModel.class), "Map must contain the lambda‑provided key");
        assertSame(lambdaSupplier, map.get(LambdaModel.class), "The stored supplier must be the exact lambda instance supplied");
        assertEquals(1, map.size(), "Map size should increase by 1");
    }

    @Test
    void addAnalyser_supplierThatThrowsIsNotInvoked() {
        // GIVEN
        Supplier<ModelHandlerBase> throwingSupplier = () -> {
            throw new RuntimeException("boom");
        };
        // WHEN – we only register the supplier; we do NOT call get()
        processor.addAnalyser(ExceptionModel.class, throwingSupplier);
        // THEN – no exception should have been thrown during registration
        Map<Class<? extends Model>, Supplier<ModelHandlerBase>> map = getAnalyserMap();
        assertTrue(map.containsKey(ExceptionModel.class), "Map must contain the key even if the supplier throws on get()");
        assertSame(throwingSupplier, map.get(ExceptionModel.class), "The stored supplier must be the one that throws");
        assertEquals(1, map.size(), "Map size should be 1 after insertion");
    }

    /**
     * Retrieves the internal map via reflection (the field is package‑private).
     */
    @SuppressWarnings("unchecked")
    private Map<Class<? extends Model>, Supplier<ModelHandlerBase>> getAnalyserMap() {
        try {
            Field f = DefaultProcessor.class.getDeclaredField("modelClassToDependencyAnalyserMap");
            f.setAccessible(true);
            return (Map<Class<? extends Model>, Supplier<ModelHandlerBase>>) f.get(processor);
        } catch (Exception e) {
            throw new AssertionError("Unable to access modelClassToDependencyAnalyserMap", e);
        }
    }
}
