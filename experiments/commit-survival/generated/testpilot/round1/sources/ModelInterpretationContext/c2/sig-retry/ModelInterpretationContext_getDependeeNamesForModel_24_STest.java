package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.OptionHelper;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;

/**
 * Fixed test for {@link ModelInterpretationContext#getDependeeNamesForModel(String)}.
 *
 * The original test used APIs that are not present in the current Logback version:
 * <ul>
 *   <li>{@code OptionHelper} lives in {@code ch.qos.logback.core.joran.spi}.</li>
 *   <li>{@code BeanDescriptionCache} requires a {@link Context} argument.</li>
 *   <li>{@code Model} does not expose {@code getModelName()} – we provide a minimal concrete subclass.</li>
 *   <li>{@code ModelInterpretationContext} works with model *names* (String) rather than {@code Model}
 *       instances for the dependee‑tracking methods.</li>
 * </ul>
 */
public class ModelInterpretationContext_getDependeeNamesForModel_24_STest {

    /**
     * Minimal concrete {@link Model} implementation required for the test.
     */
    private static final class SimpleModel extends Model {
        private final String modelName;

        SimpleModel(String modelName) {
            this.modelName = modelName;
        }

        @Override
        public String getModelName() {
            return modelName;
        }
    }

    @Test
    public void testGetDependeeNamesForModel() {
        // -----------------------------------------------------------------
        // Set up the Logback infrastructure required by ModelInterpretationContext
        // -----------------------------------------------------------------
        Context context = new ContextBase();
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        BeanDescriptionCache beanCache = new BeanDescriptionCache(context);
        OptionHelper optionHelper = new OptionHelper();

        // -----------------------------------------------------------------
        // Create the interpretation context under test
        // -----------------------------------------------------------------
        ModelInterpretationContext mic = new ModelInterpretationContext(
                context, registry, beanCache, optionHelper);

        // -----------------------------------------------------------------
        // Prepare a simple model instance – the only thing the MIC cares about
        // is the model's name (a String)
        // -----------------------------------------------------------------
        Model model = new SimpleModel("myModel");
        String modelName = model.getModelName();

        // Initially there should be no dependee names for the model
        List<String> initiallyEmpty = mic.getDependeeNamesForModel(modelName);
        assertTrue("Expected no dependee names initially", initiallyEmpty.isEmpty());

        // Register two dependee names for the same model
        mic.addModelDependee(modelName, "firstDep");
        mic.addModelDependee(modelName, "secondDep");

        // Retrieve the list and verify its contents and order
        List<String> depNames = mic.getDependeeNamesForModel(modelName);
        assertThat("Dependee names should be returned in registration order",
                depNames, contains("firstDep", "secondDep"));
    }
}
