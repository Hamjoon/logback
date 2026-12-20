package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.ParamModelHandler;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.AppenderModelHandler;
import ch.qos.logback.core.model.processor.ImplicitModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.PropertyModelHandler;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.List;

/**
 * Test for {@link AppenderFactoryUsingSiftModel#getSiftModel()}.
 */
public class AppenderFactoryUsingSiftModel_getSiftModel_3_STest {

    @Test
    public void testGetSiftModel() {
        // Arrange – create a factory and give it a (mocked) context.
        AppenderFactoryUsingSiftModel factory = new AppenderFactoryUsingSiftModel();
        Context mockContext = Mockito.mock(Context.class);
        factory.setContext(mockContext);

        // Act – obtain the sift model.
        Model model = factory.getSiftModel();

        // Assert – the model must be non‑null and of type SiftModel.
        assertNotNull("getSiftModel() returned null", model);
        assertTrue("Returned model is not a SiftModel", model instanceof SiftModel);
        SiftModel siftModel = (SiftModel) model;

        // The sift model should contain at least one child that is an AppenderModel.
        List<Model> children = siftModel.getChildren();
        assertNotNull("SiftModel children list is null", children);
        assertThat("SiftModel should contain an AppenderModel child",
                children, Matchers.hasItem(Matchers.instanceOf(AppenderModel.class)));

        // Additionally, verify that the AppenderModel child has a name attribute set (non‑empty).
        boolean hasNamedAppender = children.stream()
                .filter(AppenderModel.class::isInstance)
                .map(AppenderModel.class::cast)
                .anyMatch(am -> am.getName() != null && !am.getName().isEmpty());

        assertTrue("AppenderModel child should have a non‑empty name", hasNamedAppender);
    }
}
