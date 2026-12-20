package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.AllowModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.model.processor.ModelFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive unit tests for {@link AllowModelFilter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Acceptance when the model class exactly matches the allowed type.</li>
 *   <li>Neutral reply when the model class does not match the allowed type.</li>
 *   <li>Behaviour with subclass instances to verify strict class equality (not instanceof).</li>
 *   <li>Null handling – the filter should throw a {@link NullPointerException} when {@code null}
 *       is supplied, mirroring the behaviour of the production code.</li>
 * </ul>
 *
 * No mocking frameworks are used; real {@link Model} objects (and simple concrete subclasses)
 * are instantiated directly as required.
 */
public class AllowModelFilterTest {

    /**
     * Simple concrete subclass of {@link Model} used to test class‑equality semantics.
     */
    private static class SubModel extends Model {
        // No additional behaviour required for the tests.
    }

    /**
     * Another concrete subclass of {@link Model} to ensure that distinct subclasses are
     * treated independently.
     */
    private static class AnotherSubModel extends Model {
        // No additional behaviour required for the tests.
    }

    /**
     * Verify that when the allowed type is {@code Model.class} and a plain {@link Model}
     * instance is supplied, the filter returns {@link FilterReply#ACCEPT}.
     */
    @Test
    public void testAcceptWhenExactModelClassMatches() {
        // Arrange
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        Model model = new Model();

        // Act
        FilterReply result = filter.decide(model);

        // Assert
        assertEquals("Filter should ACCEPT when model class exactly matches allowed type",
                     FilterReply.ACCEPT, result);
    }

    /**
     * Verify that when the allowed type is a specific subclass and an instance of that
     * subclass is supplied, the filter returns {@link FilterReply#ACCEPT}.
     */
    @Test
    public void testAcceptWhenExactSubclassMatches() {
        // Arrange
        AllowModelFilter filter = new AllowModelFilter(SubModel.class);
        Model model = new SubModel();

        // Act
        FilterReply result = filter.decide(model);

        // Assert
        assertEquals("Filter should ACCEPT when subclass instance matches allowed type",
                     FilterReply.ACCEPT, result);
    }

    /**
     * Verify that when the allowed type is {@code Model.class} but the supplied model
     * is a subclass, the filter returns {@link FilterReply#NEUTRAL} because the comparison
     * uses strict class equality (==) rather than {@code instanceof}.
     */
    @Test
    public void testNeutralWhenSubclassDoesNotExactlyMatchAllowedModelClass() {
        // Arrange
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        Model model = new SubModel();

        // Act
        FilterReply result = filter.decide(model);

        // Assert
        assertEquals("Filter should be NEUTRAL when model is a subclass of allowed type",
                     FilterReply.NEUTRAL, result);
    }

    /**
     * Verify that when the allowed type is a specific subclass but a plain {@link Model}
     * instance is supplied, the filter returns {@link FilterReply#NEUTRAL}.
     */
    @Test
    public void testNeutralWhenModelClassDoesNotMatchAllowedSubclass() {
        // Arrange
        AllowModelFilter filter = new AllowModelFilter(SubModel.class);
        Model model = new Model();

        // Act
        FilterReply result = filter.decide(model);

        // Assert
        assertEquals("Filter should be NEUTRAL when model class does not match the allowed subclass",
                     FilterReply.NEUTRAL, result);
    }

    /**
     * Verify that two different subclasses are treated independently.
     * The filter is configured for {@link SubModel}, but an {@link AnotherSubModel}
     * instance is supplied; the result must be {@link FilterReply#NEUTRAL}.
     */
    @Test
    public void testNeutralWithDifferentSubclass() {
        // Arrange
        AllowModelFilter filter = new AllowModelFilter(SubModel.class);
        Model model = new AnotherSubModel();

        // Act
        FilterReply result = filter.decide(model);

        // Assert
        assertEquals("Filter should be NEUTRAL when a different subclass than the allowed one is supplied",
                     FilterReply.NEUTRAL, result);
    }

    /**
     * Verify that passing {@code null} to {@link AllowModelFilter#decide(Model)} results in a
     * {@link NullPointerException}. The production code does not guard against null,
     * so the expected behaviour is an NPE.
     */
    @Test(expected = NullPointerException.class)
    public void testDecideThrowsNPEWhenModelIsNull() {
        // Arrange
        AllowModelFilter filter = new AllowModelFilter(Model.class);

        // Act
        filter.decide(null);

        // No assert needed – the test will pass only if NPE is thrown.
    }

    /**
     * Ensure that repeated calls with the same allowed type and model instance consistently
     * return the same {@link FilterReply}. This guards against accidental state changes.
     */
    @Test
    public void testIdempotentDecideCalls() {
        // Arrange
        AllowModelFilter filter = new AllowModelFilter(SubModel.class);
        Model model = new SubModel();

        // Act & Assert
        for (int i = 0; i < 5; i++) {
            FilterReply result = filter.decide(model);
            assertSame("Result should consistently be ACCEPT across multiple invocations",
                       FilterReply.ACCEPT, result);
        }
    }

    /**
     * Verify that the filter does not depend on any mutable state of the model.
     * Changing the model's tag or line number after the first call must not affect
     * the outcome of subsequent calls.
     */
    @Test
    public void testDecisionIndependentOfModelMutations() {
        // Arrange
        AllowModelFilter filter = new AllowModelFilter(SubModel.class);
        SubModel model = new SubModel();
        model.setTag("initial");
        model.setLineNumber(10);

        // First decision – should be ACCEPT
        assertEquals(FilterReply.ACCEPT, filter.decide(model));

        // Mutate the model
        model.setTag("changed");
        model.setLineNumber(99);
        model.addText("some text");
        model.addSubModel(new Model());

        // Second decision – should still be ACCEPT
        assertEquals("Decision must remain ACCEPT even after model mutations",
                     FilterReply.ACCEPT, filter.decide(model));
    }
}
