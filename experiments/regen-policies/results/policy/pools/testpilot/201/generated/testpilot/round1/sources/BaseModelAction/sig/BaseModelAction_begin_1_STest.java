package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class BaseModelAction_begin_1_STest {

    /**
     * Verify that {@code BaseModelAction#begin(...)} creates a {@link Model},
     * sets its tag name to the supplied element name and pushes it onto the
     * {@link SaxEventInterpretationContext}'s object stack.
     */
    @Test
    public void testBegin() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Mock the SAX Attributes – we do not need any real attributes for this test.
        Attributes attributes = Mockito.mock(Attributes.class);
        Mockito.when(attributes.getLength()).thenReturn(0);

        // Mock the interpretation context and capture the object that is pushed.
        SaxEventInterpretationContext ic = Mockito.mock(SaxEventInterpretationContext.class);
        ArgumentCaptor<Object> pushCaptor = ArgumentCaptor.forClass(Object.class);
        // No need to stub pushObject – the mock will record the call.

        // Create a concrete instance of BaseModelAction.  The abstract method
        // getModelClass() must be supplied; we simply return the generic Model class.
        BaseModelAction action = new BaseModelAction() {
            @Override
            protected Class<? extends Model> getModelClass() {
                return Model.class;
            }
        };

        // ----- act -----------------------------------------------------------
        // Invoke the method under test.
        action.begin(ic, "testElement", attributes);

        // ----- assert ---------------------------------------------------------
        // Verify that pushObject was called exactly once.
        Mockito.verify(ic, Mockito.times(1)).pushObject(pushCaptor.capture());

        // The captured object must be a Model.
        Object pushed = pushCaptor.getValue();
        assertNotNull("pushObject should have been called with a non‑null argument", pushed);
        assertTrue("The pushed object must be an instance of Model", pushed instanceof Model);
        Model model = (Model) pushed;

        // The Model's tag name must match the element name supplied to begin().
        // The Model class does not expose a public getter for the tag name, so we
        // obtain it via reflection (the field is named 'tagName' in Logback's source).
        Field tagField = model.getClass().getDeclaredField("tagName");
        tagField.setAccessible(true);
        String tagName = (String) tagField.get(model);
        assertEquals("The Model's tag name must be the element name passed to begin()", "testElement", tagName);
    }
}
