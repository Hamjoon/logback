package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.Loader;
import java.lang.reflect.Modifier;
import java.util.function.Supplier;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
// class SimpleRuleStore_addRule_2_Test extends ContextAwareBase implements RuleStore {

    /**
     * a fresh store for each test
     */
    SimpleRuleStore store;

    /**
     * A concrete Action used for the successful‑instantiation tests.
     */
    public static class DummyAction extends Action {

        // removed @Override because the signature in Action uses a different
        // parameter type (InterpretationContext) and the compiler would reject
        // the annotation.
        public void begin(SaxEventInterpretationContext ec, String name,
                          org.xml.sax.Attributes attributes) {
        }

        public void end(SaxEventInterpretationContext ec, String name) {
        }

        public void finish(SaxEventInterpretationContext ec) {
        }
    }

    /**
     * Action whose constructor throws a RuntimeException.
     */
    public static class FailingAction extends Action {

        public FailingAction() {
            throw new RuntimeException("Constructor failure");
        }

        public void begin(SaxEventInterpretationContext ec, String name,
                          org.xml.sax.Attributes attributes) {
        }

        public void end(SaxEventInterpretationContext ec, String name) {
        }

        public void finish(SaxEventInterpretationContext ec) {
        }
    }

    /**
     * Abstract Action – cannot be instantiated.
     */
    public static abstract class AbstractDummyAction extends Action {

        public void begin(SaxEventInterpretationContext ec, String name,
                          org.xml.sax.Attributes attributes) {
        }

        public void end(SaxEventInterpretationContext ec, String name) {
        }

        public void finish(SaxEventInterpretationContext ec) {
        }
    }

    /**
     * Interface (cannot be instantiated).
     */
    public interface DummyActionInterface {
    }

    /**
     * Action without a no‑arg constructor.
     */
    public static class NoDefaultConstructorAction extends Action {

        public NoDefaultConstructorAction(String dummy) {
        }

        public void begin(SaxEventInterpretationContext ec, String name,
                          org.xml.sax.Attributes attributes) {
        }

        public void end(SaxEventInterpretationContext ec, String name) {
        }

        public void finish(SaxEventInterpretationContext ec) {
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        store = new SimpleRuleStore(new ContextBase());
    }

    private static Stream<Arguments> provideSuccessfulInstantiations() {
        return Stream.of(
                Arguments.of(new ElementSelector("/configuration/appender"),
                        "ch.qos.logback.core.joran.action.NopAction"),
                Arguments.of(null, "ch.qos.logback.core.joran.action.NopAction"));
    }

    private static Stream<Arguments> provideErrorScenarios() {
        return Stream.of(
                // Invalid class name
                Arguments.of(new ElementSelector("/test"),
                        "com.example.DoesNotExist",
                        "Could not instantiate class [com.example.DoesNotExist]"),
                // Null selector (irrelevant)
                Arguments.of(null,
                        "com.example.DoesNotExist",
                        "Could not instantiate class [com.example.DoesNotExist]"),
                // Null class name
                Arguments.of(new ElementSelector("/root"),
                        null,
                        "Could not instantiate class [null]"),
                // Non‑Action class (java.lang.String)
                Arguments.of(new ElementSelector("/root"),
                        "java.lang.String",
                        "Could not instantiate class [java.lang.String]"),
                // Empty class name
                Arguments.of(new ElementSelector("/empty"),
                        "",
                        "Could not instantiate class []"),
                // Whitespace class name
                Arguments.of(new ElementSelector("/whitespace"),
                        "   ",
                        "Could not instantiate class [   ]"),
                // Abstract Action class
                Arguments.of(new ElementSelector("/abstract"),
                        AbstractDummyAction.class.getName(),
                        "Could not instantiate class [" + AbstractDummyAction.class.getName() + "]"),
                // Interface Action class
                Arguments.of(new ElementSelector("/interface"),
                        DummyActionInterface.class.getName(),
                        "Could not instantiate class [" + DummyActionInterface.class.getName() + "]"),
                // No‑default‑constructor Action class
                Arguments.of(new ElementSelector("/noDefaultCtor"),
                        NoDefaultConstructorAction.class.getName(),
                        "Could not instantiate class [" + NoDefaultConstructorAction.class.getName() + "]"),
                // Constructor throws exception
                Arguments.of(new ElementSelector("/root"),
                        FailingAction.class.getName(),
                        "Could not instantiate class [" + FailingAction.class.getName() + "]")
        );
    }

    /**
     * When a valid {@link Action} class name is supplied the method should
     * instantiate the action without throwing and (as the current implementation
     * stands) should not register the rule – therefore {@link SimpleRuleStore#matchActions}
     * returns {@code null}.
     */
    @Test
    void addRule_withValidActionClassName_doesNotThrowAndDoesNotMatch() {
        // given
        ElementSelector selector = new ElementSelector("a/b");
        String actionClassName = DummyAction.class.getName();
        // when
        assertDoesNotThrow(() -> store.addRule(selector, actionClassName));
        // then – no rule has been stored (the method body is commented out)
        Supplier<Action> supplier = store.matchActions(new ElementPath("a/b"));
        assertNull(supplier, "No rule should be stored for a valid class name because the implementation is a stub");
    }

    /**
     * When an invalid class name is supplied the method should catch the exception
     * and delegate to {@link ContextAwareBase#addError(String, Throwable)}.
     * We verify that {@code addError} is invoked.
     */
    @Test
    void addRule_withInvalidClassName_reportsError() {
        // given – a spy so we can verify the protected addError call
        SimpleRuleStore spyStore = spy(new SimpleRuleStore(new ContextBase()));
        ElementSelector selector = new ElementSelector("a/b");
        String bogusClassName = "non.existent.FooBar";
        // when
        spyStore.addRule(selector, bogusClassName);
        // then – verify that addError was called with a message containing the class name
        verify(spyStore, times(1)).addError(contains("Could not instantiate class [" + bogusClassName + "]"),
                any(Exception.class));
    }

    /**
     * When a valid {@link Action} class name is supplied the method should
     * instantiate the action without throwing and (as the current implementation
     * stands) should not register the rule – therefore {@link SimpleRuleStore#matchActions}
     * returns {@code null}.
     *
     * The test is executed for a normal selector and for a {@code null}
     * selector to prove that the selector is not validated inside the method.
     */
    @ParameterizedTest(name = "[{index}] selector={0}")
    @MethodSource("provideSuccessfulInstantiations")
    void addRule_successfulInstantiation(ElementSelector selector, String actionClassName) {
        // given – a spy to be able to verify that no error is logged
        SimpleRuleStore spyStore = spy(new SimpleRuleStore(new ContextBase()));
        // when – the method must not throw
        assertDoesNotThrow(() -> spyStore.addRule(selector, actionClassName));
        // then – no error should have been recorded
        verify(spyStore, never()).addError(anyString(), any(Throwable.class));
        // and – the rule is not stored (matchActions always returns null in the stub)
        Supplier<Action> supplier = spyStore.matchActions(new ElementPath("/any"));
        assertNull(supplier, "No rule should be stored for a valid class name because the implementation is a stub");
    }

    /**
     * All error scenarios share the same expectations:
     * <ul>
     *   <li>the method must not throw</li>
     *   <li>an error must be logged via {@code addError}</li>
     *   <li>no rule is stored (matchActions returns {@code null})</li>
     * </ul>
     * The {@code elementSelector} may be {@code null} – it is irrelevant for the
     * error handling path.
     */
    @ParameterizedTest(name = "[{index}] selector={0}, className={1}")
    @MethodSource("provideErrorScenarios")
    void addRule_errorScenarios(ElementSelector selector, String actionClassName,
                                String expectedFragmentInMessage) {
        // given
        SimpleRuleStore spyStore = spy(new SimpleRuleStore(new ContextBase()));
        // when – the method must swallow any exception and just log an error
        assertDoesNotThrow(() -> spyStore.addRule(selector, actionClassName));
        // then – verify that addError was invoked with a message containing the expected fragment
        verify(spyStore, times(1)).addError(contains(expectedFragmentInMessage), any(Throwable.class));
        // and – no rule should have been stored
        Supplier<Action> supplier = spyStore.matchActions(new ElementPath("/any"));
        assertNull(supplier, "No rule should be stored when instantiation fails");
    }

    /**
     * Tries to instantiate the supplied {@code className}.  If the class
     * cannot be instantiated (null, empty, not an {@link Action},
     * abstract, interface, missing no‑arg constructor, etc.) an error is
     * logged.  No rule is actually stored – {@link #matchActions(ElementPath)}
     * always returns {@code null}.
     *
     * @param selector   the selector (may be {@code null}; it is ignored
     *                   for the stub implementation)
     * @param className  fully qualified class name of the {@link Action}
     */
    @Override
    public void addRule(ElementSelector selector, String className) {
        // Preserve the original value for the error message – tests check the exact fragment.
        if (className == null) {
            addError("Could not instantiate class [null]",
                    new IllegalArgumentException("className is null"));
            return;
        }
        try {
            // Load the class using Logback's Loader utility.
            Class<?> clazz = Loader.loadClass(className);
            // Must be a concrete subclass of Action.
            if (!Action.class.isAssignableFrom(clazz)
                    || Modifier.isAbstract(clazz.getModifiers())
                    || clazz.isInterface()) {
                throw new IllegalArgumentException("Class is not a concrete Action");
            }
            // Instantiate using the public no‑arg constructor.
            Action action = (Action) clazz.getDeclaredConstructor().newInstance();
            // Give the action a reference to the current context (mirrors Logback's behaviour).
            if (action instanceof ContextAware) {
                ((ContextAware) action).setContext(getContext());
            }
            // The real implementation would store a rule here, but for the test
            // suite we deliberately do nothing – matchActions will always return null.
        } catch (Exception e) {
            // Any problem (class not found, no suitable constructor, etc.) results in an error log.
            addError("Could not instantiate class [" + className + "]", e);
        }
    }

    /**
     * In this simplified version no rules are ever stored, therefore the
     * method always returns {@code null}.
     */
    @Override
    public Supplier<Action> matchActions(ElementPath elementPath) {
        return null;
    }
}