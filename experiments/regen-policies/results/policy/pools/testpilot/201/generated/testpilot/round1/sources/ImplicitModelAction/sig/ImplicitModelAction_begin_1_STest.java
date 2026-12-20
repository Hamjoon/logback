package ch.qos.logback.core.joran.action;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import org.junit.Test;
import org.mockito.ArgumentMatcher;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ImplicitModelAction_begin_1_STest {

    @Test
    public void testBegin() throws ActionException {
        // Arrange: mock the interpretation context and the SAX attributes
        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);
        Attributes attrs = mock(Attributes.class);

        // By default, ctx.peekObject() returns null (no object on the stack)
        // This mimics the situation where no model has been pushed yet.
        when(ctx.peekObject()).thenReturn(null);

        // Act: invoke the method under test
        ImplicitModelAction action = new ImplicitModelAction();
        action.begin(ctx, "implicitModel", attrs);

        // Assert: verify that a new ImplicitModel instance was pushed onto the context stack
        verify(ctx, times(1)).pushObject(argThat(new ArgumentMatcher<Object>() {
            @Override
            public boolean matches(Object argument) {
                return argument instanceof ImplicitModel;
            }

            @Override
            public String toString() {
                return "Argument is an instance of ImplicitModel";
            }
        }));

        // No other interactions with the context should have occurred
        verifyNoMoreInteractions(ctx);
    }
}
