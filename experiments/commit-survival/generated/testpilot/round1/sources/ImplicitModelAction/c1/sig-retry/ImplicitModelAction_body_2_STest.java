package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link ImplicitModelAction#body(SaxEventInterpretationContext, String)}.
 */
public class ImplicitModelAction_body_2_STest {

    @Test
    public void testBody() throws Exception {
        // Arrange: create a real interpretation context and push an ImplicitModel onto its stack
        SaxEventInterpretationContext ec = new SaxEventInterpretationContext();
        ImplicitModel model = new ImplicitModel();
        ec.pushObject(model);                     // now ec.peekObject() will return the model

        // Act: invoke the method under test
        ImplicitModelAction action = new ImplicitModelAction();
        String expectedBody = "sample body text";
        action.body(ec, expectedBody);

        // Assert: the body should have been stored in the model.
        // Use reflection to support both possible API versions (with or without a getter).
        String actualBody;
        try {
            // Preferred: a public getBody() method exists
            Method getBody = ImplicitModel.class.getMethod("getBody");
            actualBody = (String) getBody.invoke(model);
        } catch (NoSuchMethodException nsme) {
            // Fallback: access the private 'body' field directly
            Field bodyField = ImplicitModel.class.getDeclaredField("body");
            bodyField.setAccessible(true);
            actualBody = (String) bodyField.get(model);
        }

        assertEquals("The body text should be set on the ImplicitModel", expectedBody, actualBody);
    }
}
