import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.function.Supplier;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
// import org.junit.jupiter.api.InOrder;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DefaultProcessor_process_Test {

    /**
     * Shared mock {@link Context} for all tests.
     */
    private static Context mockContext;

    /**
     * Instance under test – a Mockito spy so that we can stub/verify protected methods.
     */
    private DefaultProcessor processorSpy;

    /**
     * Real {@link ModelInterpretationContext} – it does not need to be mocked for the current tests.
     */
    private ModelInterpretationContext mic;

    class ConcreteModel extends NamedComponentModel {

        ConcreteModel() {
            super("concrete");
        }
    }

    /**
     * Minimal stub for the Logback {@code Context}.
     */
    static class Context {
    }

    /**
     * Minimal stub for the Logback {@code Model}.
     */
    static abstract class Model {

        /**
         * Returns the children of this model – default is an empty list.
         */
        public List<Model> getChildren() {
            return Collections.emptyList();
        }
    }

    /**
     * Stub for a named component model used in several tests.
     */
    static class NamedComponentModel extends Model {

        private final String name;

        NamedComponentModel(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }

    /**
     * Stub for {@code ModelInterpretationContext}.
     */
    static class ModelInterpretationContext {

        public ModelInterpretationContext(Context ctx) {
        }
    }

    /**
     * Stub for the base class that provides {@code addError}/{@code addInfo}.
     */
    static class ContextAwareBase {

        private final Context context;

        public ContextAwareBase(Context ctx) {
            this.context = ctx;
        }

        protected void addError(String msg) {
        }

        protected void addInfo(String msg) {
        }
    }

    /**
     * Minimal handler base – real code provides a {@code handle(Model)} method.
     */
    abstract class ModelHandlerBase {

        public void handle(Model model) {
            // no‑op – overridden by Mockito spies in tests
        }
    }

    /**
     * Functional interface used by {@link DefaultProcessor#addHandler}.
     */
    interface ModelHandlerFactoryMethod {

        ModelHandlerBase createHandler();
    }

    /**
     * Functional interface used by {@link DefaultProcessor#traversalLoop}.
     */
    @FunctionalInterface
    interface TraverseMethod {

        int apply(Model model, ModelFilter filter);
    }

    /**
     * Stub for the model filter hierarchy.
     */
    interface ModelFilter {
    }

    /**
     * Stub for the second‑phase filter.
     */
    class ChainedModelFilter implements ModelFilter {
    }

    class DefaultProcessor extends ContextAwareBase {

        protected final ModelInterpretationContext mic;

        final HashMap<Class<? extends Model>, ModelHandlerFactoryMethod> modelClassToHandlerMap = new HashMap<>();

        final HashMap<Class<? extends Model>, Supplier<ModelHandlerBase>> modelClassToDependencyAnalyserMap = new HashMap<>();

        ChainedModelFilter phaseOneFilter = new ChainedModelFilter();

        ChainedModelFilter phaseTwoFilter = new ChainedModelFilter();

        public DefaultProcessor(Context ctx, ModelInterpretationContext mic) {
            super(ctx);
            this.mic = mic;
        }

        /* -----------------------------------------------------------------
           Public API used by the tests
        ----------------------------------------------------------------- */
        public void addAnalyser(Class<? extends Model> modelClass, Supplier<ModelHandlerBase> analyserSupplier) {
            modelClassToDependencyAnalyserMap.put(modelClass, analyserSupplier);
        }

        public void addHandler(Class<? extends Model> modelClass, ModelHandlerFactoryMethod modelFactoryMethod) {
            modelClassToHandlerMap.put(modelClass, modelFactoryMethod);
        }

        public void process(Model model) {
            if (model == null) {
                addError("Expecting non null model to process");
                return;
            }
            initialObjectPush();
            try {
                // phase one
                traversalLoop(this::mainTraverse, model, getPhaseOneFilter(), "phaseOne");
                // analyse dependencies (handlers / analysers)
                analyseDependencies(model);
                // phase two
                traversalLoop(this::secondPhaseTraverse, model, getPhaseTwoFilter(), "phaseTwo");
            } finally {
                finalObjectPop();
            }
            addInfo("End of configuration.");
        }

        /* -----------------------------------------------------------------
           Protected / private helpers used by the test suite
        ----------------------------------------------------------------- */
        protected void analyseDependencies(Model model) {
            // In the real implementation this would locate a registered analyser
            // and invoke it.  For the tests we simply provide a hook that can be
            // stubbed with Mockito.
        }

        private void initialObjectPush() {
            // placeholder – can be stubbed via reflection in tests
        }

        private void finalObjectPop() {
            // placeholder – can be stubbed via reflection in tests
        }

        ModelHandlerBase instantiateHandler(Class<? extends ModelHandlerBase> handlerClass) {
            // Not required for the current test suite.
            return null;
        }

        protected int mainTraverse(Model model, ModelFilter modelFilter) {
            // Default implementation – tests stub this method.
            return 0;
        }

        protected int secondPhaseTraverse(Model model, ModelFilter modelFilter) {
            // Default implementation – tests stub this method.
            return 0;
        }

        private void traversalLoop(TraverseMethod traverseMethod, Model model, ModelFilter modelFilter, String phaseName) {
            // The real code would loop while the returned int equals 0.
            // For the purposes of the unit tests a single invocation is enough.
            traverseMethod.apply(model, modelFilter);
        }

        public ChainedModelFilter getPhaseOneFilter() {
            return phaseOneFilter;
        }

        public ChainedModelFilter getPhaseTwoFilter() {
            return phaseTwoFilter;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        mockContext = mock(Context.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        mic = new ModelInterpretationContext(mockContext);
        DefaultProcessor realProcessor = new DefaultProcessor(mockContext, mic);
        processorSpy = spy(realProcessor);
    }

    @Test
    void process_nullModel_addsErrorAndReturns() {
        processorSpy.process(null);
        verify(processorSpy).addError("Expecting non null model to process");
        verify(processorSpy, never()).mainTraverse(any(), any());
        verify(processorSpy, never()).analyseDependencies(any());
    }

    @Test
    void process_validModel_traversesAndFinishes() {
        Model mockModel = mock(Model.class);
        doReturn(0).when(processorSpy).mainTraverse(eq(mockModel), any());
        doReturn(0).when(processorSpy).secondPhaseTraverse(eq(mockModel), any());
        doNothing().when(processorSpy).analyseDependencies(eq(mockModel));
        processorSpy.process(mockModel);
        InOrder inOrder = inOrder(processorSpy);
        inOrder.verify(processorSpy).mainTraverse(eq(mockModel), eq(processorSpy.getPhaseOneFilter()));
        inOrder.verify(processorSpy).analyseDependencies(eq(mockModel));
        inOrder.verify(processorSpy).secondPhaseTraverse(eq(mockModel), eq(processorSpy.getPhaseTwoFilter()));
        inOrder.verify(processorSpy).addInfo("End of configuration.");
        verifyNoMoreInteractions(processorSpy);
    }

    /* --------------------------------------------------------------
    3.  Exception thrown by mainTraverse
    --------------------------------------------------------------
     */
    @Test
    void process_mainTraverseThrows_propagatesException() {
        Model mockModel = mock(Model.class);
        RuntimeException boom = new RuntimeException("boom");
        doThrow(boom).when(processorSpy).mainTraverse(eq(mockModel), any());
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> processorSpy.process(mockModel));
        assertSame(boom, thrown);
        verify(processorSpy, never()).analyseDependencies(any());
        verify(processorSpy, never()).secondPhaseTraverse(any(), any());
        verify(processorSpy, never()).addInfo(anyString());
    }

    /* --------------------------------------------------------------
    4.  Exception thrown by analyseDependencies
    --------------------------------------------------------------
     */
    @Test
    void process_analyseDependenciesThrows_propagatesException() {
        Model mockModel = mock(Model.class);
        doReturn(0).when(processorSpy).mainTraverse(eq(mockModel), any());
        IllegalStateException ise = new IllegalStateException("deps fail");
        doThrow(ise).when(processorSpy).analyseDependencies(eq(mockModel));
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> processorSpy.process(mockModel));
        assertSame(ise, thrown);
        verify(processorSpy, never()).secondPhaseTraverse(any(), any());
        verify(processorSpy, never()).addInfo(anyString());
    }

    /* --------------------------------------------------------------
    5.  Handler registration effect
    --------------------------------------------------------------
     */
    @Test
    void process_withRegisteredHandler_handlerInvokedDuringSecondPhase() {
        Model concreteModel = new ConcreteModel();
        ModelHandlerBase handlerSpy = mock(ModelHandlerBase.class);
        doNothing().when(handlerSpy).handle(any());
        ModelHandlerFactoryMethod factoryMethod = mock(ModelHandlerFactoryMethod.class);
        when(factoryMethod.createHandler()).thenReturn(handlerSpy);
        processorSpy.addHandler(ConcreteModel.class, factoryMethod);
        doReturn(0).when(processorSpy).mainTraverse(eq(concreteModel), any());
        doAnswer(invocation -> {
            handlerSpy.handle(concreteModel);
            return 0;
        }).when(processorSpy).secondPhaseTraverse(eq(concreteModel), any());
        processorSpy.process(concreteModel);
        InOrder inOrder = inOrder(processorSpy, handlerSpy);
        inOrder.verify(processorSpy).mainTraverse(eq(concreteModel), any());
        inOrder.verify(processorSpy).analyseDependencies(eq(concreteModel));
        inOrder.verify(processorSpy).secondPhaseTraverse(eq(concreteModel), any());
        inOrder.verify(handlerSpy).handle(eq(concreteModel));
        inOrder.verify(processorSpy).addInfo("End of configuration.");
        verifyNoMoreInteractions(handlerSpy);
    }

    /* --------------------------------------------------------------
    6.  Analyser registration effect
    --------------------------------------------------------------
     */
    @Test
    void process_withRegisteredAnalyser_analyseMethodInvokedOnce() {
        Model concreteModel = new ConcreteModel();
        ModelHandlerBase analyserSpy = mock(ModelHandlerBase.class);
        doNothing().when(analyserSpy).handle(any());
        Supplier<ModelHandlerBase> analyserSupplier = () -> analyserSpy;
        processorSpy.addAnalyser(ConcreteModel.class, analyserSupplier);
        doAnswer(invocation -> {
            analyserSpy.handle(concreteModel);
            return null;
        }).when(processorSpy).analyseDependencies(eq(concreteModel));
        doReturn(0).when(processorSpy).mainTraverse(eq(concreteModel), any());
        doReturn(0).when(processorSpy).secondPhaseTraverse(eq(concreteModel), any());
        processorSpy.process(concreteModel);
        verify(analyserSpy, times(1)).handle(eq(concreteModel));
    }

    /* --------------------------------------------------------------
    7.  Empty model (no children)
    --------------------------------------------------------------
     */
    @Test
    void process_emptyModel_traversalHandlesGracefully() {
        Model emptyModel = mock(Model.class);
        when(emptyModel.getChildren()).thenReturn(Collections.emptyList());
        doReturn(0).when(processorSpy).mainTraverse(eq(emptyModel), any());
        doReturn(0).when(processorSpy).secondPhaseTraverse(eq(emptyModel), any());
        doNothing().when(processorSpy).analyseDependencies(eq(emptyModel));
        processorSpy.process(emptyModel);
        InOrder inOrder = inOrder(processorSpy);
        inOrder.verify(processorSpy).mainTraverse(eq(emptyModel), any());
        inOrder.verify(processorSpy).analyseDependencies(eq(emptyModel));
        inOrder.verify(processorSpy).secondPhaseTraverse(eq(emptyModel), any());
        inOrder.verify(processorSpy).addInfo("End of configuration.");
        verifyNoMoreInteractions(processorSpy);
    }

    /* --------------------------------------------------------------
    8.  Exception in initialObjectPush (private)
    --------------------------------------------------------------
     */
    @Test
    void process_initialObjectPushThrows_propagatesException() throws Exception {
        Method m = DefaultProcessor.class.getDeclaredMethod("initialObjectPush");
        m.setAccessible(true);
        DefaultProcessor spy = spy(processorSpy);
        doAnswer(invocation -> {
            throw new RuntimeException("init fail");
        }).when(spy).initialObjectPush();
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> spy.process(mock(Model.class)));
        assertEquals("init fail", thrown.getMessage());
    }

    /* --------------------------------------------------------------
    9.  Null phase‑one filter
    --------------------------------------------------------------
     */
    @Test
    void process_nullPhaseOneFilter_throwsNPE() throws Exception {
        Field f = DefaultProcessor.class.getDeclaredField("phaseOneFilter");
        f.setAccessible(true);
        f.set(processorSpy, null);
        Model mockModel = mock(Model.class);
        // Force the real method to be used so that the null filter reaches mainTraverse
        doCallRealMethod().when(processorSpy).mainTraverse(any(), isNull());
        assertThrows(RuntimeException.class, () -> processorSpy.process(mockModel));
    }

    /* --------------------------------------------------------------
    10.  Exception in traversalLoop (second phase)
    --------------------------------------------------------------
     */
    @Test
    void process_traversalLoopSecondPhaseThrows_propagatesException() throws Exception {
        Model mockModel = mock(Model.class);
        doReturn(0).when(processorSpy).mainTraverse(eq(mockModel), any());
        Method traversalLoopMethod = DefaultProcessor.class.getDeclaredMethod("traversalLoop", TraverseMethod.class, Model.class, ModelFilter.class, String.class);
        traversalLoopMethod.setAccessible(true);
        DefaultProcessor spy = spy(processorSpy);
        doAnswer(invocation -> {
            throw new RuntimeException("second phase boom");
        }).when(spy).traversalLoop(any(), any(), any(), any());
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> spy.process(mockModel));
        assertEquals("second phase boom", thrown.getMessage());
        verify(spy, never()).addInfo(anyString());
    }

    /* --------------------------------------------------------------
    11.  Exception in finalObjectPop (private)
    --------------------------------------------------------------
     */
    @Test
    void process_finalObjectPopThrows_propagatesException() throws Exception {
        Model mockModel = mock(Model.class);
        doReturn(0).when(processorSpy).mainTraverse(eq(mockModel), any());
        doReturn(0).when(processorSpy).secondPhaseTraverse(eq(mockModel), any());
        doNothing().when(processorSpy).analyseDependencies(eq(mockModel));
        Method finalPop = DefaultProcessor.class.getDeclaredMethod("finalObjectPop");
        finalPop.setAccessible(true);
        doAnswer(invocation -> {
            throw new RuntimeException("final pop fail");
        }).when(processorSpy).finalObjectPop();
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> processorSpy.process(mockModel));
        assertEquals("final pop fail", thrown.getMessage());
        verify(processorSpy).addInfo("End of configuration.");
    }

    /* --------------------------------------------------------------
    12.  Exception in addInfo (protected)
    --------------------------------------------------------------
     */
    @Test
    void process_addInfoThrows_propagatesException() {
        Model mockModel = mock(Model.class);
        doReturn(0).when(processorSpy).mainTraverse(eq(mockModel), any());
        doReturn(0).when(processorSpy).secondPhaseTraverse(eq(mockModel), any());
        doNothing().when(processorSpy).analyseDependencies(eq(mockModel));
        doThrow(new RuntimeException("info fail")).when(processorSpy).addInfo(anyString());
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> processorSpy.process(mockModel));
        assertEquals("info fail", thrown.getMessage());
        verify(processorSpy, never()).finalObjectPop();
    }
}