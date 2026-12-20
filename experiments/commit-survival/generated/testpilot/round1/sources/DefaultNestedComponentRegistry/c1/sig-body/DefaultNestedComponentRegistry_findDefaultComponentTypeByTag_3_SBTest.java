package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultNestedComponentRegistry_findDefaultComponentTypeByTag_3_SBTest {

    // a simple dummy component used only for this test
    public static class DummyComponent {
    }

    @Test
    public void testFindDefaultComponentTypeByTag() {
        // arrange
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.registerDefaultComponent("dummy", DummyComponent.class);

        // act & assert – known tag returns the canonical name
        String result = registry.findDefaultComponentTypeByTag("dummy");
        assertEquals(DummyComponent.class.getCanonicalName(), result);

        // act & assert – unknown tag returns null
        assertNull(registry.findDefaultComponentTypeByTag("nonexistent"));
    }
}
