package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link DefaultNestedComponentRegistry#duplicate(DefaultNestedComponentRegistry)}.
 */
public class DefaultNestedComponentRegistry_duplicate_1_STest {

    @Test
    public void testDuplicate() {
        // first registry with two components, one of which will be overridden
        DefaultNestedComponentRegistry registry1 = new DefaultNestedComponentRegistry();
        registry1.addComponent("first", String.class);
        registry1.addComponent("common", String.class);

        // second registry with a distinct component and a component that collides with the first registry
        DefaultNestedComponentRegistry registry2 = new DefaultNestedComponentRegistry();
        registry2.addComponent("second", Integer.class);
        registry2.addComponent("common", Integer.class);

        // perform the duplicate operation – registry1 should absorb all entries from registry2
        registry1.duplicate(registry2);

        // verify that original entries from registry1 are still present
        assertThat(registry1.getComponentClass("first"), Matchers.equalTo(String.class));

        // verify that entries from registry2 have been added
        assertThat(registry1.getComponentClass("second"), Matchers.equalTo(Integer.class));

        // verify that the colliding entry has been overwritten by the value from registry2
        assertThat(registry1.getComponentClass("common"), Matchers.equalTo(Integer.class));

        // ensure that registry2 itself has not been altered by the duplicate operation
        assertThat(registry2.getComponentClass("common"), Matchers.equalTo(Integer.class));
        assertThat(registry2.getComponentClass("second"), Matchers.equalTo(Integer.class));
    }
}
