package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BaseModelAction_end_4_STest {

    @Test
    public void testEnd() throws ActionException {
        // Arrange: create mocks for the interpretation context and the model objects
        SaxEventInterpretationContext ic = Mockito.mock(SaxEventInterpretationContext.class);
        Model childModel = Mockito.mock(Model.class);
        Model parentModel = Mockito.mock(Model.class);

        // The context should first return the child model, then the parent model after pop
        Mockito.when(ic.peekObject()).thenReturn(childModel, parentModel);
        // popObject is a void method – no stubbing needed

        // Use an anonymous concrete subclass of BaseModelAction (the class itself is abstract)
        BaseModelAction action = new BaseModelAction() {};

        // Act: invoke the method under test
        action.end(ic, "anyName");

        // Assert: verify that the child was popped and added to the parent
        Mockito.verify(ic).popObject();
        Mockito.verify(parentModel).addChild(childModel);
    }
}
