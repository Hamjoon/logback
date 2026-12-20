package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * JUnit 4 test suite for {@link AllowModelFilter}.
 *
 * The tests cover:
 * <ul>
 *   <li>normal behaviour (accept / neutral) based on exact class match</li>
 *   <li>edge cases such as subclass mismatches, null allowed type, and null model argument</li>
 * </ul>
 */
public class AllowModelFilterTest {

    /**
     * Simple concrete subclass of {@link Model} used for subclass‑related tests.
     */
    static class DummyModel extends Model {
        // No additional behaviour required for the tests.
    }

    /**
     * Verify that {@code decide} returns {@link FilterReply#ACCEPT}
     * when the model's runtime class is exactly the allowed type.
     */
    @Test
    public void testDecideAcceptWhenModelClassMatches() {
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        Model model = new Model(); // runtime class is Model
        FilterReply reply = filter.decide(model);
        assertEquals("Expected ACCEPT when model class matches allowed type", FilterReply.ACCEPT, reply);
    }

    /**
     * Verify that {@code decide} returns {@link FilterReply#NEUTRAL}
     * when the model's runtime class differs from the allowed type.
     */
    @Test
    public void testDecideNeutralWhenModelClassDifferent() {
        AllowModelFilter filter = new AllowModelFilter(DummyModel.class);
        Model model = new Model(); // not a DummyModel
        FilterReply reply = filter.decide(model);
        assertEquals("Expected NEUTRAL when model class does not match allowed type", FilterReply.NEUTRAL, reply);
    }

    /**
     * Even if the allowed type is {@link Model}, a subclass instance should not be accepted
     * because the filter uses an exact class comparison (==).
     */
    @Test
    public void testDecideNeutralWhenSubclassInstanceAndBaseAllowed() {
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        Model subclassInstance = new DummyModel(); // subclass of Model
        FilterReply reply = filter.decide(subclassInstance);
        assertEquals("Expected NEUTRAL for subclass instance when allowed type is the base class", FilterReply.NEUTRAL, reply);
    }

    /**
     * When the allowed type is a concrete subclass and the model instance is exactly that subclass,
     * the filter must return {@link FilterReply#ACCEPT}.
     */
    @Test
    public void testDecideAcceptWhenAllowedIsSubclassAndModelIsExactSubclass() {
        AllowModelFilter filter = new AllowModelFilter(DummyModel.class);
        Model model = new DummyModel(); // exact match
        FilterReply reply = filter.decide(model);
        assertEquals("Expected ACCEPT for exact subclass match", FilterReply.ACCEPT, reply);
    }

    /**
     * The constructor does not guard against a {@code null} allowed type.
     * In that situation the filter should behave as if no type matches and always return NEUTRAL.
     */
    @Test
    public void testDecideNeutralWhenAllowedIsNull() {
        AllowModelFilter filter = new AllowModelFilter(null);
        Model model = new Model();
        FilterReply reply = filter.decide(model);
        assertEquals("Expected NEUTRAL when allowed type is null", FilterReply.NEUTRAL, reply);
    }

    /**
     * Passing {@code null} as the model argument should result in a {@link NullPointerException},
     * because the implementation dereferences the argument without a null‑check.
     */
    @Test(expected = NullPointerException.class)
    public void testDecideThrowsNullPointerExceptionWhenModelIsNull() {
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        filter.decide(null); // should throw NPE
    }
}
