package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.xml.sax.Attributes;
import ch.qos.logback.core.joran.spi.ActionException;

@ExtendWith(MockitoExtension.class)
class SimpleRuleStore_addRule_2_Test {

    private SimpleRuleStore ruleStore;

    /**
     * Simple {@link Action} implementation used for the “valid class name”
     * test case.
     */
    public static class TestAction extends Action {

//         @Override
//         public void begin(InterpretationContext ic, String name, Attributes attributes) throws ActionException {
//             // no‑op
//         }

//         @Override
//         public void end(InterpretationContext ic, String name) throws ActionException {
//             // no‑op
//         }

//         @Override
//         public void finish(InterpretationContext ic) throws ActionException {
//             // no‑op
//         }
    }

    /**
     * Simple, concrete Action used for the “valid class name” case.
     */
    public static class ValidAction extends Action {

//         @Override
//         public void begin(InterpretationContext ic, String name, Attributes attributes) throws ActionException {
//         }

//         @Override
//         public void end(InterpretationContext ic, String name) throws ActionException {
//         }

//         @Override
//         public void finish(InterpretationContext ic) throws ActionException {
//         }
    }

    /**
     * Class that does NOT extend Action – used to trigger a ClassCastException.
     */
    public static class NotAnAction {

        public NotAnAction() {
        }
    }

    /**
     * Action subclass whose constructor deliberately throws an exception.
     */
    public static class ThrowingAction extends Action {

        public ThrowingAction() {
            throw new RuntimeException("constructor failure");
        }

//         @Override
//         public void begin(InterpretationContext ic, String name, Attributes attributes) throws ActionException {
//         }

//         @Override
//         public void end(InterpretationContext ic, String name) throws ActionException {
//         }

//         @Override
//         public void finish(InterpretationContext ic) throws ActionException {
//         }
    }

    /**
     * Abstract Action subclass – cannot be instantiated.
     */
    public static abstract class AbstractAction extends Action {

//         @Override
//         public void begin(InterpretationContext ic, String name, Attributes attributes) throws ActionException {
//         }

//         @Override
//         public void end(InterpretationContext ic, String name) throws ActionException {
//         }

//         @Override
//         public void finish(InterpretationContext ic) throws ActionException {
//         }
    }

    /**
     * Interface (not a class) – instantiation will fail with InstantiationException.
     */
    public interface ActionInterface {
    }

    /**
     * Action subclass whose static initializer throws an exception.
     */
    public static class InitializerFailingAction extends Action {

        static {
            if (true) {
                throw new RuntimeException("static init failure");
            }
        }

//         @Override
//         public void begin(InterpretationContext ic, String name, Attributes attributes) throws ActionException {
//         }

//         @Override
//         public void end(InterpretationContext ic, String name) throws ActionException {
//         }

//         @Override
//         public void finish(InterpretationContext ic) throws ActionException {
//         }
    }

    /**
     * Action subclass with a private no‑arg constructor – illegal access.
     */
    public static class PrivateCtorAction extends Action {

        private PrivateCtorAction() {
            // private constructor
        }

//         @Override
//         public void begin(InterpretationContext ic, String name, Attributes attributes) throws ActionException {
//         }

//         @Override
//         public void end(InterpretationContext ic, String name) throws ActionException {
//         }

//         @Override
//         public void finish(InterpretationContext ic) throws ActionException {
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a fresh ContextBase for each test to avoid cross‑test contamination.
        ruleStore = new SimpleRuleStore(new ContextBase());
    }

