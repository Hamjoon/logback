package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class AllowModelFilterTest {

    /**
     * Simple concrete subclass of {@link Model} used to distinguish
     * between different model types in the tests.
     */
    private static class SubModel extends Model {
        public SubModel() {
            // No‑op constructor – all behaviour of Model is sufficient for the tests.
        }
    }

    /**
     * Verify that {@link AllowModelFilter#decide(Model)} returns {@link FilterReply#ACCEPT}
     * when the supplied model's runtime class is exactly the allowed type.
     */
    @Test
    public void testDecideAcceptWhenModelClassMatches() {
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        Model model = new Model();               // runtime class == Model.class
        FilterReply reply = filter.decide(model);
        assertEquals("Expected ACCEPT when model class matches allowed type",
                FilterReply.ACCEPT, reply);
    }

    /**
     * Verify that {@link AllowModelFilter#decide(Model)} returns {@link FilterReply#NEUTRAL}
     * when the supplied model's runtime class differs from the allowed type.
     */
    @Test
    public void testDecideNeutralWhenModelClassDiffers() {
        AllowModelFilter filter = new AllowModelFilter(SubModel.class);
        Model model = new Model();               // runtime class != SubModel.class
        FilterReply reply = filter.decide(model);
        assertEquals("Expected NEUTRAL when model class does not match allowed type",
                FilterReply.NEUTRAL, reply);
    }

    /**
     * Verify that a subclass instance does NOT match the allowed type when the
     * allowed type is the superclass. The comparison uses {@code ==} on the
     * runtime class, not {@code instanceof}, so the result must be NEUTRAL.
     */
    @Test
    public void testDecideNeutralWhenAllowedIsSuperclassButModelIsSubclass() {
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        Model model = new SubModel();            // runtime class == SubModel.class
        FilterReply reply = filter.decide(model);
        assertEquals("Expected NEUTRAL when allowed type is a superclass of the model's class",
                FilterReply.NEUTRAL, reply);
    }

    /**
     * Verify behavior when the filter is constructed with a {@code null}
     * allowed type. The implementation will never match, so the reply must be NEUTRAL.
     */
    @Test
    public void testDecideNeutralWhenAllowedTypeIsNull() {
        AllowModelFilter filter = new AllowModelFilter(null);
        Model model = new Model();
        FilterReply reply = filter.decide(model);
        assertEquals("Expected NEUTRAL when allowed type is null",
                FilterReply.NEUTRAL, reply);
    }

    /**
     * Verify that a {@code null} model causes a {@link NullPointerException}.
     * The implementation calls {@code model.getClass()}, which throws NPE for a null argument.
     */
    @Test(expected = NullPointerException.class)
    public void testDecideThrowsNPEWhenModelIsNull() {
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        filter.decide(null);                     // should throw NPE
    }
}
