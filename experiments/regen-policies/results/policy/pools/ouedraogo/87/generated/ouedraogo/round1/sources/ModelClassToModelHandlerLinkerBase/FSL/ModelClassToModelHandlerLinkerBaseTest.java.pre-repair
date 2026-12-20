package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.*;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.*;
import ch.qos.logback.core.model.processor.conditional.ElseModelHandler;
import ch.qos.logback.core.model.processor.conditional.IfModelHandler;
import ch.qos.logback.core.model.processor.conditional.ThenModelHandler;
import ch.qos.logback.core.sift.SiftModelHandler;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ModelClassToModelHandlerLinkerBase}.
 *
 * The tests focus on two behaviours:
 *
 * 1. {@link ModelClassToModelHandlerLinkerBase#link(DefaultProcessor)} registers a
 *    {@link ModelHandlerFactoryMethod} for every model class that the linker is supposed
 *    to support.
 *
 * 2. {@link ModelClassToModelHandlerLinkerBase#sealModelFilters(DefaultProcessor)} correctly
 *    configures the two phase filters – the first filter must deny everything
 *    ( {@code denyAll()} ), the second filter must allow everything
 *    ( {@code allowAll()} ).
 *
 * The implementation of {@link DefaultProcessor} stores the handler factories in a
 * private {@code Map<Class<? extends Model>, ModelHandlerFactoryMethod>} called
 * {@code handlerMap}.  The tests use reflection to inspect that map and to verify
 * the state of the {@link ChainedModelFilter} instances after sealing.
 *
 * No mocking frameworks are used; all objects are created via their public
 * constructors or factory methods as required by the assignment.
 */
public class ModelClassToModelHandlerLinkerBaseTest {

    /**
     * Helper method that creates a fully‑initialised {@link DefaultProcessor}
     * suitable for the tests.
     */
    private DefaultProcessor createDefaultProcessor() {
        // ContextBase is the standard concrete implementation of Context in Logback.
        Context context = new ContextBase();
        // ModelInterpretationContext has a public constructor that takes a Context.
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        return new DefaultProcessor(context, mic);
    }

    /**
     * Retrieves the internal handler map from a {@link DefaultProcessor}
     * via reflection.  The field name is {@code handlerMap} in the reference
     * Logback source.
     */
    @SuppressWarnings("unchecked")
    private Map<Class<? extends Model>, ModelHandlerFactoryMethod> getHandlerMap(DefaultProcessor dp) throws Exception {
        Field f = DefaultProcessor.class.getDeclaredField("handlerMap");
        f.setAccessible(true);
        return (Map<Class<? extends Model>, ModelHandlerFactoryMethod>) f.get(dp);
    }

    /**
     * Retrieves the internal {@link ChainedModelFilter} from a {@link DefaultProcessor}
     * via reflection.  The fields are {@code phaseOneFilter} and {@code phaseTwoFilter}
     * in the reference implementation.
     */
    private ChainedModelFilter getPhaseOneFilter(DefaultProcessor dp) throws Exception {
        Field f = DefaultProcessor.class.getDeclaredField("phaseOneFilter");
        f.setAccessible(true);
        return (ChainedModelFilter) f.get(dp);
    }

    private ChainedModelFilter getPhaseTwoFilter(DefaultProcessor dp) throws Exception {
        Field f = DefaultProcessor.class.getDeclaredField("phaseTwoFilter");
        f.setAccessible(true);
        return (ChainedModelFilter) f.get(dp);
    }

    /**
     * Verifies that {@link ModelClassToModelHandlerLinkerBase#link(DefaultProcessor)}
     * registers a handler for every model class defined in the linker.
     */
    @Test
    public void testLinkRegistersAllHandlers() throws Exception {
        DefaultProcessor dp = createDefaultProcessor();
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(dp.getContext());

        // Before linking the map must be empty.
        Map<Class<? extends Model>, ModelHandlerFactoryMethod> mapBefore = getHandlerMap(dp);
        assertTrue("handler map should be empty before linking", mapBefore.isEmpty());

        // Perform the linking.
        linker.link(dp);

        // After linking the map must contain entries for all expected model classes.
        Map<Class<? extends Model>, ModelHandlerFactoryMethod> mapAfter = getHandlerMap(dp);
        assertEquals("Unexpected number of handlers registered", 16, mapAfter.size());

        // Verify each expected class is present.
        assertTrue(mapAfter.containsKey(ImportModel.class));
        assertTrue(mapAfter.containsKey(ShutdownHookModel.class));
        assertTrue(mapAfter.containsKey(SequenceNumberGeneratorModel.class));
        assertTrue(mapAfter.containsKey(SerializeModelModel.class));
        assertTrue(mapAfter.containsKey(EventEvaluatorModel.class));
        assertTrue(mapAfter.containsKey(ConversionRuleModel.class));
        assertTrue(mapAfter.containsKey(DefineModel.class));
        assertTrue(mapAfter.containsKey(IncludeModel.class));
        assertTrue(mapAfter.containsKey(ParamModel.class));
        assertTrue(mapAfter.containsKey(PropertyModel.class));
        assertTrue(mapAfter.containsKey(TimestampModel.class));
        assertTrue(mapAfter.containsKey(StatusListenerModel.class));
        assertTrue(mapAfter.containsKey(ImplicitModel.class));
        assertTrue(mapAfter.containsKey(IfModel.class));
        assertTrue(mapAfter.containsKey(ThenModel.class));
        assertTrue(mapAfter.containsKey(ElseModel.class));
        assertTrue(mapAfter.containsKey(SiftModel.class));
    }

    /**
     * Verifies that {@link ModelClassToModelHandlerLinkerBase#sealModelFilters(DefaultProcessor)}
     * correctly configures the two phase filters.
     *
     * <p>The {@link ChainedModelFilter} implementation provides two boolean flags:
     * {@code denyAll} and {@code allowAll}.  After calling {@code sealModelFilters},
     * the first filter must have {@code denyAll == true} and the second filter must
     * have {@code allowAll == true}.  The test accesses those private fields via
     * reflection.</p>
     */
    @Test
    public void testSealModelFiltersConfiguresFilters() throws Exception {
        DefaultProcessor dp = createDefaultProcessor();
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(dp.getContext());

        // Ensure filters start in their default state (both false).
        ChainedModelFilter phaseOne = getPhaseOneFilter(dp);
        ChainedModelFilter phaseTwo = getPhaseTwoFilter(dp);

        // The internal flags are named "denyAll" and "allowAll" in the reference source.
        Field denyAllField = ChainedModelFilter.class.getDeclaredField("denyAll");
        denyAllField.setAccessible(true);
        Field allowAllField = ChainedModelFilter.class.getDeclaredField("allowAll");
        allowAllField.setAccessible(true);

        // Verify initial state (both false).
        assertFalse((Boolean) denyAllField.get(phaseOne));
        assertFalse((Boolean) allowAllField.get(phaseOne));
        assertFalse((Boolean) denyAllField.get(phaseTwo));
        assertFalse((Boolean) allowAllField.get(phaseTwo));

        // Seal the filters.
        linker.sealModelFilters(dp);

        // After sealing, phase one must deny all and phase two must allow all.
        assertTrue("Phase‑one filter should deny everything after sealing", (Boolean) denyAllField.get(phaseOne));
        assertFalse("Phase‑one filter should not allow everything after sealing", (Boolean) allowAllField.get(phaseOne));

        assertFalse("Phase‑two filter should not deny everything after sealing", (Boolean) denyAllField.get(phaseTwo));
        assertTrue("Phase‑two filter should allow everything after sealing", (Boolean) allowAllField.get(phaseTwo));
    }

    /**
     * End‑to‑end sanity check: after linking, processing a model instance
     * should not throw an exception because a handler factory is present.
     *
     * The test processes a simple {@link ImportModel} instance.  The
     * {@link ImportModelHandler} does not modify external state, but the
     * call succeeds only if the handler was correctly registered.
     */
    @Test
    public void testProcessModelAfterLinkingDoesNotThrow() {
        DefaultProcessor dp = createDefaultProcessor();
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(dp.getContext());

        // Register all handlers.
        linker.link(dp);
        // Seal the filters so the processor is in a usable state.
        linker.sealModelFilters(dp);

        // Create a minimal model instance.
        ImportModel importModel = new ImportModel();
        importModel.setClassName("java.lang.String"); // any valid class name

        // Process the model – no exception should be thrown.
        try {
            dp.process(importModel);
        } catch (Exception e) {
            fail("Processing ImportModel after linking should not throw, but got: " + e);
        }
    }

    /**
     * The constructor simply stores the supplied {@link Context}.  This test
     * confirms that the stored context is the same instance that was passed in.
     */
    @Test
    public void testConstructorStoresContext() {
        Context ctx = new ContextBase();
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(ctx);
        assertSame("Context stored in linker should be the same as the one passed to the constructor",
                ctx, linker.context);
    }
}
