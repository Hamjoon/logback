package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import org.xml.sax.Attributes;
import ch.qos.logback.core.joran.spi.ActionException;

@ExtendWith(MockitoExtension.class)
class SimpleRuleStore_toString_Test {

    private SimpleRuleStore simpleRuleStore;

    private ContextBase context;

    /**
     * Minimal {@link Action} implementation used only for testing the rule store.
     */
    static class XAction extends Action {

        private final int id;

        XAction() {
            this(0);
        }

        XAction(int id) {
            this.id = id;
        }

//         @Override
//         public void begin(InterpretationContext ic, String name, Attributes attributes) throws ActionException {
//             // No‑op for test
//         }

//         @Override
//         public void end(InterpretationContext ic, String name) throws ActionException {
//             // No‑op for test
//         }

//         @Override
//         public void finish(InterpretationContext ic) throws ActionException {
//             // No‑op for test
//         }

        @Override
        public String toString() {
            return "XAction(" + id + ")";
        }
    }

    /**
     * {@link ElementSelector} subclass whose {@code toString()} returns a fixed string.
     */
    static class FixedStringSelector extends ElementSelector {

        private final String fixed;

        FixedStringSelector(String fixed) {
            // the pattern is irrelevant for toString()
            super("dummy");
            this.fixed = fixed;
        }

        @Override
        public String toString() {
            return fixed;
        }
    }

    /**
     * {@link Supplier} implementation whose {@code toString()} returns a fixed string.
     */
    static class FixedStringSupplier implements Supplier<Action> {

        private final String fixed;

        FixedStringSupplier(String fixed) {
            this.fixed = fixed;
        }

        @Override
        public Action get() {
            // not used in toString()
            return null;
        }

        @Override
        public String toString() {
            return fixed;
        }
    }

    /**
     * {@link ElementSelector} whose {@code toString()} deliberately throws
     * {@link IllegalStateException}.
     */
    static class BadKeySelector extends ElementSelector {

        BadKeySelector(String pattern) {
            super(pattern);
        }

        @Override
        public String toString() {
            throw new IllegalStateException("Key toString failure");
        }
    }

    /**
     * {@link Supplier} whose {@code toString()} deliberately throws {@link RuntimeException}.
     */
    static class BadValueSupplier implements Supplier<Action> {

        @Override
        public Action get() {
            return null;
        }

