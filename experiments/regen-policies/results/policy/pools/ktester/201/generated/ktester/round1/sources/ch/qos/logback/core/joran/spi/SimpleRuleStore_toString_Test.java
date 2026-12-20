package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import org.junit.jupiter.api.*;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class SimpleRuleStore_toString_Test {

    private SimpleRuleStore ruleStore;

    /* -------------------------------------------------------------
     *  Minimal stub for InterpretationContext – the real class is
     *  not present on the test class‑path, so we provide a simple
     *  placeholder that satisfies the compiler.
     * ------------------------------------------------------------- */
    private static class InterpretationContext {
        // No behaviour required for the tests.
    }

    /* -------------------------------------------------------------
     *  Minimal stub for SaxEventInterpretationContext – required by
     *  the Action abstract methods.
     * ------------------------------------------------------------- */
    private static class SaxEventInterpretationContext extends InterpretationContext {
        // No additional behaviour needed.
    }

    /* -------------------------------------------------------------
     *  Minimal {@link Action} implementation used for the tests.
     * ------------------------------------------------------------- */
//     private static class XAction extends Action {

//         @Override
//         public void begin(SaxEventInterpretationContext ec, String name, org.xml.sax.Attributes attributes) {
//             // No‑op
//         }

//         @Override
//         public void end(SaxEventInterpretationContext ec, String name) {
//             // No‑op
//         }

//         @Override
//         public void finish(SaxEventInterpretationContext ec) {
//             // No‑op
//         }

        @Override
        public String toString() {
            return "XAction";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh SimpleRuleStore bound to a fresh Context.
        ruleStore = new SimpleRuleStore(new ContextBase());
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed.
        ruleStore = null;
    }

    private void setRulesMap(Map<ElementSelector, Supplier<Action>> newMap) throws Exception {
        Field f = SimpleRuleStore.class.getDeclaredField("rules");
        f.setAccessible(true);
        f.set(ruleStore, newMap);
    }

    /**
     * Verify the string representation when no rules have been added.
     */
    @Test
    void toStringWhenEmpty() {
        String s = ruleStore.toString();
        // The representation always starts with the class name.
        assertTrue(s.startsWith("SimpleRuleStore ( "), "String should start with class header");
        // The rules map should be empty.
        assertTrue(s.contains("rules = {}"), "Empty rule map should be shown as {}");
        // The trailing TAB and closing parenthesis should be present.
        assertTrue(s.endsWith(" )"), "String should end with a closing parenthesis");
    }

    /**
     * Verify the string representation after a rule has been added.
     */
    @Test
    void toStringWithOneRule() {
        // Arrange – add a rule for selector "a/b"
        ElementSelector selector = new ElementSelector("a/b");
        Supplier<Action> supplier = () -> new XAction();
        ruleStore.addRule(selector, supplier);
        // Act
        String s = ruleStore.toString();
        // Assert – the map should no longer be empty.
        assertFalse(s.contains("rules = {}"), "Rule map should not be empty after adding a rule");
        // The selector's string representation appears as a key in the map.
        // ElementSelector's toString yields a bracketed form like "[a][b]".
        // We therefore check for the presence of the selector's toString().
        String selectorString = selector.toString();
        assertTrue(s.contains(selectorString), "String should contain the selector representation");
        // The value part will be the supplier's toString (which includes the XAction instance).
        // We only need to ensure that the overall format still matches the expected pattern.
        assertTrue(s.startsWith("SimpleRuleStore ( "), "String should start with class header");
        assertTrue(s.endsWith(" )"), "String should end with a closing parenthesis");
    }

    /* -------------------------------------------------------------
     *  Helper methods for reflection manipulation of the private map.
     * ------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private Map<ElementSelector, Supplier<Action>> getRulesMap() throws Exception {
        Field f = SimpleRuleStore.class.getDeclaredField("rules");
        f.setAccessible(true);
        return (Map<ElementSelector, Supplier<Action>>) f.get(ruleStore);
    }

    @Test
    void toStringWithMultipleRules() {
        // Arrange – two distinct selectors
        ElementSelector sel1 = new ElementSelector("one");
        ElementSelector sel2 = new ElementSelector("two");
        Supplier<Action> sup1 = () -> new XAction();
        Supplier<Action> sup2 = () -> new XAction();
        ruleStore.addRule(sel1, sup1);
        ruleStore.addRule(sel2, sup2);
        // Act
        String s = ruleStore.toString();
        // Both selectors must appear (order is not guaranteed)
        assertTrue(s.contains(sel1.toString()), "String should contain first selector");
        assertTrue(s.contains(sel2.toString()), "String should contain second selector");
        // Both supplier toString() values must appear (they contain class name + hash)
        assertTrue(s.contains(sup1.toString().split("@")[0]), "String should contain first supplier class name");
        assertTrue(s.contains(sup2.toString().split("@")[0]), "String should contain second supplier class name");
        // Basic format checks
        assertTrue(s.startsWith("SimpleRuleStore ( "), "String should start with class header");
        assertTrue(s.endsWith(" )"), "String should end with a closing parenthesis");
    }

    @Test
    void toStringWithNullKeyAndNullValue() throws Exception {
        // Insert a null key / null value entry directly into the map via reflection.
        Map<ElementSelector, Supplier<Action>> map = getRulesMap();
        map.put(null, null);
        // Act & Assert – the method must not throw and must render "null=null".
        String s = ruleStore.toString();
        assertTrue(s.contains("null=null"), "String representation should contain \"null=null\"");
    }

    @Test
    void toStringWhenRulesMapToStringThrows() throws Exception {
        // Create a Map whose toString() throws a RuntimeException.
        Map<ElementSelector, Supplier<Action>> badMap = new HashMap<ElementSelector, Supplier<Action>>() {

            @Override
            public String toString() {
                throw new RuntimeException("rules map toString failure");
            }
        };
        setRulesMap(badMap);
        // Expect the exception to propagate.
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ruleStore.toString(), "Expected RuntimeException from rules map toString");
        assertEquals("rules map toString failure", ex.getMessage());
    }

    @Test
    void toStringWhenKeyToStringThrows() throws Exception {
        // Key whose toString throws.
        ElementSelector badKey = new ElementSelector("bad") {

            @Override
            public String toString() {
                throw new RuntimeException("key toString failure");
            }
        };
        Supplier<Action> supplier = () -> new XAction();
        // Insert via reflection.
        Map<ElementSelector, Supplier<Action>> map = getRulesMap();
        map.put(badKey, supplier);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ruleStore.toString(), "Expected RuntimeException from key toString");
        assertEquals("key toString failure", ex.getMessage());
    }

    @Test
    void toStringWhenValueToStringThrows() throws Exception {
        // Value (Supplier) whose toString throws.
        Supplier<Action> badSupplier = new Supplier<Action>() {

            @Override
            public Action get() {
                return new XAction();
            }

            @Override
            public String toString() {
                throw new RuntimeException("value toString failure");
            }
        };
        ElementSelector selector = new ElementSelector("good");
        // Insert via reflection.
        Map<ElementSelector, Supplier<Action>> map = getRulesMap();
        map.put(selector, badSupplier);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ruleStore.toString(), "Expected RuntimeException from value toString");
        assertEquals("value toString failure", ex.getMessage());
    }
}