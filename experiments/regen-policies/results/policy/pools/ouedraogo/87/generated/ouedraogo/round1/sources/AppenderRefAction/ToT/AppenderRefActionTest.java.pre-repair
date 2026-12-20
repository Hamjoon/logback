package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class AppenderRefActionTest {

    /**
     * Helper that creates an {@link AppenderRefAction} and invokes the protected
     * {@code buildCurrentModel} method via reflection. The method is protected,
     * but because the test class resides in the same package we can call it
     * directly.
     */
    private Model invokeBuildCurrentModel(AppenderRefAction action,
                                          Attributes attrs) throws Exception {
        // Direct call – the method is package‑private protected, accessible here.
        return action.buildCurrentModel(null, "appender-ref", attrs);
    }

    @Test
    public void buildCurrentModel_setsRefWhenAttributePresent() throws Exception {
        // GIVEN
        AppenderRefAction action = new AppenderRefAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.REF_ATTRIBUTE, "CDATA", "myAppender");

        // WHEN
        Model model = invokeBuildCurrentModel(action, attrs);

        // THEN
        assertTrue("Returned model must be an AppenderRefModel", model instanceof AppenderRefModel);
        AppenderRefModel arm = (AppenderRefModel) model;
        assertEquals("The ref attribute should be stored unchanged", "myAppender", arm.getRef());
    }

    @Test
    public void buildCurrentModel_handlesMissingRefAttributeGracefully() throws Exception {
        // GIVEN
        AppenderRefAction action = new AppenderRefAction();
        // No REF_ATTRIBUTE added – the Attributes object is empty.
        AttributesImpl attrs = new AttributesImpl();

        // WHEN
        Model model = invokeBuildCurrentModel(action, attrs);

        // THEN
        assertTrue("Returned model must be an AppenderRefModel even when REF missing", model instanceof AppenderRefModel);
        AppenderRefModel arm = (AppenderRefModel) model;
        // According to the implementation, getValue returns null when the attribute is absent.
        assertNull("Ref should be null when the attribute is missing", arm.getRef());
    }

    @Test
    public void buildCurrentModel_acceptsEmptyStringRef() throws Exception {
        // GIVEN
        AppenderRefAction action = new AppenderRefAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.REF_ATTRIBUTE, "CDATA", "");

        // WHEN
        Model model = invokeBuildCurrentModel(action, attrs);

        // THEN
        assertTrue("Returned model must be an AppenderRefModel", model instanceof AppenderRefModel);
        AppenderRefModel arm = (AppenderRefModel) model;
        assertEquals("Empty string ref should be stored as empty string", "", arm.getRef());
    }

    @Test
    public void buildCurrentModel_returnsDistinctInstancesOnEachCall() throws Exception {
        // GIVEN
        AppenderRefAction action = new AppenderRefAction();
        AttributesImpl attrs1 = new AttributesImpl();
        attrs1.addAttribute("", "", JoranConstants.REF_ATTRIBUTE, "CDATA", "first");
        AttributesImpl attrs2 = new AttributesImpl();
        attrs2.addAttribute("", "", JoranConstants.REF_ATTRIBUTE, "CDATA", "second");

        // WHEN
        Model model1 = invokeBuildCurrentModel(action, attrs1);
        Model model2 = invokeBuildCurrentModel(action, attrs2);

        // THEN
        assertNotSame("Each invocation must create a new model instance", model1, model2);
        assertEquals("first", ((AppenderRefModel) model1).getRef());
        assertEquals("second", ((AppenderRefModel) model2).getRef());
    }
}
