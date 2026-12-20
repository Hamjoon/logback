package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class DenyModelFilterTest {

    /**
     * Simple subclass of {@link Model} used to verify that the filter
     * works on exact class matches only (i.e. it does not treat subclasses
     * as the denied type).
     */
    private static class SubModel extends Model {
        // No additional behaviour required for the tests.
    }

    /**
     * Verify that when the model instance is of the exact denied type,
     * {@link DenyModelFilter#decide(Model)} returns {@link FilterReply#DENY}.
     */
    @Test
    public void testDecide_DeniedExactType_ReturnsDeny() {
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        Model model = new Model(); // model.getClass() == Model.class

        FilterReply reply = filter.decide(model);
        assertEquals("Expected DENY for exact denied type", FilterReply.DENY, reply);
    }

    /**
     * Verify that when the model instance is NOT of the exact denied type,
     * the filter returns {@link FilterReply#NEUTRAL}.
     */
    @Test
    public void testDecide_NonDeniedExactType_ReturnsNeutral() {
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        SubModel subModel = new SubModel(); // subclass, not exact match

        FilterReply reply = filter.decide(subModel);
        assertEquals("Expected NEUTRAL for non‑denied type", FilterReply.NEUTRAL, reply);
    }

    /**
     * Verify that the filter works when the denied type itself is a subclass.
     * The filter must deny only instances of that exact subclass.
     */
    @Test
    public void testDecide_DeniedSubClass_ReturnsDenyOnlyForExactSubclass() {
        DenyModelFilter filter = new DenyModelFilter(SubModel.class);
        SubModel subModel = new SubModel(); // exact match => DENY
        Model baseModel = new Model();       // not a SubModel => NEUTRAL

        assertEquals("SubModel instance should be DENIED",
                FilterReply.DENY, filter.decide(subModel));

        assertEquals("Base Model instance should be NEUTRAL",
                FilterReply.NEUTRAL, filter.decide(baseModel));
    }

    /**
     * Edge case: the filter is constructed with a {@code null} denied type.
     * According to the implementation, any non‑null model will compare
     * {@code model.getClass() == null} which is always {@code false},
     * therefore the filter must return {@link FilterReply#NEUTRAL}.
     */
    @Test
    public void testDecide_NullDeniedType_ReturnsNeutral() {
        DenyModelFilter filter = new DenyModelFilter(null);
        Model model = new Model();

        FilterReply reply = filter.decide(model);
        assertEquals("When deniedModelType is null, result should be NEUTRAL",
                FilterReply.NEUTRAL, reply);
    }

    /**
     * Edge case: passing {@code null} as the model argument.
     * The method attempts to call {@code model.getClass()}, which should
     * throw a {@link NullPointerException}. This behaviour is verified.
     */
    @Test(expected = NullPointerException.class)
    public void testDecide_NullModel_ThrowsNullPointerException() {
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        filter.decide(null); // should throw NPE
    }
}
