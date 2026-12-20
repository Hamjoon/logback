package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link DenyAllModelFilter}.
 *
 * The class under test is trivial – it always returns {@link FilterReply#DENY}
 * regardless of the supplied {@link Model}.  The tests therefore verify:
 *
 * <ul>
 *   <li>the public method signature is present</li>
 *   <li>the method returns {@code DENY} for a regular {@code Model} instance</li>
 *   <li>the method returns {@code DENY} when {@code null} is passed (the implementation does not dereference the argument)</li>
 *   <li>multiple invocations consistently return the same enum constant</li>
 *   <li>the class implements {@link ModelFilter}</li>
 * </ul>
 *
 * No external dependencies are required; real {@code Model} objects are created
 * via their public constructor.
 */
public class DenyAllModelFilterTest {

    /**
     * Helper to create a fresh {@link DenyAllModelFilter}.
     */
    private DenyAllModelFilter createFilter() {
        return new DenyAllModelFilter();
    }

    /**
     * Verify that the {@code decide} method exists with the expected signature
     * and that the class implements {@link ModelFilter}.
     */
    @Test
    public void testImplementsModelFilter() {
        DenyAllModelFilter filter = createFilter();
        assertTrue("DenyAllModelFilter should implement ModelFilter",
                filter instanceof ModelFilter);
    }

    /**
     * Basic functionality test: a normal {@link Model} instance should be denied.
     */
    @Test
    public void testDecideReturnsDenyForRegularModel() {
        DenyAllModelFilter filter = createFilter();
        Model model = new Model();               // a simple, empty model
        FilterReply reply = filter.decide(model);
        assertSame("decide should return FilterReply.DENY for any model",
                FilterReply.DENY, reply);
    }

    /**
     * Edge‑case test: passing {@code null} must still result in {@code DENY}
     * because the implementation does not touch the argument.
     */
    @Test
    public void testDecideReturnsDenyWhenModelIsNull() {
        DenyAllModelFilter filter = createFilter();
        FilterReply reply = filter.decide(null);
        assertSame("decide should return FilterReply.DENY even when model is null",
                FilterReply.DENY, reply);
    }

    /**
     * Repeated calls should always yield the same enum constant.
     */
    @Test
    public void testDecideIsIdempotent() {
        DenyAllModelFilter filter = createFilter();
        Model model = new Model();

        for (int i = 0; i < 5; i++) {
            FilterReply reply = filter.decide(model);
            assertSame("Each call to decide must return the same DENY constant",
                    FilterReply.DENY, reply);
        }
    }

    /**
     * Verify that the returned enum is exactly the same instance as the
     * constant defined in {@link FilterReply}.  This also guards against
     * accidental creation of a new enum value.
     */
    @Test
    public void testDecideReturnsExactEnumInstance() {
        DenyAllModelFilter filter = createFilter();
        FilterReply reply = filter.decide(new Model());
        assertEquals("Returned enum should be equal to FilterReply.DENY",
                FilterReply.DENY, reply);
        assertTrue("Returned enum should be the identical instance",
                reply == FilterReply.DENY);
    }
}
