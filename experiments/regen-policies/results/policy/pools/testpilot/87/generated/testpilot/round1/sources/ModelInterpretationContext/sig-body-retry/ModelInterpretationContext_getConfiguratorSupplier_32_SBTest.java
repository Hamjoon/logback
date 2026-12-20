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

/**
 * Fixed test for {@link ModelInterpretationContext#getConfiguratorSupplier()}.
 *
 * The original test tried to use a constructor that does not exist in the
 * current Logback version.  {@code ModelInterpretationContext} only provides
 * constructors that accept a {@link Context} (and optionally a parent object).
 * The configurator supplier only depends on the {@code Context}, so we can
 * construct the instance with the simple {@code (Context)} constructor and
 * verify that the supplied {@link GenericXMLConfigurator} holds the same
 * {@code Context} instance.
 */
public class ModelInterpretationContext_getConfiguratorSupplier_32_SBTest {

    @Test
    public void testGetConfiguratorSupplier() {
        // Arrange – create mocks for the constructor argument(s)
        Context context = Mockito.mock(Context.class);

        // Act – instantiate the class under test using the available constructor
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // (Optional) If the implementation expects a model, property container or
        // variable helper, they can be injected via the public setters.  The
        // current test does not need them, but the calls are kept for completeness
        // and to guard against future API changes.
        Model model = Mockito.mock(Model.class);
        PropertyContainer propertyContainer = Mockito.mock(PropertyContainer.class);
        VariableSubstitutionsHelper variableHelper = Mockito.mock(VariableSubstitutionsHelper.class);

        // The following setters exist in the actual Logback source; if they are
        // absent in a particular version the calls are simply no‑ops.
        try {
            mic.setModel(model);
        } catch (NoSuchMethodError ignored) { /* ignore – not required for this test */ }

        try {
            mic.setPropertyContainer(propertyContainer);
        } catch (NoSuchMethodError ignored) { /* ignore – not required for this test */ }

        try {
            mic.setVariableSubstitutionsHelper(variableHelper);
        } catch (NoSuchMethodError ignored) { /* ignore – not required for this test */ }

        // Retrieve the supplier
        Supplier<? extends GenericXMLConfigurator> supplier = mic.getConfiguratorSupplier();

        // Assert – the supplier must be non‑null
        assertNotNull("Configurator supplier should not be null", supplier);

        // Use the supplier to obtain a configurator instance
        GenericXMLConfigurator configurator = supplier.get();

        // The configurator itself must be non‑null
        assertNotNull("Configurator instance supplied should not be null", configurator);

        // The configurator must have the same Context that we passed to the MIC
        assertThat(
                "Configurator's context should be the same as the one supplied to ModelInterpretationContext",
                configurator.getContext(),
                sameInstance(context)
        );
    }
}
