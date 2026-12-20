package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.junit.Assert;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.function.Supplier;

/**
 * Tests for {@link SimpleRuleStore#addRule(ElementSelector, Supplier)}.
 */
public class SimpleRuleStore_addRule_3_SBTest {

    @Test
    public void testAddRule() {
        // Arrange
        Context mockContext = Mockito.mock(Context.class);
        SimpleRuleStore store = new SimpleRuleStore(mockContext);
        ElementSelector selector = new ElementSelector("test");
        Supplier<Action> supplier1 = () -> Mockito.mock(Action.class);
        Supplier<Action> supplier2 = () -> Mockito.mock(Action.class);

        // Act & Assert
        // First addition should succeed without exception.
        store.addRule(selector, supplier1);

        // Adding a rule for the same selector again must throw IllegalStateException.
        IllegalStateException thrown = Assert.assertThrows(
                IllegalStateException.class,
                () -> store.addRule(selector, supplier2));

        // Verify that the exception message contains the selector description.
        assertThat(thrown.getMessage(),
                Matchers.containsString("test already has an associated action supplier"));
    }
}
