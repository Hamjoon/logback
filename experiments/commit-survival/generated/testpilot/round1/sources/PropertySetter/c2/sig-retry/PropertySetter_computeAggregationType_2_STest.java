package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Tests for {@link PropertySetter#computeAggregationType(String)}.
 */
public class PropertySetter_computeAggregationType_2_STest {

    /**
     * Simple bean with a standard JavaBean setter.
     */
    public static class SimpleBean {
        private String foo;

        public void setFoo(String foo) {
            this.foo = foo;
        }
    }

    @Test
    public void testComputeAggregationType() {
        // Arrange: a PropertySetter for a bean that has a "foo" property.
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setter = new PropertySetter(cache, new SimpleBean());

        // Act: compute the aggregation type for an existing property.
        AggregationType existing = setter.computeAggregationType("foo");

        // Assert: the method should return a non‑null AggregationType (the exact value is
        // implementation‑specific, but it must not be null).
        assertThat(existing, notNullValue());

        // Act: compute the aggregation type for a non‑existent property.
        AggregationType missing = setter.computeAggregationType("doesNotExist");

        // Assert: the method should still return a non‑null AggregationType (typically NOT_FOUND).
        assertThat(missing, notNullValue());
        // The two results should be different, because one property exists and the other does not.
        assertThat(existing, not(equalTo(missing)));
    }
}
