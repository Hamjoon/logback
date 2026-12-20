package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class SimpleRuleStore_addRule_3_SBTest {

    /**
     * Verifies that {@link SimpleRuleStore#addRule(ElementSelector, String)} correctly
     * instantiates a valid {@link Action} class and registers it, and that it reports an
     * error when the class cannot be instantiated.
     */
    @Test
    public void testAddRule() {
        // --------------------------------------------------------------------
        // 1. Successful instantiation and registration of a valid Action class
        // --------------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        SimpleRuleStore store = new SimpleRuleStore(mockContext);

        ElementSelector validSelector = new ElementSelector("valid");
        store.addRule(validSelector, DummyAction.class.getName());

        // The rule store should now return an instance of DummyAction for the selector.
        ElementPath validPath = new ElementPath("valid");
        Action retrieved = store.getActionForElementPath(validPath);
        assertNotNull("Action should have been registered", retrieved);
        assertTrue("Registered action should be an instance of DummyAction",
                retrieved instanceof DummyAction);

        // --------------------------------------------------------------------
        // 2. Failure case – class name does not exist, an error must be logged
        // --------------------------------------------------------------------
        SimpleRuleStore spyStore = Mockito.spy(new SimpleRuleStore(mockContext));

        ElementSelector badSelector = new ElementSelector("bad");
        spyStore.addRule(badSelector, "non.existent.ClassName");

        // Verify that addError(String, Throwable) was invoked with a message containing
        // the expected text.
        Mockito.verify(spyStore).addError(
                Mockito.argThat(msg -> msg != null && msg.contains("Could not instantiate class")),
                Mockito.any(Throwable.class));
    }

    /**
     * Minimal {@link Action} implementation used for the successful‑instantiation test.
     */
    public static class DummyAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext ic, String name, Attributes attributes) {
            // no‑op
        }

        @Override
        public void end(SaxEventInterpretationContext ic, String name) {
            // no‑op
        }
    }
}
