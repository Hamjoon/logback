package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import org.junit.jupiter.api.*;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class SimpleRuleStore_toString_Test {

    private SimpleRuleStore simpleRuleStore;

    /**
     * A deterministic {@link Supplier} implementation whose {@code toString()}
     * returns a fixed value. This avoids the unstable lambda representation that
     * the JDK generates for functional interfaces.
     */
    private static class DeterministicSupplier implements Supplier<Action> {

        @Override
        public Action get() {
            return new SimpleAction();
        }

        @Override
        public String toString() {
            return "DeterministicSupplier";
        }
    }

    /**
     * Minimal {@link Action} implementation required for the supplier.
     */
    private static class SimpleAction extends Action {

//         @Override
//         public void begin(InterpretationContext ic, String name, org.xml.sax.Attributes attributes) {
//             // no‑op
//         }

//         @Override
//         public void end(InterpretationContext ic, String name) {
//             // no‑op
//         }

//         @Override
//         public void finish(InterpretationContext ic) {
//             // no‑op
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // each test gets a fresh SimpleRuleStore bound to a fresh ContextBase
        simpleRuleStore = new SimpleRuleStore(new ContextBase());
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up for now
        simpleRuleStore = null;
    }

    /**
     * Verify the string representation when no rules have been added.
     */
    @Test
    void toStringWhenEmpty() {
        String result = simpleRuleStore.toString();
        // The format is defined in SimpleRuleStore.toString()
        assertTrue(result.startsWith("SimpleRuleStore ( "), "Should start with class header");
        assertTrue(result.contains("rules = {}"), "Empty rule map should be shown as {}");
        assertTrue(result.endsWith(" )"), "Should end with a closing parenthesis");
    }

    /**
     * Verify the string representation after a single rule has been added.
     * We use a custom Supplier whose {@code toString()} is deterministic,
     * making the assertion stable.
     */
    @Test
    void toStringWithOneRule() {
        // Arrange: create a selector and a deterministic supplier
        ElementSelector selector = new ElementSelector("a/b");
        Supplier<Action> deterministicSupplier = new DeterministicSupplier();
        // Act: add the rule and obtain the string representation
        simpleRuleStore.addRule(selector, deterministicSupplier);
        String result = simpleRuleStore.toString();
        // Assert: the result must contain the selector and the supplier's toString()
        assertTrue(result.startsWith("SimpleRuleStore ( "), "Header should be present");
        assertTrue(result.contains("rules = {"), "Map opening should be present");
        // The map entry format is: key=value, where key is selector.toString()
        // and value is deterministicSupplier.toString()
        assertTrue(result.contains(selector.toString()), "Selector should appear in the map");
        assertTrue(result.contains(deterministicSupplier.toString()), "Supplier's toString should appear in the map");
        assertTrue(result.endsWith(" )"), "Should end with a closing parenthesis");
    }

    /**
     * When the internal {@code rules} map is forcibly set to {@code null}
     * via reflection, {@code toString()} should throw a {@link NullPointerException}.
     */
    @Test
    void toStringWhenRulesIsNull() throws Exception {
        // Use reflection to set the private field 'rules' to null
        Field rulesField = SimpleRuleStore.class.getDeclaredField("rules");
        rulesField.setAccessible(true);
        rulesField.set(simpleRuleStore, null);
        // Expect NPE because the method tries to append a null reference
        assertThrows(NullPointerException.class, () -> simpleRuleStore.toString(), "Calling toString() with a null 'rules' map should throw NPE");
    }

    /**
     * If a rule key's {@code toString()} throws a {@link RuntimeException},
     * the exception should propagate out of {@code SimpleRuleStore.toString()}.
     */
    @Test
    void toStringWhenKeyToStringThrows() {
        // Create a selector whose toString() deliberately throws
        ElementSelector badKey = new ElementSelector("bad/key") {

            @Override
            public String toString() {
                throw new RuntimeException("key toString failure");
            }
        };
        // value is irrelevant
        Supplier<Action> dummySupplier = () -> null;
        // Add the problematic entry
        simpleRuleStore.addRule(badKey, dummySupplier);
        // Verify that the RuntimeException bubbles up
        RuntimeException ex = assertThrows(RuntimeException.class, () -> simpleRuleStore.toString(), "Exception from key.toString() should propagate");
        assertEquals("key toString failure", ex.getMessage());
    }

    /**
     * If a rule value's {@code toString()} throws a {@link RuntimeException},
     * the exception should propagate out of {@code SimpleRuleStore.toString()}.
     */
    @Test
    void toStringWhenValueToStringThrows() {
        ElementSelector selector = new ElementSelector("good/key");
        Supplier<Action> badValue = new Supplier<Action>() {

            @Override
            public Action get() {
                return null;
            }

            @Override
            public String toString() {
                throw new RuntimeException("value toString failure");
            }
        };
        // Add the entry with a normal key but a faulty value
        simpleRuleStore.addRule(selector, badValue);
        // Verify propagation of the RuntimeException
        RuntimeException ex = assertThrows(RuntimeException.class, () -> simpleRuleStore.toString(), "Exception from value.toString() should propagate");
        assertEquals("value toString failure", ex.getMessage());
    }
}