    /**
     * Supplies the different combinations described in the JSON test cases.
     * The boolean flag indicates whether an error is expected (i.e. addError
     * should be invoked).
     */
    private static Stream<Arguments> errorScenarios() {
        return Stream.of(// null element selector – still a valid class name → no error
        Arguments.of(null, ValidAction.class.getName(), false, "null elementSelector with valid action"), // null actionClassName → error
        Arguments.of(new ElementSelector("/configuration"), null, true, "null actionClassName"), // empty actionClassName → error
        Arguments.of(new ElementSelector("/configuration"), "", true, "empty actionClassName"), // non‑existent class name → error
        Arguments.of(new ElementSelector("/configuration"), "com.example.actions.DoesNotExist", true, "non‑existent class name"), // class not implementing Action → error (ClassCastException)
        Arguments.of(new ElementSelector("/configuration"), NotAnAction.class.getName(), true, "class not implementing Action"), // Action constructor throws exception → error
        Arguments.of(new ElementSelector("/configuration"), ThrowingAction.class.getName(), true, "Action constructor throws exception"), // abstract Action subclass → error (InstantiationException)
        Arguments.of(new ElementSelector("/configuration"), AbstractAction.class.getName(), true, "abstract Action subclass cannot be instantiated"), // Action interface → error (InstantiationException)
        Arguments.of(new ElementSelector("/configuration"), ActionInterface.class.getName(), true, "Action interface cannot be instantiated"), // static initializer throws ExceptionInInitializerError → error
        Arguments.of(new ElementSelector("/configuration"), InitializerFailingAction.class.getName(), true, "static initializer throws ExceptionInInitializerError"), // private constructor → error (IllegalAccessException)
        Arguments.of(new ElementSelector("/configuration"), PrivateCtorAction.class.getName(), true, "private constructor causing IllegalAccessException"));
    }

    /**
     * When a valid Action class name is supplied the method should be able to
     * instantiate the Action, but (because the rule‑adding line is commented
     * out) the rule must **not** be stored.  Therefore {@code matchActions}
     * should return {@code null}.
     */
    @Test
    void addRule_withValidActionClass_doesNotStoreRule() {
        // GIVEN
        ElementSelector selector = new ElementSelector("a/b");
        String actionClassName = ValidAction.class.getName();
        // WHEN
        ruleStore.addRule(selector, actionClassName);
        // THEN
        Supplier<Action> supplier = ruleStore.matchActions(new ElementPath("a/b"));
        assertNull(supplier, "Rule should not be stored when using addRule(ElementSelector, String)");
    }

    /**
     * When an invalid class name is supplied the method should catch the
     * exception and report it via {@code addError}.  We verify that the
     * protected {@code addError(String, Throwable)} method is invoked.
     */
    @Test
    void addRule_withInvalidActionClass_reportsError() {
        // GIVEN
        SimpleRuleStore spyStore = spy(new SimpleRuleStore(new ContextBase()));
        ElementSelector selector = new ElementSelector("a/b");
        String bogusClassName = "com.this.does.not.Exist";
        // WHEN
        spyStore.addRule(selector, bogusClassName);
        // THEN
        // Verify that addError was called with a message containing the bogus class name
        // and that a Throwable (the original exception) was supplied.
        verify(spyStore, times(1)).addError(contains("Could not instantiate class [" + bogusClassName + "]"), any(Throwable.class));
    }

    /* --------------------------------------------------------------------- *
     *  2.  Parameterised error‑handling tests.
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => selector={0}, className={1}, expectError={2}")
    @MethodSource("errorScenarios")
    void addRule_errorScenarios(ElementSelector selector, String actionClassName, boolean expectError, String description) {
        // Spy the store so we can verify calls to the protected addError method.
        SimpleRuleStore spyStore = spy(new SimpleRuleStore(new ContextBase()));
        // WHEN
        spyStore.addRule(selector, actionClassName);
        // THEN
        if (expectError) {
            // an error must have been reported
            verify(spyStore, times(1)).addError(contains("Could not instantiate class [" + actionClassName + "]"), any(Throwable.class));
        } else {
            // no error should be reported
            verify(spyStore, never()).addError(anyString(), any(Throwable.class));
        }
    }

    /* --------------------------------------------------------------------- *
     *  3.  Null Context test – OptionHelper.instantiateByClassName will NPE.
     * --------------------------------------------------------------------- */
    @Test
    void addRule_withNullContext_reportsError() throws Exception {
        // GIVEN
        SimpleRuleStore spyStore = spy(new SimpleRuleStore(new ContextBase()));
        // force the protected 'context' field to null via reflection
        Field ctxField = ContextAwareBase.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        ctxField.set(spyStore, null);
        ElementSelector selector = new ElementSelector("/configuration");
        String actionClassName = ValidAction.class.getName();
        // WHEN
        spyStore.addRule(selector, actionClassName);
        // THEN
        verify(spyStore, times(1)).addError(contains("Could not instantiate class [" + actionClassName + "]"), any(Throwable.class));
    }
}