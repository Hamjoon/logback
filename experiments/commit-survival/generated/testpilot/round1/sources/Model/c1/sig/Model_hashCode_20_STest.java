package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class Model_hashCode_20_STest {

    @Test
    public void testHashCode() {
        // Create two distinct anonymous subclasses of Model.
        Model modelA = new Model() {};
        Model modelB = new Model() {};

        // The hashCode contract requires that repeated invocations on the same object
        // return the same integer value as long as the object is not modified.
        int hashAFirst = modelA.hashCode();
        int hashASecond = modelA.hashCode();
        assertEquals("hashCode should be deterministic for the same instance", hashAFirst, hashASecond);

        int hashBFirst = modelB.hashCode();
        int hashBSecond = modelB.hashCode();
        assertEquals("hashCode should be deterministic for the same instance", hashBFirst, hashBSecond);

        // While different instances are allowed to have colliding hash codes,
        // it is very unlikely for two freshly created objects with no state.
        // This assertion guards against the trivial implementation that returns a constant.
        assertNotEquals("Two different Model instances should not share the same hashCode (unlikely constant implementation)",
                hashAFirst, hashBFirst);
    }
}
