package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.List;
import java.util.function.Supplier;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class DefaultProcessor_getPhaseOneFilter_Test {

    /**
     * The processor under test.
     */
    private DefaultProcessor processor;

    /**
     * A minimal Context implementation required by the processor.
     */
    private Context context;

    /**
     * ModelInterpretationContext required by the processor constructor.
     */
    private ModelInterpretationContext mic;

    /**
     * Dummy {@link Model} implementation used only for registration tests.
     */
    private static class DummyModel extends Model {
        // No additional behaviour required.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a real Context (ContextBase is the standard concrete implementation).
        context = new ContextBase();
        // Build the ModelInterpretationContext that the processor depends on.
        mic = new ModelInterpretationContext(context);
        // Instantiate the class under test.
        processor = new DefaultProcessor(context, mic);
    }

    @AfterEach
    void teardownAfterEach() {
        processor = null;
        mic = null;
        context = null;
    }

    /**
     * Finds a public (or protected) method on {@code clazz} that:
     * <ul>
     *   <li>returns {@code boolean}</li>
     *   <li>accepts a single {@code Class} (or subclass) argument</li>
     * </ul>
     * This is used to locate either {@code isAllowed(Class)} or {@code allows(Class)}.
     *
     * @throws NoSuchMethodException if no suitable method is found
     */
    private static Method findBooleanMethodWithSingleClassParam(Class<?> clazz) throws NoSuchMethodException {
        for (Method m : clazz.getMethods()) {
            if (m.getReturnType() == boolean.class && m.getParameterCount() == 1) {
                Class<?> param = m.getParameterTypes()[0];
                if (Class.class.isAssignableFrom(param)) {
                    return m;
                }
            }
        }
        throw new NoSuchMethodException("No boolean method with a single Class parameter found in " + clazz.getName());
    }

    /**
     * Finds a public (or protected) method on {@code clazz} that:
     * <ul>
     *   <li>returns {@code void}</li>
     *   <li>accepts a single {@link ModelFilter} argument</li>
     * </ul>
     * This is used to locate either {@code addFilter(ModelFilter)} or {@code addModelFilter(ModelFilter)}.
     *
     * @throws NoSuchMethodException if no suitable method is found
     */
    private static Method findVoidMethodWithSingleModelFilterParam(Class<?> clazz) throws NoSuchMethodException {
        for (Method m : clazz.getMethods()) {
            if (m.getReturnType() == void.class && m.getParameterCount() == 1) {
                if (ModelFilter.class.isAssignableFrom(m.getParameterTypes()[0])) {
                    return m;
                }
            }
        }
        throw new NoSuchMethodException("No void method accepting a ModelFilter found in " + clazz.getName());
    }

    /**
     * Verify that {@link DefaultProcessor#getPhaseOneFilter()} never returns {@code null}
     * right after construction.
     */
    @Test
    void getPhaseOneFilter_ShouldReturnNonNullFilter() {
        ChainedModelFilter filter = processor.getPhaseOneFilter();
        assertNotNull(filter, "Phase‑one filter should be instantiated and non‑null");
    }

    /**
     * Verify that repeated invocations return the *same* filter instance,
     * i.e. the processor does not create a new filter each time.
     */
    @Test
    void getPhaseOneFilter_ShouldReturnSameInstanceOnMultipleCalls() {
        ChainedModelFilter firstCall = processor.getPhaseOneFilter();
        ChainedModelFilter secondCall = processor.getPhaseOneFilter();
        assertSame(firstCall, secondCall, "Subsequent calls must return the identical filter instance");
    }

    /**
     * Verify that after adding a handler for a model class, the phase‑one filter
     * contains that class in its allow‑list.  The {@link ChainedModelFilter}
     * class provides an {@code isAllowed(Class)} method (as part of the public API
     * in Logback 1.3.x).  If that method is not present in the version under test,
     * the compilation will fail, signalling that the test needs to be adapted.
     */
    @Test
    void addHandler_ShouldAllowModelClassInPhaseOneFilter() throws Exception {
        // Arrange – a dummy factory method that returns null (handler creation is not exercised here)
        @SuppressWarnings("rawtypes")
        ModelHandlerFactoryMethod dummyFactory = (model, mic) -> null;
        // Act – register the handler for DummyModel
        processor.addHandler(DummyModel.class, dummyFactory);
        // Assert – the phase‑one filter must now allow DummyModel
        ChainedModelFilter filter = processor.getPhaseOneFilter();
        // Find a method that takes a Class argument and returns boolean (e.g. isAllowed or allows)
        Method allowMethod = findBooleanMethodWithSingleClassParam(filter.getClass());
        boolean allowed = (boolean) allowMethod.invoke(filter, DummyModel.class);
        assertTrue(allowed, "Phase‑one filter should allow the model class after addHandler");
    }

    /**
     * Retrieves the internal collection that stores the {@link ModelFilter}s
     * inside a {@link ChainedModelFilter}.  The actual field name is not part
     * of the public API, therefore reflection is used.
     *
     * @param filter the filter whose internal collection should be inspected
     * @return the collection (never {@code null})
     */
    @SuppressWarnings("unchecked")
    private static Collection<ModelFilter> getInternalFilters(ChainedModelFilter filter) {
        for (Field f : filter.getClass().getDeclaredFields()) {
            if (Collection.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                try {
                    Object value = f.get(filter);
                    if (value != null) {
                        return (Collection<ModelFilter>) value;
                    }
                } catch (IllegalAccessException e) {
                    fail("Unable to access internal filter collection via reflection", e);
                }
            }
        }
        fail("Could not locate internal collection of ModelFilter inside ChainedModelFilter");
        // unreachable
        return null;
    }

    /**
     * Verify that modifications performed on the returned filter are reflected
     * on subsequent calls – i.e. the method returns the internal instance,
     * not a defensive copy.
     */
    @Test
    void getPhaseOneFilter_ModificationsAffectInternalInstance() throws Exception {
        // Obtain the filter and add a dummy ModelFilter via reflection.
        ChainedModelFilter filter = processor.getPhaseOneFilter();
        ModelFilter dummyFilter = mock(ModelFilter.class);
        // Find a method that accepts a ModelFilter and returns void (e.g. addFilter or addModelFilter)
        Method addMethod = findVoidMethodWithSingleModelFilterParam(filter.getClass());
        addMethod.invoke(filter, dummyFilter);
        // Retrieve the filter again and inspect its internal collection.
        ChainedModelFilter again = processor.getPhaseOneFilter();
        Collection<ModelFilter> internal = getInternalFilters(again);
        assertTrue(internal.contains(dummyFilter), "The dummy filter added earlier must be present in the internal collection");
    }

    /**
     * After construction the phase‑one filter must contain no {@link ModelFilter}s.
     */
    @Test
    void getPhaseOneFilter_InitialFilterIsEmpty() {
        ChainedModelFilter filter = processor.getPhaseOneFilter();
        Collection<ModelFilter> internal = getInternalFilters(filter);
        assertTrue(internal.isEmpty(), "A newly created phase‑one filter should start with an empty filter collection");
    }

    /**
     * Phase‑one and phase‑two filters must be distinct objects.
     */
    @Test
    void getPhaseOneFilter_IsDistinctFromPhaseTwoFilter() {
        ChainedModelFilter phaseOne = processor.getPhaseOneFilter();
        ChainedModelFilter phaseTwo = processor.getPhaseTwoFilter();
        assertNotSame(phaseOne, phaseTwo, "Phase‑one and phase‑two filters must be different instances");
    }

    /**
     * Processing a model must not replace the phase‑one filter.
     */
    @Test
    void getPhaseOneFilter_UnchangedAfterProcessingModel() {
        // Capture the original reference.
        ChainedModelFilter original = processor.getPhaseOneFilter();
        // Use a Mockito mock for Model – the processor only needs a non‑null instance.
        Model stubModel = mock(Model.class);
        processor.process(stubModel);
        // Verify that the reference is still the same.
        ChainedModelFilter afterProcess = processor.getPhaseOneFilter();
        assertSame(original, afterProcess, "Processing a model must not replace the phase‑one filter instance");
    }

    /**
     * Adding a handler or an analyser must not replace the phase‑one filter.
     */
    @Test
    void getPhaseOneFilter_UnchangedAfterAddHandlerOrAnalyser() {
        ChainedModelFilter before = processor.getPhaseOneFilter();
        // ---- addHandler ----------------------------------------------------
        @SuppressWarnings("rawtypes")
        ModelHandlerFactoryMethod dummyFactory = (model, mic) -> null;
        processor.addHandler(DummyModel.class, dummyFactory);
        ChainedModelFilter afterHandler = processor.getPhaseOneFilter();
        assertSame(before, afterHandler, "addHandler must not replace the phase‑one filter");
        // ---- addAnalyser ---------------------------------------------------
        @SuppressWarnings("unchecked")
        Supplier<ModelHandlerBase> dummyAnalyser = () -> null;
        processor.addAnalyser(DummyModel.class, dummyAnalyser);
        ChainedModelFilter afterAnalyser = processor.getPhaseOneFilter();
        assertSame(before, afterAnalyser, "addAnalyser must not replace the phase‑one filter");
    }
}
