package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.classic.LoggerContext;
import org.junit.Test;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class BaseModelAction_begin_1_STest {

    /**
     * A minimal concrete implementation of {@link BaseModelAction} that simply
     * creates a new {@link Model} instance.  The real {@code BaseModelAction}
     * class is abstract, so we need a concrete subclass for testing.
     */
    private static class ConcreteBaseModelAction extends BaseModelAction {
        @Override
        protected Model buildModel() {
            return new Model();
        }
    }

    @Test
    public void testBegin() throws ActionException {
        // -----------------------------------------------------------------
        // 1. Set up a real interpretation context (no mocking required)
        // -----------------------------------------------------------------
        LoggerContext loggerContext = new LoggerContext();
        SaxEventInterpretationContext context = new SaxEventInterpretationContext(loggerContext);

        // -----------------------------------------------------------------
        // 2. Create a mock Attributes object with two attributes
        // -----------------------------------------------------------------
        Attributes attrs = new Attributes() {
            private final String[] names = {"attr1", "attr2"};
            private final String[] values = {"value1", "value2"};

            @Override public int getLength() { return names.length; }
            @Override public String getURI(int index) { return ""; }
            @Override public String getLocalName(int index) { return names[index]; }
            @Override public String getQName(int index) { return names[index]; }
            @Override public String getType(int index) { return "CDATA"; }
            @Override public String getValue(int index) { return values[index]; }
            @Override public int getIndex(String uri, String localName) { return -1; }
            @Override public int getIndex(String qName) { return -1; }
            @Override public String getType(String uri, String localName) { return null; }
            @Override public String getType(String qName) { return null; }
            @Override public String getValue(String uri, String localName) { return null; }
            @Override public String getValue(String qName) { return null; }
        };

        // -----------------------------------------------------------------
        // 3. Use the concrete action and invoke begin()
        // -----------------------------------------------------------------
        BaseModelAction action = new ConcreteBaseModelAction();
        action.begin(context, "testElement", attrs);

        // -----------------------------------------------------------------
        // 4. Retrieve the object that the action pushed onto the stack
        // -----------------------------------------------------------------
        Object pushed = context.peekObject();
        assertNotNull("An object should have been pushed onto the context stack", pushed);
        assertTrue("Pushed object should be a Model", pushed instanceof Model);

        Model model = (Model) pushed;

        // -----------------------------------------------------------------
        // 5. Verify that the model was populated correctly
        // -----------------------------------------------------------------
        assertEquals("testElement", model.getName());
        assertEquals("value1", model.getAttribute("attr1"));
        assertEquals("value2", model.getAttribute("attr2"));
    }
}
