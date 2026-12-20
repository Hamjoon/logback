package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;
import static org.mockito.Mockito.*;
import org.mockito.InOrder;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class DefaultProcessor_analyseDependencies_Test {

    // -----------------------------------------------------------------------
    @Mock
    Context // Context is only needed for construction
    mockContext;

    // Real MIC – no external resources are used
    ModelInterpretationContext mic;

    // System under test
    DefaultProcessor processor;

    /**
     * Very small concrete {@link Model} implementation used only for the tests.
     */
    private static class DummyModel extends Model {

        private final boolean skipped;

        private final List<Model> subModels;

        DummyModel(boolean skipped, List<Model> subModels) {
            this.skipped = skipped;
            this.subModels = subModels;
        }

        public boolean isSkipped() {
            return skipped;
        }

        public List<Model> getSubModels() {
            return subModels;
        }

        // The remaining abstract members of {@link Model} are not used by the
        // code under test, therefore they can stay as no‑ops.
        public String getName() {
            return null;
        }

        public void setName(String name) {
        }

        public String getInheritId() {
            return null;
        }

        public void setInheritId(String inheritId) {
        }

        public String getModelClass() {
            return null;
        }

        public void setModelClass(String modelClass) {
        }

        public Model copy() {
            return null;
        }
    }

    /**
     * Child model used to differentiate class types when both parent and child need
     * distinct analysers.
     */
    private static class ChildModel extends DummyModel {

        ChildModel(boolean skipped, List<Model> subModels) {
            super(skipped, subModels);
        }
    }

    /**
     * Model whose {@code getSubModels()} returns {@code null}.
     */
    private static class NullSubModelsModel extends Model {

        private final boolean skipped;

        NullSubModelsModel(boolean skipped) {
            this.skipped = skipped;
        }

        public boolean isSkipped() {
            return skipped;
        }

        public List<Model> getSubModels() {
            return null;
        }

        public String getName() {
            return null;
        }

        public void setName(String name) {
        }

        public String getInheritId() {
            return null;
        }

        public void setInheritId(String inheritId) {
        }

        public String getModelClass() {
            return null;
        }

        public void setModelClass(String modelClass) {
        }

        public Model copy() {
            return null;
        }
    }

    /**
     * Model whose sub‑model list contains a {@code null} entry.
     */
    private static class NullChildModel extends Model {

        private final boolean skipped;

        private final List<Model> subModels;

        NullChildModel(boolean skipped, List<Model> subModels) {
            this.skipped = skipped;
            this.subModels = subModels;
        }

        public boolean isSkipped() {
            return skipped;
        }

        public List<Model> getSubModels() {
            return subModels;
        }

        public String getName() {
            return null;
        }

        public void setName(String name) {
        }

        public String getInheritId() {
            return null;
        }

        public void setInheritId(String inheritId) {
        }

        public String getModelClass() {
            return null;
        }

        public void setModelClass(String modelClass) {
        }

        public Model copy() {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Build a real MIC using the mocked Context
        mic = new ModelInterpretationContext(mockContext);
        processor = new DefaultProcessor(mockContext, mic);
    }

//     @Test
//     void analyseDependencies_callsHandleAndPostHandle_whenAnalyserPresentAndNotSkipped() {
//         // GIVEN
//         DummyModel model = new DummyModel(false, Collections.emptyList());
//         ModelHandlerBase analyser = mock(ModelHandlerBase.class);
//         Supplier<ModelHandlerBase> supplier = () -> analyser;
//         processor.addAnalyser(DummyModel.class, supplier);
//         // WHEN
//         processor.analyseDependencies(model);
//         // THEN
//         verify(analyser, times(1)).handle(eq(mic), eq(model));
//         verify(analyser, times(1)).postHandle(eq(mic), eq(model));
//     }

//     @Test
//     void analyseDependencies_doesNotCallAnalyser_whenModelIsSkipped() {
//         // GIVEN
//         DummyModel model = new DummyModel(true, Collections.emptyList());
//         ModelHandlerBase analyser = mock(ModelHandlerBase.class);
//         processor.addAnalyser(DummyModel.class, () -> analyser);
//         // WHEN
//         processor.analyseDependencies(model);
//         // THEN
//         verify(analyser, never()).handle(any(ModelInterpretationContext.class), any(Model.class));
//         verify(analyser, never()).postHandle(any(ModelInterpretationContext.class), any(Model.class));
//     }

//     @Test
//     void analyseDependencies_recursesIntoSubModels() {
//         // GIVEN
//         DummyModel leaf = new DummyModel(false, Collections.emptyList());
//         DummyModel root = new DummyModel(false, Collections.singletonList(leaf));
//         ModelHandlerBase analyser = mock(ModelHandlerBase.class);
//         processor.addAnalyser(DummyModel.class, () -> analyser);
//         // WHEN
//         processor.analyseDependencies(root);
//         // THEN
//         verify(analyser, times(1)).handle(eq(mic), eq(root));
//         verify(analyser, times(1)).postHandle(eq(mic), eq(root));
//         verify(analyser, times(1)).handle(eq(mic), eq(leaf));
//         verify(analyser, times(1)).postHandle(eq(mic), eq(leaf));
//     }

    @Test
    void analyseDependencies_noAnalyserRegistered_noExceptionThrown() {
        // GIVEN
        DummyModel model = new DummyModel(false, Collections.emptyList());
        // WHEN / THEN – should simply return without throwing
        assertDoesNotThrow(() -> processor.analyseDependencies(model));
    }

    @Test
    @DisplayName("No analyser supplier – both conditional blocks are skipped")
    void analyseDependencies_noAnalyserSupplier_found() {
        DummyModel model = new DummyModel(false, Collections.emptyList());
        // No analyser registered for DummyModel
        assertDoesNotThrow(() -> processor.analyseDependencies(model));
    }

    @Test
    @DisplayName("Supplier present but returns null – analyser is null")
    void analyseDependencies_supplierReturnsNull() {
        DummyModel model = new DummyModel(false, Collections.emptyList());
        // Register a supplier that returns null
        processor.addAnalyser(DummyModel.class, () -> null);
        assertDoesNotThrow(() -> processor.analyseDependencies(model));
    }

//     @Test
//     @DisplayName("Analyser present, model not skipped, no sub‑models")
//     void analyseDependencies_analyserPresentNotSkippedNoSubModels() {
//         DummyModel model = new DummyModel(false, Collections.emptyList());
//         ModelHandlerBase analyser = mock(ModelHandlerBase.class);
//         processor.addAnalyser(DummyModel.class, () -> analyser);
//         processor.analyseDependencies(model);
//         verify(analyser, times(1)).handle(eq(mic), eq(model));
//         verify(analyser, times(1)).postHandle(eq(mic), eq(model));
//     }

//     @Test
//     @DisplayName("Analyser present, model skipped – no calls")
//     void analyseDependencies_analyserPresentSkippedNoSubModels() {
//         DummyModel model = new DummyModel(true, Collections.emptyList());
//         ModelHandlerBase analyser = mock(ModelHandlerBase.class);
//         processor.addAnalyser(DummyModel.class, () -> analyser);
//         processor.analyseDependencies(model);
//         verify(analyser, never()).handle(any(ModelInterpretationContext.class), any(Model.class));
//         verify(analyser, never()).postHandle(any(ModelInterpretationContext.class), any(Model.class));
//     }

//     @Test
//     @DisplayName("Parent and child both have analysers – verify call order")
//     void analyseDependencies_parentChildBothAnalyser_order() {
//         // parent
//         DummyModel parent = new DummyModel(false, Collections.singletonList(new ChildModel(false, Collections.emptyList())));
//         // child
//         ChildModel child = (ChildModel) parent.getSubModels().get(0);
//         ModelHandlerBase parentAnalyser = mock(ModelHandlerBase.class);
//         ModelHandlerBase childAnalyser = mock(ModelHandlerBase.class);
//         processor.addAnalyser(DummyModel.class, () -> parentAnalyser);
//         processor.addAnalyser(ChildModel.class, () -> childAnalyser);
//         processor.analyseDependencies(parent);
//         InOrder inOrder = inOrder(parentAnalyser, childAnalyser);
//         inOrder.verify(parentAnalyser).handle(eq(mic), eq(parent));
//         inOrder.verify(childAnalyser).handle(eq(mic), eq(child));
//         inOrder.verify(childAnalyser).postHandle(eq(mic), eq(child));
//         inOrder.verify(parentAnalyser).postHandle(eq(mic), eq(parent));
//     }

//     @Test
//     @DisplayName("Parent without analyser, two children (one skipped) – mixed behaviour")
//     void analyseDependencies_parentNoAnalyser_twoChildrenOneSkipped() {
//         DummyModel childNotSkipped = new DummyModel(false, Collections.emptyList());
//         DummyModel childSkipped = new DummyModel(true, Collections.emptyList());
//         DummyModel parent = new DummyModel(false, List.of(childNotSkipped, childSkipped));
//         // Register analyser only for the non‑skipped child (DummyModel class)
//         ModelHandlerBase childAnalyser = mock(ModelHandlerBase.class);
//         processor.addAnalyser(DummyModel.class, () -> childAnalyser);
//         // Execute
//         processor.analyseDependencies(parent);
//         // Parent – no analyser => no interactions
//         verify(childAnalyser, never()).handle(eq(mic), eq(parent));
//         verify(childAnalyser, never()).postHandle(eq(mic), eq(parent));
//         // Skipped child – analyser exists but should be ignored
//         verify(childAnalyser, never()).handle(eq(mic), eq(childSkipped));
//         verify(childAnalyser, never()).postHandle(eq(mic), eq(childSkipped));
//         // Non‑skipped child – analyser should be invoked
//         verify(childAnalyser, times(1)).handle(eq(mic), eq(childNotSkipped));
//         verify(childAnalyser, times(1)).postHandle(eq(mic), eq(childNotSkipped));
//     }

//     @Test
//     @DisplayName("Parent skipped but child processed")
//     void analyseDependencies_parentSkippedChildProcessed() {
//         DummyModel child = new DummyModel(false, Collections.emptyList());
//         DummyModel parent = new DummyModel(true, Collections.singletonList(child));
//         ModelHandlerBase childAnalyser = mock(ModelHandlerBase.class);
//         processor.addAnalyser(DummyModel.class, () -> childAnalyser);
//         processor.analyseDependencies(parent);
//         // Parent is skipped – no calls for it
//         verify(childAnalyser, never()).handle(eq(mic), eq(parent));
//         verify(childAnalyser, never()).postHandle(eq(mic), eq(parent));
//         // Child should be processed normally
//         verify(childAnalyser, times(1)).handle(eq(mic), eq(child));
//         verify(childAnalyser, times(1)).postHandle(eq(mic), eq(child));
//     }

    @Test
    @DisplayName("Null model argument – expect NullPointerException")
    void analyseDependencies_nullModel_throwsNPE() {
        assertThrows(NullPointerException.class, () -> processor.analyseDependencies(null));
    }

    @Test
    @DisplayName("Supplier throws RuntimeException – exception propagates")
    void analyseDependencies_faultySupplier_throws() {
        DummyModel model = new DummyModel(false, Collections.emptyList());
        Supplier<ModelHandlerBase> faultySupplier = () -> {
            throw new RuntimeException("supplier failure");
        };
        processor.addAnalyser(DummyModel.class, faultySupplier);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> processor.analyseDependencies(model));
        assertEquals("supplier failure", ex.getMessage());
    }

//     @Test
//     @DisplayName("Analyser.handle throws RuntimeException – propagation and no postHandle")
//     void analyseDependencies_analyserHandleThrows() {
//         DummyModel model = new DummyModel(false, Collections.emptyList());
//         ModelHandlerBase analyser = mock(ModelHandlerBase.class);
//         doThrow(new RuntimeException("handle failure")).when(analyser).handle(eq(mic), eq(model));
//         processor.addAnalyser(DummyModel.class, () -> analyser);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> processor.analyseDependencies(model));
//         assertEquals("handle failure", ex.getMessage());
//         // postHandle must never be invoked because the exception aborts execution
//         verify(analyser, never()).postHandle(any(ModelInterpretationContext.class), any(Model.class));
//     }

//     @Test
//     @DisplayName("Analyser.postHandle throws RuntimeException – propagation after recursion")
//     void analyseDependencies_analyserPostHandleThrows() {
//         DummyModel leaf = new DummyModel(false, Collections.emptyList());
//         DummyModel root = new DummyModel(false, Collections.singletonList(leaf));
//         ModelHandlerBase analyser = mock(ModelHandlerBase.class);
//         // handle works fine
//         doNothing().when(analyser).handle(any(ModelInterpretationContext.class), any(Model.class));
//         // postHandle throws for root
//         doThrow(new RuntimeException("postHandle failure")).when(analyser).postHandle(eq(mic), eq(root));
//         processor.addAnalyser(DummyModel.class, () -> analyser);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> processor.analyseDependencies(root));
//         assertEquals("postHandle failure", ex.getMessage());
//         // Verify handle was called for both root and leaf
//         verify(analyser, times(1)).handle(eq(mic), eq(root));
//         verify(analyser, times(1)).handle(eq(mic), eq(leaf));
//         // postHandle called for leaf (no exception) and attempted for root (exception)
//         verify(analyser, times(1)).postHandle(eq(mic), eq(leaf));
//         verify(analyser, times(1)).postHandle(eq(mic), eq(root));
//     }

    @Test
    @DisplayName("Model with null sub‑models list – NullPointerException")
    void analyseDependencies_nullSubModels_throwsNPE() {
        NullSubModelsModel model = new NullSubModelsModel(false);
        // No analyser needed – the NPE occurs before any analyser lookup
        assertThrows(NullPointerException.class, () -> processor.analyseDependencies(model));
    }

    @Test
    @DisplayName("Sub‑model list contains null element – NullPointerException on recursion")
    void analyseDependencies_nullChildInSubModels_throwsNPE() {
        NullChildModel model = new NullChildModel(false, Collections.singletonList(null));
        // No analyser registration required – the recursion will hit a null child
        assertThrows(NullPointerException.class, () -> processor.analyseDependencies(model));
    }
}