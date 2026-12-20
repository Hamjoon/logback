package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.util.VariableSubstitutionsHelper;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.util.BeanDescriptionCache;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getConfiguratorSupplier_32_SDTest {

    @Test
    public void testGetConfiguratorSupplier() throws Exception {
        // -----------------------------------------------------------------
        // Prepare minimal (mocked) collaborators required by the constructor.
        // -----------------------------------------------------------------
        Model model = null; // not used for this test
        Context context = null; // not used for this test
        PropertyContainer propertyContainer = null; // not used for this test
        BeanDescriptionCache beanDescriptionCache = null; // not used for this test
        VariableSubstitutionsHelper variableSubstitutionsHelper = null; // not used for this test
        DefaultNestedComponentRegistry nestedComponentRegistry = null; // not used for this test

        // --------------------------------------------------------------
        // Instantiate ModelInterpretationContext via reflection.
        // The actual constructor signature in Logback is:
        //   ModelInterpretationContext(Model model,
        //                              Context context,
        //                              PropertyContainer propertyContainer,
        //                              BeanDescriptionCache beanDescriptionCache,
        //                              VariableSubstitutionsHelper variableSubstitutionsHelper,
        //                              DefaultNestedComponentRegistry nestedComponentRegistry)
        // --------------------------------------------------------------
        ModelInterpretationContext mic = ModelInterpretationContext.class
                .getDeclaredConstructor(Model.class, Context.class, PropertyContainer.class,
                        BeanDescriptionCache.class, VariableSubstitutionsHelper.class,
                        DefaultNestedComponentRegistry.class)
                .newInstance(model, context, propertyContainer,
                        beanDescriptionCache, variableSubstitutionsHelper,
                        nestedComponentRegistry);

        // --------------------------------------------------------------
        // Create a Supplier that returns a fresh GenericXMLConfigurator.
        // --------------------------------------------------------------
        Supplier<GenericXMLConfigurator> supplier = GenericXMLConfigurator::new;

        // --------------------------------------------------------------
        // Inject the supplier into the private field "configuratorSupplier".
        // If a public setter exists we would use it, but the reference
        // implementation only provides the getter, so we resort to reflection.
        // --------------------------------------------------------------
        Field field = ModelInterpretationContext.class.getDeclaredField("configuratorSupplier");
        field.setAccessible(true);
        field.set(mic, supplier);

        // --------------------------------------------------------------
        // Verify that getConfiguratorSupplier returns the same instance we set.
        // --------------------------------------------------------------
        Supplier<? extends GenericXMLConfigurator> returnedSupplier = mic.getConfiguratorSupplier();
        assertNotNull("The configurator supplier should not be null", returnedSupplier);
        assertSame("The returned supplier must be the one that was injected", supplier, returnedSupplier);

        // --------------------------------------------------------------
        // Additionally, ensure that the supplier actually creates a
        // GenericXMLConfigurator (or a subclass thereof).
        // --------------------------------------------------------------
        GenericXMLConfigurator configurator = returnedSupplier.get();
        assertNotNull("The configurator created by the supplier must not be null", configurator);
        assertTrue("The configurator must be an instance of GenericXMLConfigurator",
                configurator instanceof GenericXMLConfigurator);
    }
}
