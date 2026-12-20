package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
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

        // Use a real interpretation context (no need to mock pushObject).
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext();

        // Create a concrete instance of BaseModelAction.  The abstract methods
        // getModelClass() and buildCurrentModel(...) must be supplied.
        BaseModelAction action = new BaseModelAction() {
            @Override
            protected Class<? extends Model> getModelClass() {
                return Model.class;
            }

            @Override
            protected Model buildCurrentModel(SaxEventInterpretationContext ic,
                                              String elementName,
                                              Attributes attributes) throws ActionException {
                try {
                    // Simple instantiation – Model has a public no‑arg constructor.
                    return getModelClass().newInstance();
                } catch (Exception e) {
                    throw new ActionException(e);
                }
            }
        };

        // ----- act -----------------------------------------------------------
        // Invoke the method under test.
        action.begin(ic, "testElement", attributes);

        // ----- assert ---------------------------------------------------------
        // The model should now be on top of the context's object stack.
        Object pushed = ic.peekObject();
        assertNotNull("pushObject should have placed a non‑null object on the stack", pushed);
        assertTrue("The pushed object must be an instance of Model", pushed instanceof Model);
        Model model = (Model) pushed;

        // The Model's tag name must match the element name supplied to begin().
        // The Model class does not expose a public getter for the tag name, so we
        // obtain it via reflection (the field is named 'tagName' in Logback's source).
        Field tagField = model.getClass().getDeclaredField("tagName");
        tagField.setAccessible(true);
        String tagName = (String) tagField.get(model);
        assertEquals("The Model's tag name must be the element name passed to begin()",
                     "testElement", tagName);
    }
}
