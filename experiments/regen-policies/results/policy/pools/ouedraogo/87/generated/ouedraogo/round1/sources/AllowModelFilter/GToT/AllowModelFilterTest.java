package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link AllowModelFilter}.
 *
 * The tests cover:
 * <ul>
 *   <li>normal behaviour (accept / neutral)</li>
 *   <li>edge cases such as {@code null} arguments and mismatched class hierarchies</li>
 *   <li>constructor usage with a {@code null} allowed type</li>
 * </ul>
 */
public class AllowModelFilterTest {

    /**
     * Simple concrete subclass of {@link Model} used for hierarchy‑related tests.
     */
    public static class SubModel extends Model {
        // No extra behaviour – we only need a distinct runtime class.
    }

    /**
     * Verify that {@code decide} returns {@link FilterReply#ACCEPT}
     * when the model's runtime class is exactly the allowed type.
     */
    @Test
    public void testDecideAcceptWhenExactClassMatches() {
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        Model model = new Model(); // runtime class is Model
        FilterReply reply = filter.decide(model);
        assertEquals("Expected ACCEPT when model class matches allowed type", FilterReply.ACCEPT, reply);
    }

    /**
     * Verify that {@code decide} returns {@link FilterReply#NEUTRAL}
     * when the model's runtime class does not equal the allowed type.
     * This includes the case where the model is a subclass of the allowed type.
     */
    @Test
    public void testDecideNeutralWhenClassDoesNotMatch() {
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        Model subModel = new SubModel(); // runtime class is SubModel
        FilterReply reply = filter.decide(subModel);
        assertEquals("Expected NEUTRAL when model class differs from allowed type", FilterReply.NEUTRAL, reply);
    }

    /**
     * Verify that {@code decide} returns {@link FilterReply#NEUTRAL}
     * when the allowed type is a subclass of the model's class.
     * The filter uses reference equality (==) instead of {@code instanceof},
     * so subclass relationships do not trigger ACCEPT.
     */
    @Test
    public void testDecideNeutralWhenAllowedIsSubclass() {
        AllowModelFilter filter = new AllowModelFilter(SubModel.class);
        Model model = new Model(); // not a SubModel
        FilterReply reply = filter.decide(model);
        assertEquals("Expected NEUTRAL when allowed type is a subclass of model's class", FilterReply.NEUTRAL, reply);
    }

    /**
     * Verify that providing {@code null} as the allowed type does not cause
     * a {@link NullPointerException} and always results in {@link FilterReply#NEUTRAL}.
     */
    @Test
    public void testDecideNeutralWhenAllowedTypeIsNull() {
        AllowModelFilter filter = new AllowModelFilter(null);
        Model model = new Model();
        FilterReply reply = filter.decide(model);
        assertEquals("Expected NEUTRAL when allowed type is null", FilterReply.NEUTRAL, reply);
    }

    /**
     * Verify that passing {@code null} as the model argument results in a
     * {@link NullPointerException}. The method does not guard against null,
     * so this is the expected behaviour.
     */
    @Test(expected = NullPointerException.class)
    public void testDecideThrowsNPEWhenModelIsNull() {
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        filter.decide(null); // should throw NPE
    }
}
