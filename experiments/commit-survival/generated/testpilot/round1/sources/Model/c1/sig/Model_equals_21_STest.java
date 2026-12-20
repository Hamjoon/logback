package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Model#equals(Object)}.
 *
 * The test checks the fundamental contracts of {@code equals}:
 * <ul>
 *   <li>reflexivity – an object must be equal to itself</li>
 *   <li>non‑nullity – an object must not be equal to {@code null}</li>
 *   <li>type safety – an object must not be equal to an instance of a different class</li>
 *   <li>symmetry/consistency – two distinct {@code Model} instances should produce the same result when compared both ways</li>
 * </ul>
 *
 * The actual logical equality of two {@code Model} objects depends on the
 * implementation details of {@code Model}.  This test does not assume any
 * particular field values; it only verifies the generic contract that the
 * method must obey.
 */
public class Model_equals_21_STest {

    @Test
    public void testEquals() throws Exception {
        // Create two separate Model instances using the public no‑arg constructor.
        Model modelA = new Model();
        Model modelB = new Model();

        // 1. Reflexivity: an object must be equal to itself.
        assertTrue("Model should be equal to itself (reflexivity)", modelA.equals(modelA));

        // 2. Non‑nullity: an object must not be equal to null.
        assertFalse("Model should not be equal to null", modelA.equals(null));

        // 3. Type safety: an object must not be equal to an instance of a different class.
        assertFalse("Model should not be equal to an object of a different type",
                modelA.equals("a plain String"));

        // 4. Symmetry / consistency for two distinct Model instances.
        // The result of modelA.equals(modelB) must be the same as modelB.equals(modelA).
        boolean aEqualsB = modelA.equals(modelB);
        boolean bEqualsA = modelB.equals(modelA);
        assertThat("Equality must be symmetric for two Model instances",
                aEqualsB, Matchers.is(bEqualsA));

        // 5. Consistency: repeated invocations should yield the same result.
        for (int i = 0; i < 5; i++) {
            assertThat("Equality must be consistent across multiple calls",
                    modelA.equals(modelB), Matchers.is(aEqualsB));
        }
    }
}
