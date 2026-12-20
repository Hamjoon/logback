package ch.qos.logback.core.sift;

import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.spi.ModelInterpretationContext;
import org.junit.Test;

import static org.junit.Assert.*;

public class AppenderFactoryUsingSiftModel_getSiftModel_3_STest {

    @Test
    public void testGetSiftModel() {
        // Arrange – create the factory under test.
        // The constructor of AppenderFactoryUsingSiftModel requires a ModelInterpretationContext,
        // a parent Model and a String (the name of the factory). For the purpose of this test
        // the first two arguments are not used, so we can safely pass null.
        AppenderFactoryUsingSiftModel<?> factory =
                new AppenderFactoryUsingSiftModel<>(null, null, "testFactory");

        // Act – obtain the model that the factory builds.
        Model model = factory.getSiftModel();

        // Assert – the model must be a non‑null SiftModel.
        assertNotNull("The returned model should not be null", model);
        assertTrue("The returned model should be an instance of SiftModel",
                model instanceof SiftModel);

        SiftModel siftModel = (SiftModel) model;

        // The SiftModel should expose its two children via dedicated getters.
        AppenderModel appenderModel = siftModel.getAppenderModel();
        ImplicitModel implicitModel = siftModel.getImplicitModel();

        // Verify that both expected children are present.
        assertNotNull("AppenderModel child should be present", appenderModel);
        assertNotNull("ImplicitModel child should be present", implicitModel);

        // The AppenderModel created by the factory is expected to have the name "appender".
        assertEquals("AppenderModel should have the name 'appender'",
                "appender", appenderModel.getName());

        // The ImplicitModel created by the factory is expected to have the name "implicit".
        assertEquals("ImplicitModel should have the name 'implicit'",
                "implicit", implicitModel.getName());
    }
}
