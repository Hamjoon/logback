package ch.qos.logback.core.sift;

import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;

import static org.junit.Assert.*;

public class AppenderFactoryUsingSiftModel_getSiftModel_3_STest {

    @Test
    public void testGetSiftModel() {
        // Arrange – create the factory under test
        AppenderFactoryUsingSiftModel factory = new AppenderFactoryUsingSiftModel();

        // Act – obtain the model that the factory builds
        Model model = factory.getSiftModel();

        // Assert – the model must be a non‑null SiftModel
        assertNotNull("The returned model should not be null", model);
        assertTrue("The returned model should be an instance of SiftModel",
                model instanceof SiftModel);

        SiftModel siftModel = (SiftModel) model;

        // The sift model must contain exactly two children: an AppenderModel and an ImplicitModel
        assertEquals("SiftModel should contain exactly two child models", 2, siftModel.getChildren().size());

        // Find the AppenderModel child
        AppenderModel appenderModel = null;
        ImplicitModel implicitModel = null;
        for (Model child : siftModel.getChildren()) {
            if (child instanceof AppenderModel) {
                appenderModel = (AppenderModel) child;
            } else if (child instanceof ImplicitModel) {
                implicitModel = (ImplicitModel) child;
            }
        }

        // Verify that both expected children are present
        assertNotNull("AppenderModel child should be present", appenderModel);
        assertNotNull("ImplicitModel child should be present", implicitModel);

        // The AppenderModel created by the factory is expected to have the name "appender"
        assertEquals("AppenderModel should have the name 'appender'",
                "appender", appenderModel.getName());

        // The ImplicitModel created by the factory is expected to have the name "implicit"
        assertEquals("ImplicitModel should have the name 'implicit'",
                "implicit", implicitModel.getName());
    }
}
