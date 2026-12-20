import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
// import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.joran.spi.ActionException;
import org.xml.sax.Attributes;

@ExtendWith(MockitoExtension.class)
class SimpleRuleStore_addRule_2_Test {

    /**
     * The object under test – a spy so that we can verify protected calls.
     */
    private SimpleRuleStore spyStore;

    /**
     * Minimal valid Action implementation.
     */
    public static class XAction extends Action {

//         @Override
//         public void begin(InterpretationContext ec, String name, Attributes attributes) throws ActionException {
//         }

//         @Override
//         public void end(InterpretationContext ec, String name) throws ActionException {
//         }

//         @Override
//         public void finish(InterpretationContext ec) throws ActionException {
//         }
    }

    /**
     * Class that does NOT extend Action – used for the “wrong type” test.
     */
    public static class NotAnAction {
    }

    /**
     * Abstract Action subclass – cannot be instantiated.
     */
    public static abstract class AbstractDummyAction extends Action {

//         @Override
//         public void begin(InterpretationContext ec, String name, Attributes attributes) throws ActionException {
//         }

//         @Override
//         public void end(InterpretationContext ec, String name) throws ActionException {
//         }

//         @Override
//         public void finish(InterpretationContext ec) throws ActionException {
//         }
    }

    /**
     * Action with only a non‑default constructor.
     */
    public static class NoDefaultCtorAction extends Action {

        public NoDefaultCtorAction(String dummy) {
        }

//         @Override
//         public void begin(InterpretationContext ec, String name, Attributes attributes) throws ActionException {
//         }

//         @Override
//         public void end(InterpretationContext ec, String name) throws ActionException {
//         }

//         @Override
//         public void finish(InterpretationContext ec) throws ActionException {
//         }
    }

    /**
     * Action whose default constructor deliberately throws.
     */
    public static class FailingCtorAction extends Action {

        public FailingCtorAction() {
            throw new RuntimeException("constructor failure");
        }

//         @Override
//         public void begin(InterpretationContext ec, String name, Attributes attributes) throws ActionException {
//         }

//         @Override
//         public void end(InterpretationContext ec, String name) throws ActionException {
//         }

//         @Override
//         public void finish(InterpretationContext ec) throws ActionException {
//         }
    }

    /**
     * Action that triggers a NoClassDefFoundError in a static initializer.
     */
    public static class DependencyMissingAction extends Action {

        static {
            // Simulate a missing dependency at class‑loading time
            if (true) {
                throw new NoClassDefFoundError("Missing dependency");
            }
        }

//         @Override
//         public void begin(InterpretationContext ec, String name, Attributes attributes) throws ActionException {
//         }

//         @Override
//         public void end(InterpretationContext ec, String name) throws ActionException {
//         }

//         @Override
//         public void finish(InterpretationContext ec) throws ActionException {
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // a real Context is required because SimpleRuleStore uses it for error reporting
        ContextBase context = new ContextBase();
        SimpleRuleStore realStore = new SimpleRuleStore(context);
        // spy the real instance to intercept protected addError calls
//         spyStore = Mockito.spy(realStore);
    }

    @AfterEach
    void teardownAfterEach() {
        // reset the spy to avoid cross‑test interference
//         Mockito.reset(spyStore);
    }

    @Test
    void addRule_withValidActionClass_doesNotReportError() {
        // GIVEN
        ElementSelector selector = new ElementSelector("a/b");
        // fully‑qualified name
        String validClassName = SimpleRuleStore_addRule_2_Test.XAction.class.getName();
        // WHEN
        assertDoesNotThrow(() -> spyStore.addRule(selector, validClassName));
        // THEN
        // No call to the protected addError method should have been made
        verify(spyStore, never()).addError(anyString(), any(Throwable.class));
    }

    @Test
    void addRule_withInvalidActionClass_reportsError() {
        // GIVEN
        ElementSelector selector = new ElementSelector("a/b");
        String bogusClassName = "non.existent.FooBar";
        // WHEN
        assertDoesNotThrow(() -> spyStore.addRule(selector, bogusClassName));
        // THEN
        // The method should have called addError exactly once with a message that
        // contains the class name we passed.
        ArgumentCaptor<String> msgCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Throwable> thrCaptor = ArgumentCaptor.forClass(Throwable.class);
        verify(spyStore, times(1)).addError(msgCaptor.capture(), thrCaptor.capture());
        String reportedMsg = msgCaptor.getValue();
        assertTrue(reportedMsg.contains(bogusClassName), "Error message should contain the problematic class name");
        assertNotNull(thrCaptor.getValue(), "A throwable (the cause) should be attached to the error");
    }

