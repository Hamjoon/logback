package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.util.VariableSubstitutionsHelper;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.sameInstance;

public class ModelInterpretationContext_getConfiguratorSupplier_32_SBTest {

    @Test
    public void testGetConfiguratorSupplier() {
        // Arrange – create mocks for the constructor arguments
        Model model = Mockito.mock(Model.class);
        Context context = Mockito.mock(Context.class);
        PropertyContainer propertyContainer = Mockito.mock(PropertyContainer.class);
        VariableSubstitutionsHelper variableHelper = Mockito.mock(VariableSubstitutionsHelper.class);

        // Act – instantiate the class under test
        ModelInterpretationContext mic = new ModelInterpretationContext(
                model,
                context,
                propertyContainer,
                variableHelper
        );

        // Retrieve the supplier
        Supplier<? extends GenericXMLConfigurator> supplier = mic.getConfiguratorSupplier();

        // Assert – the supplier must be non‑null
        assertNotNull("Configurator supplier should not be null", supplier);

        // Use the supplier to obtain a configurator instance
        GenericXMLConfigurator configurator = supplier.get();

        // The configurator itself must be non‑null
        assertNotNull("Configurator instance supplied should not be null", configurator);

        // The configurator must have the same Context that we passed to the MIC
        assertThat("Configurator's context should be the same as the one supplied to ModelInterpretationContext",
                configurator.getContext(), sameInstance(context));
    }
}