        @Override
        public String toString() {
            throw new RuntimeException("Value toString failure");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Context and SimpleRuleStore for each test
        context = new ContextBase();
        simpleRuleStore = new SimpleRuleStore(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release references – helps the GC in larger test suites
        simpleRuleStore = null;
        context = null;
    }

    /**
     * Verify that {@code SimpleRuleStore#toString()} works for an empty rule store.
     */
    @Test
    void toStringEmptyStore() {
        String result = simpleRuleStore.toString();
        // The string should start with the class name and contain an empty map representation
        assertTrue(result.startsWith("SimpleRuleStore ( "), "Unexpected prefix: " + result);
        assertTrue(result.contains("rules = {}"), "Empty rules map not represented correctly: " + result);
        assertTrue(result.endsWith(")"), "String should end with a closing parenthesis");
    }

    /**
     * Verify that {@code SimpleRuleStore#toString()} reflects a rule that has been added.
     */
    @Test
    void toStringWithOneRule() {
        // Arrange – add a simple rule
        ElementSelector selector = new ElementSelector("a/b");
        Supplier<Action> supplier = () -> new XAction();
        simpleRuleStore.addRule(selector, supplier);
        // Act
        String result = simpleRuleStore.toString();
        // Assert – the map representation should contain the selector's string form
        assertTrue(result.startsWith("SimpleRuleStore ( "), "Unexpected prefix: " + result);
        assertTrue(result.contains("rules = "), "Missing 'rules =' part");
        // The selector's toString() is used as the map key; ensure it appears in the output
        assertTrue(result.contains(selector.toString()), "Selector not found in toString output. Expected to contain: " + selector.toString());
        // The supplier's toString() will be present; we only check that the overall format is correct
        assertTrue(result.endsWith(")"), "String should end with a closing parenthesis");
    }

    /**
     * Verify that {@code SimpleRuleStore#toString()} reflects multiple rules.
     */
    @Test
    void toStringWithMultipleRules() {
        // Arrange – add several distinct rules
        simpleRuleStore.addRule(new ElementSelector("a/b"), () -> new XAction(1));
        simpleRuleStore.addRule(new ElementSelector("c/*"), () -> new XAction(2));
        simpleRuleStore.addRule(new ElementSelector("*/d"), () -> new XAction(3));
        // Act
        String result = simpleRuleStore.toString();
        // Assert – each selector should be present in the string representation
        assertTrue(result.contains(new ElementSelector("a/b").toString()));
        assertTrue(result.contains(new ElementSelector("c/*").toString()));
        assertTrue(result.contains(new ElementSelector("*/d").toString()));
        // Basic format checks
        assertTrue(result.startsWith("SimpleRuleStore ( "));
        assertTrue(result.endsWith(")"));
    }

    /**
     * Empty rules – exact formatting check.
     *
     * <p>According to the specification the string must contain exactly two spaces
     * (the {@code TAB}) before the closing parenthesis.</p>
     */
    @Test
    void toStringExactEmptyStore() {
        String expected = "SimpleRuleStore ( rules = {}  )";
        assertEquals(expected, simpleRuleStore.toString(), "Exact string representation for an empty store does not match");
    }

    /**
     * Single rule – exact entry formatting.
     *
     * <p>The {@link ElementSelector} returns {@code selector1} and the {@link Supplier}
     * returns {@code supplier1} via its {@code toString()} implementation. The map
     * should be rendered as {@code {selector1=supplier1}}.</p>
     */
    @Test
    void toStringExactSingleRule() {
        // custom selector whose toString() returns a fixed value
        ElementSelector selector = new FixedStringSelector("selector1");
        // custom supplier whose toString() returns a fixed value
        Supplier<Action> supplier = new FixedStringSupplier("supplier1");
        simpleRuleStore.addRule(selector, supplier);
        String expected = "SimpleRuleStore ( rules = {selector1=supplier1}  )";
        assertEquals(expected, simpleRuleStore.toString(), "Exact string representation for a single rule does not match");
    }

    /**
     * Simulate an internal corruption where the {@code rules} map is {@code null}.
     *
     * <p>We use reflection to set the field to {@code null} and verify that a
     * {@link NullPointerException} is thrown when {@code toString()} is invoked.</p>
     */
    @Test
    void toStringNullRulesMap() throws Exception {
        // Force the internal map to null
        Field rulesField = SimpleRuleStore.class.getDeclaredField("rules");
        rulesField.setAccessible(true);
        rulesField.set(simpleRuleStore, null);
        assertThrows(NullPointerException.class, simpleRuleStore::toString, "Expected NullPointerException when rules map is null");
    }

    /**
     * A key whose {@code toString()} throws {@link IllegalStateException}.
     *
     * <p>The exception should propagate out of {@code SimpleRuleStore#toString()}.</p>
     */
    @Test
    void toStringKeyToStringThrows() {
        ElementSelector badKey = new BadKeySelector("any");
        Supplier<Action> supplier = () -> new XAction();
        simpleRuleStore.addRule(badKey, supplier);
        assertThrows(IllegalStateException.class, simpleRuleStore::toString, "Exception from key.toString() should propagate");
    }

    /**
     * A value {@link Supplier} whose {@code toString()} throws {@link RuntimeException}.
     *
     * <p>The exception should propagate out of {@code SimpleRuleStore#toString()}.</p>
     */
    @Test
    void toStringValueToStringThrows() {
        ElementSelector selector = new ElementSelector("any");
        Supplier<Action> badValue = new BadValueSupplier();
        simpleRuleStore.addRule(selector, badValue);
        assertThrows(RuntimeException.class, simpleRuleStore::toString, "Exception from value.toString() should propagate");
    }
}