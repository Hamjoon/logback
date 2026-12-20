package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class DefaultProcessor_analyseDependencies_Test {

    // --------------------------------------------------------------------- //
    private DefaultProcessor processor;

    @Mock
    private Context mockContext;

    private ModelInterpretationContext mic;

    /**
     * Simple concrete {@link Model} implementation used in the tests.
     */
    private static class SimpleModel extends Model {

        private final boolean skipped;

        private final List<Model> subModels = new ArrayList<>();

        SimpleModel(boolean skipped) {
            this.skipped = skipped;
        }

        @Override
        public boolean isSkipped() {
            return skipped;
        }

        @Override
        public List<Model> getSubModels() {
            return subModels;
        }

        /**
         * Helper to add a child model.
         */
        @Override
        public void addSubModel(Model child) {
            // made public to match Model's method
            subModels.add(child);
        }
    }

    /**
     * Model whose {@code getSubModels()} deliberately returns {@code null}.
     */
    private static class NullSubModelsModel extends Model {

        private final boolean skipped;

        NullSubModelsModel(boolean skipped) {
            this.skipped = skipped;
        }

        @Override
        public boolean isSkipped() {
            return skipped;
        }

        @Override
        public List<Model> getSubModels() {
            // intentional null
            return null;
        }
    }

    /**
     * Abstract superclass used to test exact‑class lookup behaviour.
     */
    private static abstract class AbstractSuperModel extends Model {

        private final boolean skipped = false;

        private final List<Model> subModels = Collections.emptyList();

        @Override
        public boolean isSkipped() {
            return skipped;
        }

        @Override
        public List<Model> getSubModels() {
            return subModels;
        }
    }

    /**
     * Concrete subclass of {@link AbstractSuperModel}.
     */
    private static class ConcreteSubModel extends AbstractSuperModel {
        // no extra behaviour
    }

    @BeforeEach
    void setupBeforeEach() {
        mic = new ModelInterpretationContext(mockContext);
        // The constructor used in the original test framework takes (Context, ModelInterpretationContext)
        processor = new DefaultProcessor(mockContext, mic);
    }

    @Test
    void analyseDependencies_NoAnalyserSupplier_NothingInvoked() {
        // GIVEN – a model hierarchy with no analyser registered
        SimpleModel root = new SimpleModel(false);
        SimpleModel child = new SimpleModel(false);
        root.addSubModel(child);
        // WHEN
        processor.analyseDependencies(root);
        // THEN – method completes without throwing and without any analyser interaction.
    }

//     @Test
//     void analyseDependencies_AnalyserPresent_ModelNotSkipped_HandleAndPostHandleInvoked() {
//         // GIVEN – a model with an analyser supplier registered
//         SimpleModel root = new SimpleModel(false);
//         SimpleModel child = new SimpleModel(false);
//         root.addSubModel(child);
//         @SuppressWarnings("unchecked")
//         ModelHandlerBase mockAnalyser = mock(ModelHandlerBase.class);
//         Supplier<ModelHandlerBase> supplier = () -> mockAnalyser;
//         // Register the supplier for the concrete SimpleModel class
//         processor.modelClassToDependencyAnalyserMap.put(SimpleModel.class, supplier);
//         // WHEN
//         processor.analyseDependencies(root);
//         // THEN – handle() should be called before traversing children,
//         // and postHandle() after the recursion.
//         InOrder inOrder = inOrder(mockAnalyser);
//         inOrder.verify(mockAnalyser).handle(mic, root);
//         inOrder.verify(mockAnalyser).handle(mic, child);
//         inOrder.verify(mockAnalyser).postHandle(mic, child);
//         inOrder.verify(mockAnalyser).postHandle(mic, root);
//         verifyNoMoreInteractions(mockAnalyser);
//     }

//     @Test
//     void analyseDependencies_AnalyserPresent_ModelSkipped_NoHandleOrPostHandle() {
//         // GIVEN – a skipped model (and a child that is not skipped)
//         SimpleModel root = new SimpleModel(true);
//         SimpleModel child = new SimpleModel(false);
//         root.addSubModel(child);
//         @SuppressWarnings("unchecked")
//         ModelHandlerBase mockAnalyser = mock(ModelHandlerBase.class);
//         Supplier<ModelHandlerBase> supplier = () -> mockAnalyser;
//         processor.modelClassToDependencyAnalyserMap.put(SimpleModel.class, supplier);
//         // WHEN
//         processor.analyseDependencies(root);
//         // THEN – because root is skipped, its analyser is never invoked.
//         // The child is still visited, and its analyser is invoked.
//         InOrder inOrder = inOrder(mockAnalyser);
//         inOrder.verify(mockAnalyser).handle(mic, child);
//         inOrder.verify(mockAnalyser).postHandle(mic, child);
//         verifyNoMoreInteractions(mockAnalyser);
//     }

    @Test
    void analyseDependencies_SupplierReturnsNull_NoHandleOrPostHandle() {
        // GIVEN – a supplier that returns null
        SimpleModel model = new SimpleModel(false);
        Supplier<ModelHandlerBase> nullSupplier = () -> null;
        processor.modelClassToDependencyAnalyserMap.put(SimpleModel.class, nullSupplier);
        // WHEN – should not throw
        processor.analyseDependencies(model);
        // THEN – nothing to verify; just ensures no NPE.
    }

//     @Test
//     void analyseDependencies_RecursiveSubmodelHandling_MixedSkippedAndAnalyzed() {
//         // GIVEN – parent with two children (one analysable, one skipped)
//         SimpleModel parent = new SimpleModel(false);
//         SimpleModel childAnalyzable = new SimpleModel(false);
//         SimpleModel childSkipped = new SimpleModel(true);
//         parent.addSubModel(childAnalyzable);
//         parent.addSubModel(childSkipped);
//         // Register analyser for SimpleModel (covers both parent & childAnalyzable)
//         ModelHandlerBase mockAnalyser = mock(ModelHandlerBase.class);
//         processor.modelClassToDependencyAnalyserMap.put(SimpleModel.class, () -> mockAnalyser);
//         // WHEN
//         processor.analyseDependencies(parent);
//         // THEN – order: parent.handle, childAnalyzable.handle, childAnalyzable.postHandle,
//         // childSkipped has no calls, parent.postHandle.
//         InOrder inOrder = inOrder(mockAnalyser);
//         inOrder.verify(mockAnalyser).handle(mic, parent);
//         inOrder.verify(mockAnalyser).handle(mic, childAnalyzable);
//         inOrder.verify(mockAnalyser).postHandle(mic, childAnalyzable);
//         inOrder.verify(mockAnalyser).postHandle(mic, parent);
//         verifyNoMoreInteractions(mockAnalyser);
//     }

//     @Test
//     void analyseDependencies_ParentSkipped_ChildProcessed() {
//         // GIVEN – parent skipped, child not skipped
//         SimpleModel parent = new SimpleModel(true);
//         SimpleModel child = new SimpleModel(false);
//         parent.addSubModel(child);
//         ModelHandlerBase mockAnalyser = mock(ModelHandlerBase.class);
//         processor.modelClassToDependencyAnalyserMap.put(SimpleModel.class, () -> mockAnalyser);
//         // WHEN
//         processor.analyseDependencies(parent);
//         // THEN – only child gets handle/postHandle.
//         InOrder inOrder = inOrder(mockAnalyser);
//         inOrder.verify(mockAnalyser).handle(mic, child);
//         inOrder.verify(mockAnalyser).postHandle(mic, child);
//         verifyNoMoreInteractions(mockAnalyser);
//     }

//     @Test
//     void analyseDependencies_NullSubModelsList_HandledGracefully() {
//         // GIVEN – a model whose getSubModels() returns null
//         NullSubModelsModel model = new NullSubModelsModel(false);
//         ModelHandlerBase mockAnalyser = mock(ModelHandlerBase.class);
//         processor.modelClassToDependencyAnalyserMap.put(NullSubModelsModel.class, () -> mockAnalyser);
//         // WHEN
//         processor.analyseDependencies(model);
//         // THEN – handle and postHandle are each invoked exactly once.
//         verify(mockAnalyser, times(1)).handle(mic, model);
//         verify(mockAnalyser, times(1)).postHandle(mic, model);
//         verifyNoMoreInteractions(mockAnalyser);
//     }

    @Test
    void analyseDependencies_SuperclassAnalyserRegistrationIgnored() {
        // GIVEN – concrete subclass instance, analyser registered for its abstract superclass
        ConcreteSubModel model = new ConcreteSubModel();
        ModelHandlerBase mockAnalyser = mock(ModelHandlerBase.class);
        processor.modelClassToDependencyAnalyserMap.put(AbstractSuperModel.class, () -> mockAnalyser);
        // WHEN
        processor.analyseDependencies(model);
        // THEN – because the lookup uses the exact runtime class, no calls should happen.
        verifyNoInteractions(mockAnalyser);
    }

//     @Test
//     void analyseDependencies_AnalyserHandleThrowsException_Propagates() {
//         // GIVEN – analyser.handle throws RuntimeException
//         SimpleModel model = new SimpleModel(false);
//         ModelHandlerBase mockAnalyser = mock(ModelHandlerBase.class);
//         doThrow(new RuntimeException("handle failure")).when(mockAnalyser).handle(any(ModelInterpretationContext.class), eq(model));
//         processor.modelClassToDependencyAnalyserMap.put(SimpleModel.class, () -> mockAnalyser);
//         // WHEN / THEN – exception propagates, postHandle never invoked
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> processor.analyseDependencies(model));
//         assertEquals("handle failure", ex.getMessage());
//         verify(mockAnalyser, never()).postHandle(any(ModelInterpretationContext.class), any(Model.class));
//     }

