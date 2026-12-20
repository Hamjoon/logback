package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class DenyModelFilterTest {

    /**
     * Simple concrete Model subclass used for testing.
     */
    public static class AllowedModel extends Model {
        // No extra behaviour – just a distinct class.
    }

    /**
     * Model subclass that will be configured as the denied type.
     */
    public static class DeniedModel extends Model {
        // No extra behaviour – just a distinct class.
    }

    /**
     * Sub‑class of the denied type. Because {@code DenyModelFilter}
     * uses a strict class equality check (==), instances of this class
     * must be treated as neutral, not denied.
     */
    public static class SubDeniedModel extends DeniedModel {
        // No extra behaviour – just a distinct class.
    }

    /**
     * Verify that the filter returns {@link FilterReply#DENY}
     * when the model instance is exactly of the denied type.
     */
    @Test
    public void testDecideDeniesExactType() {
        DenyModelFilter filter = new DenyModelFilter(DeniedModel.class);
        Model model = new DeniedModel();

        FilterReply reply = filter.decide(model);
        assertEquals("Exact denied type should be DENY", FilterReply.DENY, reply);
    }

    /**
     * Verify that the filter returns {@link FilterReply#NEUTRAL}
     * for a model whose class differs from the denied type.
     */
    @Test
    public void testDecideNeutralForOtherType() {
        DenyModelFilter filter = new DenyModelFilter(DeniedModel.class);
        Model model = new AllowedModel();

        FilterReply reply = filter.decide(model);
        assertEquals("Different type should be NEUTRAL", FilterReply.NEUTRAL, reply);
    }

    /**
     * Because the implementation uses strict class equality,
     * a subclass of the denied type must be treated as neutral.
     */
    @Test
    public void testDecideNeutralForSubclassOfDenied() {
        DenyModelFilter filter = new DenyModelFilter(DeniedModel.class);
        Model model = new SubDeniedModel();

        FilterReply reply = filter.decide(model);
        assertEquals("Subclass of denied type should be NEUTRAL", FilterReply.NEUTRAL, reply);
    }

    /**
     * When the filter is constructed with a {@code null} denied type,
     * the comparison always fails and the filter should return NEUTRAL
     * for any non‑null model.
     */
    @Test
    public void testDecideNeutralWhenDeniedTypeIsNull() {
        DenyModelFilter filter = new DenyModelFilter(null);
        Model model = new AllowedModel();

        FilterReply reply = filter.decide(model);
        assertEquals("Null denied type should result in NEUTRAL", FilterReply.NEUTRAL, reply);
    }

    /**
     * The contract of {@code decide} does not specify handling of {@code null}
     * arguments. The current implementation will throw a {@link NullPointerException}
     * when {@code model} is {@code null}. This test documents that behaviour.
     */
    @Test(expected = NullPointerException.class)
    public void testDecideThrowsNPEWhenModelIsNull() {
        DenyModelFilter filter = new DenyModelFilter(DeniedModel.class);
        filter.decide(null); // should throw NPE
    }
}
