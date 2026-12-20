package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class IdentityCompositeConverter_transform_1_STest {

    /**
     * A concrete subclass that exposes the protected {@code transform} method
     * as a public method so it can be invoked from the test.
     */
    private static class TestIdentityCompositeConverter extends IdentityCompositeConverter<Object> {
        public String publicTransform(Object event, String in) {
            return super.transform(event, in);
        }
    }

    @Test
    public void testTransform() {
        TestIdentityCompositeConverter converter = new TestIdentityCompositeConverter();

        // Simple non‑null input should be returned unchanged
        String input = "sample message";
        String result = converter.publicTransform(new Object(), input);
        assertThat("The transformer should return the original string unchanged", result, is(input));

        // Null input should be propagated as null (the default implementation does not alter null)
        String nullResult = converter.publicTransform(null, null);
        assertThat("Transforming a null string should yield null", nullResult, nullValue());
    }
}
