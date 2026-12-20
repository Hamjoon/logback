package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStore_matchActions_4_SBTest {

    @Test
    public void testMatchActions() throws Exception {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        // Mock element paths
        ElementPath originalPath = Mockito.mock(ElementPath.class);
        ElementPath cleanedPath  = Mockito.mock(ElementPath.class);

        // Mock action and a supplier that returns it
        Action mockAction = Mockito.mock(Action.class);
        Supplier<Action> actionSupplier = () -> mockAction;

        // Create a real Context (required by SimpleRuleStore ctor)
        ContextBase context = new ContextBase();

        // Spy a real SimpleRuleStore so we can stub the protected method
        SimpleRuleStore ruleStore = Mockito.spy(new SimpleRuleStore(context));

        // Stub removeTransparentPathParts to return the cleaned path
        Mockito.doReturn(cleanedPath).when(ruleStore).removeTransparentPathParts(originalPath);

        // Populate the internal rule map so that a lookup for the cleaned path
        // returns the supplier we prepared.  The map is private, so we set it
        // via reflection.
        Field ruleMapField = SimpleRuleStore.class.getDeclaredField("ruleMap");
        ruleMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<ElementPath, Supplier<Action>> ruleMap = (Map<ElementPath, Supplier<Action>>) ruleMapField.get(ruleStore);
        if (ruleMap == null) {
            ruleMap = new HashMap<>();
            ruleMapField.set(ruleStore, ruleMap);
        }
        // No entry for originalPath – simulates “no direct match”.
        // Entry for cleanedPath – simulates a match after cleaning.
        ruleMap.put(cleanedPath, actionSupplier);

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        Supplier<Action> resultSupplier = ruleStore.matchActions(originalPath);

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        assertNotNull("Resulting supplier should not be null", resultSupplier);
        assertSame("The supplier returned should be the one from the cleaned path match",
                actionSupplier, resultSupplier);
        assertSame("The action supplied should be the mock action",
                mockAction, resultSupplier.get());

        // Verify that the protected helper was invoked in the expected order
        Mockito.verify(ruleStore).internalMatchAction(originalPath);
        Mockito.verify(ruleStore).removeTransparentPathParts(originalPath);
        Mockito.verify(ruleStore).internalMatchAction(cleanedPath);
    }
}
