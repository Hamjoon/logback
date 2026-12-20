package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class StatusListenerAction_buildCurrentModel_2_SBTest {

    /**
     * Verifies that {@link StatusListenerAction#buildCurrentModel(SaxEventInterpretationContext, String, Attributes)}
     * creates a {@link StatusListenerModel} and correctly copies the {@code class} attribute
     * into the model. The test also checks the behaviour when the attribute is absent.
     */
    @Test
    public void testBuildCurrentModel() {
        // ----- arrange -------------------------------------------------------
        // mock the interpretation context – it is not used by the method under test
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // mock Attributes with a present "class" attribute
        Attributes attrsWithClass = Mockito.mock(Attributes.class);
        String expectedClassName = "my.package.MyStatusListener";
        Mockito.when(attrsWithClass.getValue("class")).thenReturn(expectedClassName);

        // mock Attributes without a "class" attribute (returns null)
        Attributes attrsWithoutClass = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithoutClass.getValue("class")).thenReturn(null);

        // expose the protected method via a concrete subclass
        TestableStatusListenerAction action = new TestableStatusListenerAction();

        // ----- act -----------------------------------------------------------
        Model modelWithClass = action.callBuildCurrentModel(ctx, "dummyName", attrsWithClass);
        Model modelWithoutClass = action.callBuildCurrentModel(ctx, "dummyName", attrsWithoutClass);

        // ----- assert --------------------------------------------------------
        // the returned model must be a StatusListenerModel
        assertTrue(modelWithClass instanceof StatusListenerModel);
        assertTrue(modelWithoutClass instanceof StatusListenerModel);

        // when the attribute is present, the class name must be set
        StatusListenerModel slModelWithClass = (StatusListenerModel) modelWithClass;
        assertEquals(expectedClassName, slModelWithClass.getClassName());

        // when the attribute is missing, the class name must be null
        StatusListenerModel slModelWithoutClass = (StatusListenerModel) modelWithoutClass;
        assertNull(slModelWithoutClass.getClassName());
    }

    /**
     * Simple concrete subclass that makes the protected {@code buildCurrentModel}
     * method accessible for testing.
     */
    private static class TestableStatusListenerAction extends StatusListenerAction {
        Model callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                    String name,
                                    Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }
}
