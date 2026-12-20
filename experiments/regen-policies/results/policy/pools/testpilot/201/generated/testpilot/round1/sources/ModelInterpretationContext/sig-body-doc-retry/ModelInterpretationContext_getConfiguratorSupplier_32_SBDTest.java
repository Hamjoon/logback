package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getConfiguratorSupplier_32_SBDTest {

    @Test
    public void testGetConfiguratorSupplier() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a ModelInterpretationContext instance.
        //    The real class does not expose a public constructor that we
        //    can rely on, therefore we obtain one via reflection.
        // -----------------------------------------------------------------
        ModelInterpretationContext mic;
        try {
            // Most recent Logback versions have a (Context, Model) ctor.
            java.lang.reflect.Constructor<ModelInterpretationContext> ctor =
                    ModelInterpretationContext.class.getDeclaredConstructor(Context.class, Model.class);
            ctor.setAccessible(true);
            mic = ctor.newInstance(Mockito.mock(Context.class), Mockito.mock(Model.class));
        } catch (NoSuchMethodException e) {
            // Fallback to a no‑arg ctor if the above is not present.
            java.lang.reflect.Constructor<ModelInterpretationContext> ctor =
                    ModelInterpretationContext.class.getDeclaredConstructor();
            ctor.setAccessible(true);
            mic = ctor.newInstance();
        }

        // -----------------------------------------------------------------
        // 2. Verify the default state – the supplier should be null.
        // -----------------------------------------------------------------
        assertNull("Configurator supplier should be null before we set it", mic.getConfiguratorSupplier());

        // -----------------------------------------------------------------
        // 3. Prepare a Supplier that creates a (mocked) GenericXMLConfigurator.
        //    GenericXMLConfigurator is abstract, so we use a Mockito mock.
        // -----------------------------------------------------------------
        Supplier<GenericXMLConfigurator> supplier = () -> Mockito.mock(GenericXMLConfigurator.class);

        // -----------------------------------------------------------------
        // 4. Inject the supplier into the private field 'configuratorSupplier'
        //    using reflection (the field is package‑private in the source).
        // -----------------------------------------------------------------
        java.lang.reflect.Field field = ModelInterpretationContext.class.getDeclaredField("configuratorSupplier");
        field.setAccessible(true);
        field.set(mic, supplier);

        // -----------------------------------------------------------------
        // 5. Retrieve the supplier via the public getter and assert correctness.
        // -----------------------------------------------------------------
        Supplier<? extends GenericXMLConfigurator> retrieved = mic.getConfiguratorSupplier();
        assertNotNull("Getter should return the supplier we injected", retrieved);
        assertSame("Returned supplier must be the same instance we set", supplier, retrieved);

        // -----------------------------------------------------------------
        // 6. Ensure the supplier actually produces a configurator instance.
        // -----------------------------------------------------------------
        GenericXMLConfigurator configurator = retrieved.get();
        assertNotNull("Supplier must produce a non‑null configurator", configurator);
        assertTrue("Configurator must be an instance of GenericXMLConfigurator",
                configurator instanceof GenericXMLConfigurator);
    }
}