    @Test
    void addRule_withNonExistentClass_reportsError() {
        // GIVEN
        ElementSelector selector = new ElementSelector("missing");
        String bogusClassName = "non.existent.ClassName";
        // WHEN
        assertDoesNotThrow(() -> spyStore.addRule(selector, bogusClassName));
        // THEN
        ArgumentCaptor<String> msgCap = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Throwable> thrCap = ArgumentCaptor.forClass(Throwable.class);
        verify(spyStore, times(1)).addError(msgCap.capture(), thrCap.capture());
        assertTrue(msgCap.getValue().contains(bogusClassName), "Error message must contain the problematic class name");
        assertNotNull(thrCap.getValue(), "The cause of the error should be attached");
    }

    @Test
    void addRule_withClassNotExtendingAction_reportsError() {
        // GIVEN
        ElementSelector selector = new ElementSelector("wrongtype");
        // java.lang.String does not extend Action
        String className = String.class.getName();
        // WHEN
        assertDoesNotThrow(() -> spyStore.addRule(selector, className));
        // THEN
        verify(spyStore, times(1)).addError(contains(className), any(Throwable.class));
    }

    @Test
    void addRule_withNullActionClassName_reportsError() {
        // GIVEN
        ElementSelector selector = new ElementSelector("nullclass");
        String className = null;
        // WHEN
        assertDoesNotThrow(() -> spyStore.addRule(selector, className));
        // THEN
        verify(spyStore, times(1)).addError(contains("null"), any(Throwable.class));
    }

    @Test
    void addRule_withNullElementSelector_doesNotReportError() {
        // GIVEN
        ElementSelector selector = null;
        String className = SimpleRuleStore_addRule_2_Test.XAction.class.getName();
        // WHEN
        assertDoesNotThrow(() -> spyStore.addRule(selector, className));
        // THEN
        verify(spyStore, never()).addError(anyString(), any(Throwable.class));
    }

    @Test
    void addRule_withEmptyClassName_reportsError() {
        // GIVEN
        ElementSelector selector = new ElementSelector("empty");
        String className = "";
        // WHEN
        assertDoesNotThrow(() -> spyStore.addRule(selector, className));
        // THEN
        verify(spyStore, times(1)).addError(contains("[]"), any(Throwable.class));
    }

    @Test
    void addRule_withWhitespaceClassName_reportsError() {
        // GIVEN
        ElementSelector selector = new ElementSelector("ws");
        String className = "   ";
        // WHEN
        assertDoesNotThrow(() -> spyStore.addRule(selector, className));
        // THEN
        verify(spyStore, times(1)).addError(contains("[   ]"), any(Throwable.class));
    }

    @Test
    void addRule_withAbstractActionClass_reportsError() {
        // GIVEN
        ElementSelector selector = new ElementSelector("abstract");
        String className = SimpleRuleStore_addRule_2_Test.AbstractDummyAction.class.getName();
        // WHEN
        assertDoesNotThrow(() -> spyStore.addRule(selector, className));
        // THEN
        verify(spyStore, times(1)).addError(contains(className), any(Throwable.class));
    }

    @Test
    void addRule_withNoDefaultConstructor_reportsError() {
        // GIVEN
        ElementSelector selector = new ElementSelector("nodefault");
        String className = SimpleRuleStore_addRule_2_Test.NoDefaultCtorAction.class.getName();
        // WHEN
        assertDoesNotThrow(() -> spyStore.addRule(selector, className));
        // THEN
        verify(spyStore, times(1)).addError(contains(className), any(Throwable.class));
    }

    @Test
    void addRule_withConstructorThrowsException_reportsError() {
        // GIVEN
        ElementSelector selector = new ElementSelector("ctorfail");
        String className = SimpleRuleStore_addRule_2_Test.FailingCtorAction.class.getName();
        // WHEN
        assertDoesNotThrow(() -> spyStore.addRule(selector, className));
        // THEN
        ArgumentCaptor<String> msgCap = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Throwable> thrCap = ArgumentCaptor.forClass(Throwable.class);
        verify(spyStore, times(1)).addError(msgCap.capture(), thrCap.capture());
        assertTrue(msgCap.getValue().contains(className));
        assertNotNull(thrCap.getValue());
        assertTrue(thrCap.getValue() instanceof RuntimeException);
        assertEquals("constructor failure", thrCap.getValue().getMessage());
    }

    @Test
    void addRule_withClassMissingDependency_propagatesError() {
        // GIVEN
        ElementSelector selector = new ElementSelector("missingdep");
        String className = SimpleRuleStore_addRule_2_Test.DependencyMissingAction.class.getName();
        // WHEN / THEN
        // NoClassDefFoundError is an Error, not an Exception, so it should escape addRule.
        assertThrows(NoClassDefFoundError.class, () -> spyStore.addRule(selector, className));
        // The method should not have called addError because the Error is not caught.
        verify(spyStore, never()).addError(anyString(), any(Throwable.class));
    }
}