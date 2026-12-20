package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.action.ImplicitModelAction;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.function.Function;

import static org.junit.Assert.*;

public class JoranConfiguratorBase_setImplicitRuleSupplier_4_STest {

    /**
     * Minimal concrete subclass of {@link JoranConfiguratorBase} that exposes the
     * protected {@code setImplicitRuleSupplier} method and gives access to the
     * underlying {@link RuleStore}.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {

        TestConfigurator() {
            super();
        }

        /** Exposes the protected method for the test. */
        public void exposeSetImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            setImplicitRuleSupplier(interpreter);
        }

        /** Gives the test access to the rule store (which is private in the super‑class). */
        public RuleStore getRuleStore() {
            try {
                // The field is declared in GenericXMLConfigurator, the direct superclass of JoranConfiguratorBase
                Field f = GenericXMLConfigurator.class.getDeclaredField("ruleStore");
                f.setAccessible(true);
                return (RuleStore) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Test
    public void testSetImplicitRuleSupplier() throws Exception {
        // Arrange: mock interpreter and configurator instance
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        TestConfigurator configurator = new TestConfigurator();

        // Helper to fetch the implicit‑action map from RuleStore via reflection
        Function<RuleStore, Map<?, ?>> mapExtractor = rs -> {
            try {
                // Prefer a public accessor if it exists
                try {
                    java.lang.reflect.Method m = rs.getClass().getMethod("getImplicitActionMap");
                    @SuppressWarnings("unchecked")
                    Map<?, ?> map = (Map<?, ?>) m.invoke(rs);
                    return map;
                } catch (NoSuchMethodException ignored) {
                    // Fall back to private field access
                    Field f = rs.getClass().getDeclaredField("implicitActionMap");
                    f.setAccessible(true);
                    @SuppressWarnings("unchecked")
                    Map<?, ?> map = (Map<?, ?>) f.get(rs);
                    return map;
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        // Verify that the implicit‑action map is initially empty
        Map<?, ?> beforeMap = mapExtractor.apply(configurator.getRuleStore());
        assertTrue("Implicit action map should be empty before setting supplier", beforeMap.isEmpty());

        // Act: set the implicit rule supplier
        configurator.exposeSetImplicitRuleSupplier(mockInterpreter);

        // Assert: a single implicit action (ImplicitModelAction) has been registered
        Map<?, ?> afterMap = mapExtractor.apply(configurator.getRuleStore());
        assertEquals("Exactly one implicit action should be registered", 1, afterMap.size());

        Object action = afterMap.values().iterator().next();
        assertTrue("Registered implicit action must be an ImplicitModelAction",
                action instanceof ImplicitModelAction);

        // Verify that the ImplicitModelAction holds the interpreter we supplied
        Field interpreterField = action.getClass().getDeclaredField("interpreter");
        interpreterField.setAccessible(true);
        Object storedInterpreter = interpreterField.get(action);
        assertSame("The interpreter stored in ImplicitModelAction must be the one supplied",
                mockInterpreter, storedInterpreter);
    }
}
