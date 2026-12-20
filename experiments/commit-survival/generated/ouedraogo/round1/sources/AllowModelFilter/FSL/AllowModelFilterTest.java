package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link AllowModelFilter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Acceptance when the model class exactly matches the allowed type.</li>
 *   <li>Neutral reply when the model class differs from the allowed type.</li>
 *   <li>Behaviour when the allowed type is {@code null}.</li>
 *   <li>Behaviour when a {@code null} model is supplied (expected NPE).</li>
 *   <li>Neutral reply when a subclass of the allowed type is supplied (class equality, not instanceof).</li>
 * </ul>
 */
public class AllowModelFilterTest {

    /**
     * Simple concrete subclass of {@link Model} used to verify that
     * {@code AllowModelFilter} checks for *exact* class equality rather than
     * {@code instanceof}.
     */
    private static class SubModel extends Model {
        // No additional behaviour – we only need a distinct runtime class.
    }

    @Test
    public void shouldAcceptWhenModelClassExactlyMatchesAllowedType() {
        // Arrange
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        Model model = new Model();

        // Act
        FilterReply reply = filter.decide(model);

        // Assert
        assertEquals("Exact match should be ACCEPT", FilterReply.ACCEPT, reply);
    }

    @Test
    public void shouldReturnNeutralWhenModelClassDiffersFromAllowedType() {
        // Arrange: allowed type is Model, but we pass a subclass instance.
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        Model subModel = new SubModel();

        // Act
        FilterReply reply = filter.decide(subModel);

        // Assert
        assertEquals("Different class should be NEUTRAL", FilterReply.NEUTRAL, reply);
    }

    @Test
    public void shouldReturnNeutralWhenAllowedTypeIsDifferentFromModelClass() {
        // Arrange: allowed type is SubModel, but we pass a plain Model instance.
        AllowModelFilter filter = new AllowModelFilter(SubModel.class);
        Model model = new Model();

        // Act
        FilterReply reply = filter.decide(model);

        // Assert
        assertEquals("Mismatched allowed type should be NEUTRAL", FilterReply.NEUTRAL, reply);
    }

    @Test
    public void shouldReturnNeutralWhenAllowedTypeIsNull() {
        // Arrange: allowed type is null – the filter cannot match any model.
        AllowModelFilter filter = new AllowModelFilter(null);
        Model model = new Model();

        // Act
        FilterReply reply = filter.decide(model);

        // Assert
        assertEquals("Null allowed type should always be NEUTRAL", FilterReply.NEUTRAL, reply);
    }

    @Test(expected = NullPointerException.class)
    public void shouldThrowNpeWhenModelIsNull() {
        // Arrange
        AllowModelFilter filter = new AllowModelFilter(Model.class);

        // Act – this should throw NullPointerException because the implementation
        // calls model.getClass() without a null‑check.
        filter.decide(null);
    }

    @Test
    public void shouldNotAlterModelStateDuringDecision() {
        // Arrange
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        Model model = new Model();
        // Record an observable property (e.g., tag) before the call.
        model.setTag("original");

        // Act
        filter.decide(model);

        // Assert – the model's observable state must remain unchanged.
        assertEquals("Model tag must remain unchanged after filter decision",
                "original", model.getTag());
    }
}
