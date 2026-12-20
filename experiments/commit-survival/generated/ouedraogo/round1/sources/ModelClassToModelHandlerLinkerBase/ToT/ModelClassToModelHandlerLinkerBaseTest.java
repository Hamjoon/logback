package ch.qos.logback.core.joran;
import ch.qos.logback.core.model.processor.ModelFilter;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.model.SerializeModelModel;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ChainedModelFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ModelClassToModelHandlerLinkerBaseTest {

    /**
     * Helper that creates a {@link DefaultProcessor} without needing a real {@link Context}
     * or {@link ch.qos.logback.core.model.processor.ModelInterpretationContext}.
     * The real {@code DefaultProcessor} implementation tolerates {@code null} arguments
     * for the purpose of registering handlers.
     */
    private DefaultProcessor createProcessor() {
        // Both arguments are allowed to be {@code null} for the limited operations we perform.
        return new DefaultProcessor(null, null);
    }

    /**
     * Verify that {@link ModelClassToModelHandlerLinkerBase#link(DefaultProcessor)} registers
     * a handler for every model class that the linker is supposed to support.
     *
     * The test inspects the internal handler map of {@link DefaultProcessor} via reflection.
     * The map is expected to contain exactly 16 entries – one for each {@code addHandler}
     * call in the source code.
     */
    @Test
    public void testLinkRegistersAllHandlers() throws Exception {
        // Arrange
        Context dummyContext = null; // not used by the linker
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(dummyContext);
        DefaultProcessor processor = createProcessor();

        // Act
        linker.link(processor);

        // Assert – use reflection to obtain the private handler map inside DefaultProcessor
        Field mapField = null;
        Class<?> clazz = processor.getClass();
        // The field name in the real Logback source is "modelHandlerMap".
        // We try a few plausible names to stay robust against minor version changes.
        String[] possibleNames = {"modelHandlerMap", "handlerMap", "modelHandlers"};
        for (String name : possibleNames) {
            try {
                mapField = clazz.getDeclaredField(name);
                break;
            } catch (NoSuchFieldException ignored) {
            }
        }
        assertNotNull("Unable to locate the internal handler map in DefaultProcessor", mapField);
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, ?> handlerMap = (Map<Class<?>, ?>) mapField.get(processor);
        assertNotNull("Handler map should not be null after linking", handlerMap);
        // The linker adds 16 distinct handlers
        assertEquals("Unexpected number of registered handlers", 16, handlerMap.size());

        // Verify that each expected model class is present as a key in the map
        Class<?>[] expectedModels = {
                ImportModel.class,
                ShutdownHookModel.class,
                SequenceNumberGeneratorModel.class,
                SerializeModelModel.class,
                EventEvaluatorModel.class,
                DefineModel.class,
                IncludeModel.class,
                ParamModel.class,
                PropertyModel.class,
                TimestampModel.class,
                StatusListenerModel.class,
                ImplicitModel.class,
                IfModel.class,
                ThenModel.class,
                ElseModel.class,
                SiftModel.class
        };
        for (Class<?> modelClass : expectedModels) {
            assertTrue("Handler for " + modelClass.getSimpleName() + " is missing",
                    handlerMap.containsKey(modelClass));
        }
    }

    /**
     * Verify that {@link ModelClassToModelHandlerLinkerBase#sealModelFilters(DefaultProcessor)}
     * configures the two phase filters as documented:
     * <ul>
     *   <li>Phase‑one filter should deny everything (i.e. {@code denyAll()})</li>
     *   <li>Phase‑two filter should allow everything (i.e. {@code allowAll()})</li>
     * </ul>
     *
     * The test inspects the internal state of the {@link ChainedModelFilter}
     * instances via reflection. In the actual Logback implementation a
     * {@code denyAll()} call adds a {@code DenyAllFilter} to the chain,
     * while {@code allowAll()} adds an {@code AllowAllFilter}. Both filters expose
     * a private boolean field named {@code denyAll} / {@code allowAll} that we can
     * read for verification.
     */
    @Test
    public void testSealModelFiltersConfiguresFilters() throws Exception {
        // Arrange
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(null);
        DefaultProcessor processor = createProcessor();

        // Act
        linker.sealModelFilters(processor);

        // Assert – retrieve the two filters
        ChainedModelFilter phaseOne = processor.getPhaseOneFilter();
        ChainedModelFilter phaseTwo = processor.getPhaseTwoFilter();

        assertNotNull("Phase‑one filter should not be null", phaseOne);
        assertNotNull("Phase‑two filter should not be null", phaseTwo);

        // Use reflection to check the internal flag that indicates the filter type.
        // The concrete implementation of ChainedModelFilter holds a list of ModelFilter
        // objects; the first (and only) entry after calling denyAll() is an instance
        // of the internal DenyAllFilter class. We verify the class name.
        Field filtersField = ChainedModelFilter.class.getDeclaredField("filters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        java.util.List<ModelFilter> phaseOneFilters = (java.util.List<ModelFilter>) filtersField.get(phaseOne);
        @SuppressWarnings("unchecked")
        java.util.List<ModelFilter> phaseTwoFilters = (java.util.List<ModelFilter>) filtersField.get(phaseTwo);

        assertEquals("Phase‑one should contain exactly one filter after denyAll()", 1, phaseOneFilters.size());
        assertEquals("Phase‑two should contain exactly one filter after allowAll()", 1, phaseTwoFilters.size());

        // Verify the concrete filter class names (they are package‑private in Logback)
        String denyAllClassName = phaseOneFilters.get(0).getClass().getSimpleName();
        String allowAllClassName = phaseTwoFilters.get(0).getClass().getSimpleName();

        assertTrue("Phase‑one filter should be a DenyAll filter, but was: " + denyAllClassName,
                denyAllClassName.toLowerCase().contains("deny"));
        assertTrue("Phase‑two filter should be an AllowAll filter, but was: " + allowAllClassName,
                allowAllClassName.toLowerCase().contains("allow"));
    }
}
