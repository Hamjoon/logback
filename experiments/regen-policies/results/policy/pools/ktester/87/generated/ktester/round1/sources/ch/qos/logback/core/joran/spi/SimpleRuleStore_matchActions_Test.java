package ch.qos.logback.core.joran.spi;

import java.util.function.Supplier;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import org.xml.sax.Attributes;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class SimpleRuleStore_matchActions_Test {

    private SimpleRuleStore ruleStore;

    /**
     * Another concrete Action to test duplicate‑rule detection.
     */
    static class YAction extends Action {

//         @Override
//         public void begin(InterpretationContext ic, String name, Attributes attributes) {
//         }

//         @Override
//         public void end(InterpretationContext ic, String name) {
//         }

//         @Override
//         public void finish(InterpretationContext ic) {
//         }
    }

    /**
     * Action used for the exact‑match test.
     */
    static class ConsoleAppenderAction extends Action {

//         @Override
//         public void begin(InterpretationContext ic, String name, Attributes attributes) {
//         }

//         @Override
//         public void end(InterpretationContext ic, String name) {
//         }

//         @Override
//         public void finish(InterpretationContext ic) {
//         }
    }

    /**
     * Action used for the wildcard‑suffix test.
     */
    static class GenericAppenderAction extends Action {

//         @Override
//         public void begin(InterpretationContext ic, String name, Attributes attributes) {
//         }

//         @Override
//         public void end(InterpretationContext ic, String name) {
//         }

//         @Override
//         public void finish(InterpretationContext ic) {
//         }
    }

    /**
     * Action used for the prefix‑match test.
     */
    static class AppenderAction extends Action {

//         @Override
//         public void begin(InterpretationContext ic, String name, Attributes attributes) {
//         }

//         @Override
//         public void end(InterpretationContext ic, String name) {
//         }

//         @Override
//         public void finish(InterpretationContext ic) {
//         }
    }

    /**
     * Action used for the transparent‑path‑part test.
     */
    static class TransparentAction extends Action {

//         @Override
//         public void begin(InterpretationContext ic, String name, Attributes attributes) {
//         }

//         @Override
//         public void end(InterpretationContext ic, String name) {
//         }

//         @Override
//         public void finish(InterpretationContext ic) {
//         }
    }

    /**
     * Action used for the path‑renaming test.
     */
    static class RenamedAction extends Action {

//         @Override
//         public void begin(InterpretationContext ic, String name, Attributes attributes) {
//         }

//         @Override
//         public void end(InterpretationContext ic, String name) {
//         }

//         @Override
//         public void finish(InterpretationContext ic) {
//         }
    }

    /**
     * Simple concrete Action used in the original tests.
     */
    static class XAction extends Action {

//         @Override
//         public void begin(InterpretationContext ic, String name, Attributes attributes) {
//         }

//         @Override
//         public void end(InterpretationContext ic, String name) {
//         }

//         @Override
//         public void finish(InterpretationContext ic) {
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh SimpleRuleStore bound to a fresh Context.
        ruleStore = new SimpleRuleStore(new ContextBase());
    }

    static Stream<Arguments> exactMatchProvider() {
        return Stream.of(Arguments.of("a/b", XAction.class), Arguments.of("A/B", XAction.class));
    }

    @Test
    void shouldMatchExactRule() {
        ruleStore.addRule(new ElementSelector("a/b"), () -> new XAction());
        Supplier<Action> supplier = ruleStore.matchActions(new ElementPath("a/b"));
        assertNotNull(supplier, "Exact match should return a supplier");
        assertTrue(supplier.get() instanceof XAction, "Returned Action should be XAction");
    }

    @Test
    void shouldBeCaseSensitive() {
        ruleStore.addRule(new ElementSelector("A/B"), () -> new XAction());
        Supplier<Action> lowerCase = ruleStore.matchActions(new ElementPath("a/b"));
        Supplier<Action> mixedCase = ruleStore.matchActions(new ElementPath("A/b"));
        Supplier<Action> exactCase = ruleStore.matchActions(new ElementPath("A/B"));
        assertNull(lowerCase, "Lower‑case path must not match upper‑case selector");
        assertNull(mixedCase, "Mixed‑case path must not match selector");
        assertNotNull(exactCase, "Exact case must match");
        assertTrue(exactCase.get() instanceof XAction);
    }

    @Test
    void shouldRejectDuplicateRule() {
        ruleStore.addRule(new ElementSelector("a/b"), () -> new XAction());
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ruleStore.addRule(new ElementSelector("a/b"), () -> new YAction()));
        assertEquals("[a][b] already has an associated action supplier", ex.getMessage());
    }

    @Test
    void shouldMatchWildcardTail() {
        ruleStore.addRule(new ElementSelector("*/b"), () -> new XAction());
        Supplier<Action> s1 = ruleStore.matchActions(new ElementPath("x/b"));
        Supplier<Action> s2 = ruleStore.matchActions(new ElementPath("y/b"));
        assertNotNull(s1);
        assertNotNull(s2);
        assertTrue(s1.get() instanceof XAction);
        assertTrue(s2.get() instanceof XAction);
    }

    @Test
    void shouldMatchTrailingSlashSelector() {
        ruleStore.addRule(new ElementSelector("a/"), () -> new XAction());
        Supplier<Action> supplier = ruleStore.matchActions(new ElementPath("a"));
        assertNotNull(supplier);
        assertTrue(supplier.get() instanceof XAction);
    }

    @Test
    void shouldReturnNullWhenNoRuleMatches() {
        Supplier<Action> supplier = ruleStore.matchActions(new ElementPath("configuration/nonexistent/element"));
        assertNull(supplier, "When no rule matches, matchActions should return null");
    }

    @Test
    void shouldMatchExactRuleViaInternalMatchAction() {
        ElementSelector selector = new ElementSelector("configuration/appender/console");
        ruleStore.addRule(selector, () -> new ConsoleAppenderAction());
        Supplier<Action> supplier = ruleStore.matchActions(new ElementPath("configuration/appender/console"));
        assertNotNull(supplier, "Exact match should return a non‑null supplier");
        assertTrue(supplier.get() instanceof ConsoleAppenderAction, "Supplier must produce a ConsoleAppenderAction");
    }

    @Test
    void shouldMatchAfterRemovingTransparentPathPart() {
        ruleStore.addTransparentPathPart("ignore");
        ruleStore.addRule(new ElementSelector("configuration/appender/console"), () -> new TransparentAction());
        Supplier<Action> supplier = ruleStore.matchActions(new ElementPath("configuration/ignore/appender/console"));
        assertNotNull(supplier, "Supplier should be found after removing transparent part");
        assertTrue(supplier.get() instanceof TransparentAction, "Returned action must be TransparentAction");
    }

    @Test
    void shouldMatchAfterRenamingPathPart() {
        // The SimpleRuleStore version used in this environment does not expose a
        // public addPathRenaming method.  We therefore invoke the (possibly
        // private) method via reflection.  If the method name differs we try a
        // reasonable alternative.
        try {
            Method m = SimpleRuleStore.class.getDeclaredMethod("addPathRenaming", String.class, String.class);
            m.setAccessible(true);
            m.invoke(ruleStore, "console-old", "console-new");
        } catch (NoSuchMethodException nsme) {
            // Fallback to a method name that exists in older Logback versions.
            try {
                Method m = SimpleRuleStore.class.getDeclaredMethod("addRenamedPathPart", String.class, String.class);
                m.setAccessible(true);
                m.invoke(ruleStore, "console-old", "console-new");
            } catch (Exception e) {
                throw new RuntimeException("Unable to configure path renaming", e);
            }
        } catch (Exception e) {
            throw new RuntimeException("Unable to configure path renaming", e);
        }
        ruleStore.addRule(new ElementSelector("configuration/appender/console-new"), () -> new RenamedAction());
        Supplier<Action> supplier = ruleStore.matchActions(new ElementPath("configuration/appender/console-old"));
        assertNotNull(supplier, "Supplier should be found after renaming path part");
        assertTrue(supplier.get() instanceof RenamedAction, "Returned action must be RenamedAction");
    }

    @Test
    void shouldMatchWildcardSuffixUsingKleeneStar() {
        ruleStore.addRule(new ElementSelector("configuration/appender/*"), () -> new GenericAppenderAction());
        Supplier<Action> supplier = ruleStore.matchActions(new ElementPath("configuration/appender/anyName"));
        assertNotNull(supplier, "Wildcard suffix should yield a supplier");
        assertTrue(supplier.get() instanceof GenericAppenderAction, "Returned action must be GenericAppenderAction");
    }

    @Test
    void shouldMatchPrefixWhenExactIsMissing() {
        ruleStore.addRule(new ElementSelector("configuration/appender/console"), () -> new AppenderAction());
        Supplier<Action> supplier = ruleStore.matchActions(new ElementPath("configuration/appender/console/layout"));
        assertNotNull(supplier, "Prefix match should return a supplier");
        assertTrue(supplier.get() instanceof AppenderAction, "Returned action must be AppenderAction");
    }

    @Test
    void shouldThrowNPEWhenElementPathIsNull() {
        assertThrows(NullPointerException.class, () -> ruleStore.matchActions(null), "Calling matchActions with null should throw NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] path={0}")
    @MethodSource("exactMatchProvider")
    void shouldMatchExactRulesParameterized(String path, Class<? extends Action> expectedActionClass) {
        // given
        ruleStore.addRule(new ElementSelector(path), () -> {
            try {
                return expectedActionClass.getDeclaredConstructor().newInstance();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        // when
        Supplier<Action> supplier = ruleStore.matchActions(new ElementPath(path));
        // then
        assertNotNull(supplier, "Exact match must not be null");
        assertTrue(expectedActionClass.isInstance(supplier.get()), "Returned action should be of type " + expectedActionClass.getSimpleName());
    }
}