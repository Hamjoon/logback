package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Test for {@link AppenderFactoryUsingSiftModel#getSiftModel()}.
 *
 * The original test failed because {@link AppenderFactoryUsingSiftModel}
 * does not have a no‑arg constructor nor a {@code setContext} method.
 * The factory must be instantiated with a {@link ModelInterpretationContext},
 * a {@link SiftModel} and a name.  This fixed test creates the required
 * objects, injects an {@link AppenderModel} child into the {@link SiftModel},
 * and then verifies that {@code getSiftModel()} returns the expected model
 * containing that child.
 */
public class AppenderFactoryUsingSiftModel_getSiftModel_3_STest {

    @Test
    public void testGetSiftModel() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the Logback context that will be used by the ModelInterpretationContext.
        Context mockContext = Mockito.mock(Context.class);

        // Build a ModelInterpretationContext that wraps the mocked Context.
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Create a SiftModel and give it an AppenderModel child with a non‑empty name.
        SiftModel siftModel = new SiftModel();
        AppenderModel appenderModel = new AppenderModel();
        appenderModel.setName("myAppender");
        siftModel.addChild(appenderModel);   // Model provides addChild(Model)

        // Instantiate the factory with the required constructor arguments.
        AppenderFactoryUsingSiftModel<?> factory =
                new AppenderFactoryUsingSiftModel<>(mic, siftModel, "testFactory");

        // ----- Act -----------------------------------------------------------
        Model model = factory.getSiftModel();

        // ----- Assert --------------------------------------------------------
        assertNotNull("getSiftModel() returned null", model);
        assertTrue("Returned model is not a SiftModel", model instanceof SiftModel);
        SiftModel returnedSiftModel = (SiftModel) model;

        // Use reflection to obtain the (possibly non‑public) children list.
        Field childrenField = SiftModel.class.getDeclaredField("children");
        childrenField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Model> children = (List<Model>) childrenField.get(returnedSiftModel);

        assertNotNull("SiftModel children list is null", children);
        assertThat("SiftModel should contain an AppenderModel child",
                children, hasItem(instanceOf(AppenderModel.class)));

        // Verify that the AppenderModel child has a non‑empty name.
        boolean hasNamedAppender = children.stream()
                .filter(AppenderModel.class::isInstance)
                .map(AppenderModel.class::cast)
                .anyMatch(am -> am.getName() != null && !am.getName().isEmpty());

        assertTrue("AppenderModel child should have a non‑empty name", hasNamedAppender);
    }
}