//     @Test
//     void analyseDependencies_CallOrderVerification_ComplexTree() {
//         // GIVEN – root with two children, each with no further descendants
//         SimpleModel root = new SimpleModel(false);
//         SimpleModel childA = new SimpleModel(false);
//         SimpleModel childB = new SimpleModel(false);
//         root.addSubModel(childA);
//         root.addSubModel(childB);
//         ModelHandlerBase mockAnalyser = mock(ModelHandlerBase.class);
//         processor.modelClassToDependencyAnalyserMap.put(SimpleModel.class, () -> mockAnalyser);
//         // WHEN
//         processor.analyseDependencies(root);
//         // THEN – verify exact depth‑first order
//         InOrder inOrder = inOrder(mockAnalyser);
//         inOrder.verify(mockAnalyser).handle(mic, root);
//         inOrder.verify(mockAnalyser).handle(mic, childA);
//         inOrder.verify(mockAnalyser).postHandle(mic, childA);
//         inOrder.verify(mockAnalyser).handle(mic, childB);
//         inOrder.verify(mockAnalyser).postHandle(mic, childB);
//         inOrder.verify(mockAnalyser).postHandle(mic, root);
//         verifyNoMoreInteractions(mockAnalyser);
//     }

    @Test
    void analyseDependencies_NullModelArgument_ThrowsNPE() {
        // GIVEN – null argument
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> processor.analyseDependencies(null));
    }

    @Test
    void analyseDependencies_SupplierThrowsException_Propagates() {
        // GIVEN – supplier that throws when get() is called
        SimpleModel model = new SimpleModel(false);
        Supplier<ModelHandlerBase> faultySupplier = () -> {
            throw new RuntimeException("supplier failure");
        };
        processor.modelClassToDependencyAnalyserMap.put(SimpleModel.class, faultySupplier);
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> processor.analyseDependencies(model));
        assertEquals("supplier failure", ex.getMessage());
    }

