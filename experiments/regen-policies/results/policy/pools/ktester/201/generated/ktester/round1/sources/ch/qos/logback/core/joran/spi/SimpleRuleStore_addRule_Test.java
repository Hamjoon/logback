import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.function.Supplier;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.action.NOPAction;
// import ch.qos.logback.core.joran.action.ActionException;

@ExtendWith(MockitoExtension.class)
class SimpleRuleStore_addRule_Test {

    private SimpleRuleStore ruleStore;

    /**
     * Scenario holder used by the parameterised test.
     */
    static class AddRuleScenario {

        final String description;

        final ElementSelector selector;

        final Supplier<Action> supplier;

        final Class<? extends Throwable> expectedException;

        final String expectedMessageFragment;

        AddRuleScenario(String description, ElementSelector selector, Supplier<Action> supplier, Class<? extends Throwable> expectedException, String expectedMessageFragment) {
            this.description = description;
            this.selector = selector;
            this.supplier = supplier;
            this.expectedException = expectedException;
            this.expectedMessageFragment = expectedMessageFragment;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    /**
     * Simple {@link Action} implementation used for verification.
     */
    static class XAction extends Action {

//         @Override
//         public void begin(SaxEventInterpretationContext ec, String name, Attributes attributes) throws ActionException {
//             // no‑op
//         }

//         @Override
//         public void end(SaxEventInterpretationContext ec, String name) throws ActionException {
//             // no‑op
//         }

//         @Override
//         public void finish(SaxEventInterpretationContext ec) throws ActionException {
//             // no‑op
//         }
    }

    /**
     * Another {@link Action} implementation to test duplicate‑rule handling.
     */
    static class YAction extends Action {

//         @Override
//         public void begin(SaxEventInterpretationContext ec, String name, Attributes attributes) throws ActionException {
//             // no‑op
//         }

//         @Override
//         public void end(SaxEventInterpretationContext ec, String name) throws ActionException {
//             // no‑op
//         }

//         @Override
//         public void finish(SaxEventInterpretationContext ec) throws ActionException {
//             // no‑op
//         }
    }

    @Nested
    @DisplayName("Null selector handling")
    class NullSelectorTests {

        /**
         * Helper that uses reflection to obtain the private {@code rules} map.
         */
        @SuppressWarnings("unchecked")
        private HashMap<ElementSelector, Supplier<Action>> getRulesMap() throws Exception {
            Field field = SimpleRuleStore.class.getDeclaredField("rules");
            field.setAccessible(true);
            return (HashMap<ElementSelector, Supplier<Action>>) field.get(ruleStore);
        }

        @Test
        @DisplayName("addRule with null selector – first insertion succeeds")
        void addRule_nullSelector_firstInsertion() throws Exception {
            // Act – first insertion with a null selector
            ruleStore.addRule(null, () -> new NOPAction());
            // Verify via reflection that the map contains a null key
            HashMap<ElementSelector, Supplier<Action>> map = getRulesMap();
            assertTrue(map.containsKey(null), "The rules map should contain a null key after insertion");
            assertNotNull(map.get(null), "The associated supplier should not be null");
        }

        @Test
        @DisplayName("addRule duplicate null selector – throws NullPointerException")
        void addRule_duplicateNullSelector_throwsNPE() {
            // Arrange – first insertion
            ruleStore.addRule(null, () -> new NOPAction());
            // Act & Assert – second insertion triggers NPE because elementSelector.toString()
            // is evaluated in the exception message construction.
            NullPointerException npe = assertThrows(NullPointerException.class, () -> ruleStore.addRule(null, () -> new NOPAction()));
            assertNull(npe.getMessage(), "NPE should have no message (toString on null)");
        }
    }

    @Nested
    @DisplayName("Duplicate selector with null action supplier")
    class NullSupplierTests {

        @Test
        @DisplayName("addRule duplicate selector with null supplier – throws IllegalStateException")
        void addRule_duplicateSelector_nullSupplier_throwsIllegalStateException() {
            // Arrange – a rule already exists for the selector
            ElementSelector selector = new ElementSelector("/configuration/appender");
            ruleStore.addRule(selector, () -> new NOPAction());
            // Act & Assert – adding another rule for the same selector (supplier is null)
            IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ruleStore.addRule(selector, (Supplier<Action>) null));
            assertTrue(ex.getMessage().contains("/configuration/appender already has an associated action supplier"), "Exception message should contain the selector path");
        }
    }

