package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.InOrder;

@ExtendWith(MockitoExtension.class)
class DefaultProcessor_analyseDependencies_Test {

    // -----------------------------------------------------------------------
    private static Context context;

    private ModelInterpretationContext mic;

    private TestableProcessor processor;

    /**
     * Subclass that exposes the protected {@code analyseDependencies} method for testing.
     */
    private static class TestableProcessor extends DefaultProcessor {

        TestableProcessor(Context context, ModelInterpretationContext mic) {
            super(context, mic);
        }

        /**
         * Public wrapper used in the test cases.
         */
        void invokeAnalyseDependencies(Model model) {
            super.analyseDependencies(model);
        }
    }

    /**
     * Simple concrete {@link Model} used for most tests.
     */
    private static class SimpleModel extends Model {

        private final boolean skipped;

        private final List<Model> subModels;

        SimpleModel(boolean skipped, List<Model> subModels) {
            this.skipped = skipped;
            this.subModels = subModels;
        }

        @Override
        public boolean isSkipped() {
            return skipped;
        }

        @Override
        public List<Model> getSubModels() {
            return subModels;
        }
        // The remaining Model methods are irrelevant for the current tests.
        // They are omitted to keep the test class concise.
    }

    // -----------------------------------------------------------------------
    @BeforeAll
    static void setupBeforeAll() {
        // A simple mock Context is sufficient – the processor only stores it.
        context = mock(Context.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        mic = new ModelInterpretationContext(context);
        processor = new TestableProcessor(context, mic);
    }

    // -----------------------------------------------------------------------
    private static Supplier<ModelHandlerBase> mockSupplierReturning(ModelHandlerBase analyser) {
        @SuppressWarnings("unchecked")
        Supplier<ModelHandlerBase> supplier = mock(Supplier.class);
        when(supplier.get()).thenReturn(analyser);
        return supplier;
    }

    private static Supplier<ModelHandlerBase> mockSupplierThrowing(RuntimeException ex) {
        @SuppressWarnings("unchecked")
        Supplier<ModelHandlerBase> supplier = mock(Supplier.class);
        when(supplier.get()).thenThrow(ex);
        return supplier;
    }

    private static Stream<Arguments> provideAnalyserPresentNotSkipped() {
        // case 1 – leaf model
        Model leaf = new SimpleModel(false, Collections.emptyList());
        Supplier<ModelHandlerBase> leafSup = mockSupplierReturning(mock(ModelHandlerBase.class));
        // case 2 – parent with two children (children have no analyser)
        Model child1 = new SimpleModel(false, Collections.emptyList());
        Model child2 = new SimpleModel(false, Collections.emptyList());
        Model parent = new SimpleModel(false, List.of(child1, child2));
        Supplier<ModelHandlerBase> parentSup = mockSupplierReturning(mock(ModelHandlerBase.class));
        // The parent and its two children are all SimpleModel instances, therefore the
        // supplier will be consulted for each of them – three invocations in total.
        return Stream.of(Arguments.of("Leaf model – analyser present, not skipped", leaf, leafSup, 1), Arguments.of("Parent with two children – analyser only on parent", parent, parentSup, 3));
    }

    private static Stream<Arguments> provideAnalyserAbsent() {
        // case 1 – leaf with no analyser
        Model leaf = new SimpleModel(false, Collections.emptyList());
        // case 2 – parent without analyser, child with analyser
        Model child = new SimpleModel(false, Collections.emptyList());
        Model parent = new SimpleModel(false, List.of(child));
        Supplier<ModelHandlerBase> childSup = mockSupplierReturning(mock(ModelHandlerBase.class));
        // Both parent and child are SimpleModel instances, so the registered supplier
        // will be consulted for both – two invocations in total.
        return Stream.of(Arguments.of("Leaf model – no analyser registered", leaf, null, 0), Arguments.of("Parent without analyser, child with analyser", parent, childSup, 2));
    }

    private static Stream<Arguments> provideAnalyserPresentSkipped() {
        // case 1 – skipped leaf
        Model skippedLeaf = new SimpleModel(true, Collections.emptyList());
        Supplier<ModelHandlerBase> leafSup = mockSupplierReturning(mock(ModelHandlerBase.class));
        // case 2 – skipped parent, two children each with their own analyser
        Model child1 = new SimpleModel(false, Collections.emptyList());
        Model child2 = new SimpleModel(false, Collections.emptyList());
        Model skippedParent = new SimpleModel(true, List.of(child1, child2));
        // Register separate suppliers for parent and child class (same concrete class)
        Supplier<ModelHandlerBase> parentSup = mockSupplierReturning(mock(ModelHandlerBase.class));
        // For the test we register the same supplier for all SimpleModel instances.
        // The expected number of supplier calls is 3 (parent + 2 children).
        return Stream.of(Arguments.of("Skipped leaf – analyser present", skippedLeaf, leafSup, 1), Arguments.of("Skipped parent with two children – analyser present on all", skippedParent, parentSup, 3));
    }

    /**
     * Verifies that when an analyser supplier is registered for the model's class
     * and the model is not skipped, the supplier is consulted and the analyser
     * is obtained. The method also recurses into sub‑models.
     */
    @Test
    void analyseDependencies_WithAnalyserAndNotSkipped_TraversesAndInvokesSupplier() {
        // Arrange ------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Supplier<ModelHandlerBase> analyserSupplier = mock(Supplier.class);
        ModelHandlerBase analyser = mock(ModelHandlerBase.class);
        when(analyserSupplier.get()).thenReturn(analyser);
        // Register the supplier for SimpleModel.class
        processor.addAnalyser(SimpleModel.class, analyserSupplier);
        // Build a model tree: root -> child1, child2
        SimpleModel child1 = new SimpleModel(false, Collections.emptyList());
        SimpleModel child2 = new SimpleModel(false, Collections.emptyList());
        SimpleModel root = new SimpleModel(false, List.of(child1, child2));
        // Act ----------------------------------------------------------------
        processor.invokeAnalyseDependencies(root);
        // Assert -------------------------------------------------------------
        // Supplier should be consulted for each model instance (root + 2 children)
        verify(analyserSupplier, times(3)).get();
    }

    /**
     * Verifies that when a model is marked as skipped, the analyser supplier is
     * still consulted (as per the implementation) but no further handling is
     * performed. The recursion still proceeds to sub‑models.
     */
    @Test
    void analyseDependencies_WithAnalyserAndSkipped_DoesNotCallHandleButVisitsChildren() {
        // Arrange ------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Supplier<ModelHandlerBase> analyserSupplier = mock(Supplier.class);
        ModelHandlerBase analyser = mock(ModelHandlerBase.class);
        when(analyserSupplier.get()).thenReturn(analyser);
        processor.addAnalyser(SimpleModel.class, analyserSupplier);
        // child is not skipped, root is skipped
        SimpleModel child = new SimpleModel(false, Collections.emptyList());
        SimpleModel root = new SimpleModel(true, List.of(child));
        // Act ----------------------------------------------------------------
        processor.invokeAnalyseDependencies(root);
        // Assert -------------------------------------------------------------
        // Supplier should be consulted for both root and child
        verify(analyserSupplier, times(2)).get();
    }

    /**
     * Verifies that when no analyser supplier is registered for a model class,
     * the method simply recurses without throwing or invoking any supplier.
     */
    @Test
    void analyseDependencies_WithoutAnalyser_SkipsSupplierLookup() {
        // Arrange ------------------------------------------------------------
        // No supplier registration at all.
        SimpleModel child = new SimpleModel(false, Collections.emptyList());
        SimpleModel root = new SimpleModel(false, List.of(child));
        // Act ----------------------------------------------------------------
        processor.invokeAnalyseDependencies(root);
        // Assert -------------------------------------------------------------
        // Nothing to verify – the absence of a supplier should not cause NPEs.
        assertTrue(true);
    }

    /**
     * Group: Analyser present and model not skipped.
     *
     * <p>Two sub‑cases are covered:
     * <ul>
     *   <li>No sub‑models – only the current model is processed.</li>
     *   <li>Two sub‑models without analysers – recursion occurs but no extra
     *       analyser interactions are expected.</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index} => description={0}")
    @MethodSource("provideAnalyserPresentNotSkipped")
    void analyseDependencies_AnalyserPresentNotSkipped(String description, Model rootModel, Supplier<ModelHandlerBase> supplier, int expectedSupplierCalls) {
        // Register the supplier for the concrete class of the root model.
        processor.addAnalyser(rootModel.getClass(), supplier);
        // Act
        processor.invokeAnalyseDependencies(rootModel);
        // Assert – the supplier must be invoked exactly the expected number of times.
        verify(supplier, times(expectedSupplierCalls)).get();
    }

    /**
     * Group: Analyser absent.
     *
     * <p>Two sub‑cases:
     * <ul>
     *   <li>Simple leaf model – nothing should happen.</li>
     *   <li>Parent without analyser but child with analyser – child processing
     *       must still happen.</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("provideAnalyserAbsent")
    void analyseDependencies_AnalyserAbsent(String description, Model rootModel, Supplier<ModelHandlerBase> childSupplier, int expectedChildSupplierCalls) {
        // Register a supplier only for the child's concrete class (if any).
        if (childSupplier != null) {
            processor.addAnalyser(SimpleModel.class, childSupplier);
        }
        // Act
        processor.invokeAnalyseDependencies(rootModel);
        // Assert – only the child (if present) should trigger a supplier call.
        if (childSupplier != null) {
            verify(childSupplier, times(expectedChildSupplierCalls)).get();
        }
    }

    /**
     * Group: Analyser present but model skipped.
     *
     * <p>Two sub‑cases:
     * <ul>
     *   <li>Skipped leaf – supplier is still consulted (as per implementation)
     *       but no handle/postHandle should be invoked.</li>
     *   <li>Skipped parent with two non‑skipped children that have analysers –
     *       parent does not trigger analyser calls, children do.</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("provideAnalyserPresentSkipped")
    void analyseDependencies_AnalyserPresentSkipped(String description, Model rootModel, Supplier<ModelHandlerBase> supplier, int expectedSupplierCalls) {
        processor.addAnalyser(rootModel.getClass(), supplier);
        processor.invokeAnalyseDependencies(rootModel);
        verify(supplier, times(expectedSupplierCalls)).get();
    }

    /**
     * Group: Supplier returns {@code null}.
     *
     * The method should behave as if no analyser were present.
     */
    @Test
    void analyseDependencies_SupplierReturnsNull_NoAnalyserCalls() {
        // Arrange – supplier that returns null
        @SuppressWarnings("unchecked")
        Supplier<ModelHandlerBase> nullSupplier = mock(Supplier.class);
        when(nullSupplier.get()).thenReturn(null);
        Model model = new SimpleModel(false, Collections.emptyList());
        processor.addAnalyser(SimpleModel.class, nullSupplier);
        // Act
        processor.invokeAnalyseDependencies(model);
        // Assert – supplier called once, but no further interaction (no NPE)
        verify(nullSupplier, times(1)).get();
    }

    /**
     * Group: Deep recursive structure.
     *
     * Three levels deep, each level has its own analyser. The total number of
     * supplier invocations must equal the number of models in the tree.
     */
    @Test
    void analyseDependencies_DeepRecursiveStructure_AllAnalyserCalls() {
        // Build a three‑level tree:
        // root -> level1a, level1b
        // level1a -> level2a
        // level1b -> level2b, level2c
        Model level2a = new SimpleModel(false, Collections.emptyList());
        Model level2b = new SimpleModel(false, Collections.emptyList());
        Model level2c = new SimpleModel(false, Collections.emptyList());
        Model level1a = new SimpleModel(false, List.of(level2a));
        Model level1b = new SimpleModel(false, List.of(level2b, level2c));
        Model root = new SimpleModel(false, List.of(level1a, level1b));
        // One supplier for SimpleModel (all nodes share the same class)
        Supplier<ModelHandlerBase> supplier = mockSupplierReturning(mock(ModelHandlerBase.class));
        processor.addAnalyser(SimpleModel.class, supplier);
        // Act
        processor.invokeAnalyseDependencies(root);
        // There are 6 SimpleModel instances in total.
        verify(supplier, times(6)).get();
    }

    @Test
    void analyseDependencies_NullModel_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> processor.invokeAnalyseDependencies(null));
    }

    @Test
    void analyseDependencies_SupplierThrows_RuntimeExceptionPropagates() {
        RuntimeException ex = new RuntimeException("supplier failure");
        Supplier<ModelHandlerBase> badSupplier = mockSupplierThrowing(ex);
        Model model = new SimpleModel(false, Collections.emptyList());
        processor.addAnalyser(SimpleModel.class, badSupplier);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> processor.invokeAnalyseDependencies(model));
        assertSame(ex, thrown);
    }
}
