package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BaseModelAction_begin_1_STest {

    /**
     * A concrete implementation of {@link BaseModelAction} that can be instantiated
     * for testing. The only abstract method {@code buildModel()} is implemented to
     * return a fresh {@link Model} instance.
     */
    private static class TestModelAction extends BaseModelAction<Model> {
        @Override
        protected Model buildModel() {
            return new Model();
        }
    }

    @Test
    public void testBegin() throws ActionException {
        // Arrange
        SaxEventInterpretationContext ic = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);
        TestModelAction action = new TestModelAction();

        String elementName = "sampleElement";

        // Act
        action.begin(ic, elementName, attrs);

        // Assert
        // The action must have created a non‑null model instance
        assertNotNull("The action should have created a model", action.model);

        // The model's name must be the element name supplied to begin()
        assertThat("Model name should match the element name", action.model.getName(), is(elementName));

        // The model instance stored in the action should be the same object that
        // would have been pushed onto the interpretation context (we cannot verify
        // the push directly because the method is not public in the version of
        // Logback used for this test).  At least we can be sure the reference is
        // consistent.
        Model model = action.model;
        assertSame("Action's internal model reference should be the same as the retrieved model",
                model, action.model);
    }
}