    @Nested
    @DisplayName("Parameterized tests for normal and duplicate insertions")
    class ParameterizedTests {

        static AddRuleScenario[] scenarios() {
            return new AddRuleScenario[] { // first insertion – no exception
            new AddRuleScenario("first insertion of /configuration/appender", new ElementSelector("/configuration/appender"), () -> new NOPAction(), null, null), // duplicate insertion – IllegalStateException
            new AddRuleScenario("duplicate insertion of /configuration/appender", new ElementSelector("/configuration/appender"), () -> new NOPAction(), IllegalStateException.class, "/configuration/appender already has an associated action supplier") };
        }

//         @ParameterizedTest(name = "{0}")
//         @MethodSource("scenarios")
//         void addRule_parameterized(AddRuleScenario scenario) {
//             // First insertion is always performed to set up the state for the duplicate case
//             ruleStore.addRule(scenario.selector, () -> new NOPAction());
//             if (scenario.expectedException == null) {
//                 // No exception expected – the rule should be retrievable
//                 Supplier<Action> retrieved = ruleStore.matchActions(new ElementPath(scenario.selector.getPattern()));
//                 assertNotNull(retrieved, "Supplier should be found after successful addRule");
//                 assertNotNull(retrieved.get(), "Action instance should be non‑null");
//             } else {
//                 // Expecting an exception on the second addRule call
//                 Throwable thrown = assertThrows(scenario.expectedException, () -> ruleStore.addRule(scenario.selector, scenario.supplier));
//                 assertTrue(thrown.getMessage().contains(scenario.expectedMessageFragment), "Exception message should contain the expected fragment");
//             }
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh SimpleRuleStore backed by a fresh Context.
        ruleStore = new SimpleRuleStore(new ContextBase());
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required.
        ruleStore = null;
    }

    @Test
    void addRule_and_match_success() {
        // Arrange
        ElementSelector selector = new ElementSelector("a/b");
        Supplier<Action> supplier = () -> new XAction();
        // Act
        ruleStore.addRule(selector, supplier);
        // Assert – the rule can be retrieved via the public match API.
        Supplier<Action> retrieved = ruleStore.matchActions(new ElementPath("a/b"));
        assertNotNull(retrieved, "The supplier should be found for the exact path");
        Action action = retrieved.get();
        assertTrue(action instanceof XAction, "The action type should be XAction");
    }

    @Test
    void addRule_duplicate_throwsException() {
        // Arrange
        ElementSelector selector = new ElementSelector("a/b");
        ruleStore.addRule(selector, () -> new XAction());
        // Act & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ruleStore.addRule(selector, () -> new YAction()));
        assertEquals("[a][b] already has an associated action supplier", ex.getMessage(), "Exception message should match the specification");
    }

    @Test
    void addRule_withTailWildcard_matchesCorrectly() {
        // Arrange
        ruleStore.addRule(new ElementSelector("*/b"), () -> new XAction());
        // Act
        Supplier<Action> retrieved = ruleStore.matchActions(new ElementPath("a/b"));
        // Assert
        assertNotNull(retrieved, "Wildcard selector should match \"a/b\"");
        assertTrue(retrieved.get() instanceof XAction);
    }

    @Test
    void addRule_withTrailingSlash_matchesParentElement() {
        // Arrange
        ruleStore.addRule(new ElementSelector("a/"), () -> new XAction());
        // Act
        Supplier<Action> retrieved = ruleStore.matchActions(new ElementPath("a"));
        // Assert
        assertNotNull(retrieved, "Selector \"a/\" should match element \"a\"");
        assertTrue(retrieved.get() instanceof XAction);
    }
}