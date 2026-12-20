package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class AllowModelFilterTest {

    /**
     * Verify that a model whose runtime class is exactly the allowed type
     * results in {@link FilterReply#ACCEPT}.
     */
    @Test
    public void shouldAcceptWhenModelClassExactlyMatchesAllowedType() {
        // Arrange
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        Model model = new Model(); // runtime class is Model

        // Act
        FilterReply reply = filter.decide(model);

        // Assert
        assertEquals("When the model class matches the allowed type, the filter must ACCEPT",
                FilterReply.ACCEPT, reply);
    }

    /**
     * Verify that a model whose runtime class is **not** the allowed type
     * (e.g., an anonymous subclass) results in {@link FilterReply#NEUTRAL}.
     */
    @Test
    public void shouldReturnNeutralWhenModelClassDoesNotMatchAllowedType() {
        // Arrange
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        // Create an anonymous subclass of Model – its class is different from Model.class
        Model subclassedModel = new Model() {};

        // Act
        FilterReply reply = filter.decide(subclassedModel);

        // Assert
        assertEquals("When the model class differs from the allowed type, the filter must be NEUTRAL",
                FilterReply.NEUTRAL, reply);
    }

    /**
     * Verify that a filter constructed with a {@code null} allowed type never
     * matches any model and always returns {@link FilterReply#NEUTRAL}.
     */
    @Test
    public void shouldReturnNeutralWhenAllowedTypeIsNull() {
        // Arrange
        AllowModelFilter filter = new AllowModelFilter(null);
        Model model = new Model();

        // Act
        FilterReply reply = filter.decide(model);

        // Assert
        assertEquals("With a null allowed type, the filter must always be NEUTRAL",
                FilterReply.NEUTRAL, reply);
    }

    /**
     * Verify that passing {@code null} as the model argument results in a
     * {@link NullPointerException}. The implementation calls {@code model.getClass()}
     * without a null‑check, so NPE is the expected behaviour.
     */
    @Test(expected = NullPointerException.class)
    public void shouldThrowNpeWhenModelIsNull() {
        // Arrange
        AllowModelFilter filter = new AllowModelFilter(Model.class);

        // Act
        filter.decide(null);

        // No Assert – expecting NPE
    }
}