//     @Test
//     void analyseDependencies_PostHandleThrowsException_PropagatesAfterHandle() {
//         // GIVEN – handle succeeds, postHandle throws
//         SimpleModel model = new SimpleModel(false);
//         ModelHandlerBase mockAnalyser = mock(ModelHandlerBase.class);
//         doThrow(new RuntimeException("postHandle failure")).when(mockAnalyser).postHandle(any(ModelInterpretationContext.class), eq(model));
//         processor.modelClassToDependencyAnalyserMap.put(SimpleModel.class, () -> mockAnalyser);
//         // WHEN / THEN
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> processor.analyseDependencies(model));
//         assertEquals("postHandle failure", ex.getMessage());
//         // Verify that handle was still called exactly once before the exception.
//         verify(mockAnalyser, times(1)).handle(any(ModelInterpretationContext.class), eq(model));
//     }

//     @Test
//     void analyseDependencies_NullSubModelElement_ThrowsNPEDuringRecursion() {
//         // GIVEN – parent model whose sub‑model list contains a null entry
//         SimpleModel parent = new SimpleModel(false);
//         // intentional null child
//         parent.addSubModel(null);
//         ModelHandlerBase mockAnalyser = mock(ModelHandlerBase.class);
//         processor.modelClassToDependencyAnalyserMap.put(SimpleModel.class, () -> mockAnalyser);
//         // WHEN / THEN – NPE should be thrown when recursing into the null child.
//         NullPointerException npe = assertThrows(NullPointerException.class, () -> processor.analyseDependencies(parent));
//         // The parent’s analyser should have been invoked before the exception.
//         verify(mockAnalyser, times(1)).handle(mic, parent);
//         // postHandle for parent should NOT be called because recursion aborts.
//         verify(mockAnalyser, never()).postHandle(any(ModelInterpretationContext.class), any(Model.class));
//     }
}