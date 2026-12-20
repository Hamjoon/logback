package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_initCollisionMaps_5_STest {

    /**
     * Subclass that exposes the protected {@code initCollisionMaps()} method.
     */
    private static class TestableContext extends ContextBase {
        void invokeInitCollisionMaps() {
            // call the protected method from the superclass
            super.initCollisionMaps();
        }
    }

    @Test
    public void testInitCollisionMaps() {
        // Arrange
        TestableContext ctx = new TestableContext();

        // Act
        ctx.invokeInitCollisionMaps();

        // Assert – the default objects that ContextBase registers must be present
        // and must be the exact instances we expect.
        assertSame("Context should be registered under its own key",
                ctx, ctx.getObject("context"));

        assertSame("StatusManager should be registered under its key",
                ctx.getStatusManager(),
                ctx.getObject("statusManager"));

        assertSame("LifeCycle should be registered under its own key",
                ctx, ctx.getObject("lifeCycle"));

        assertSame("ConfigurationEventListener should be registered under its key",
                ctx, ctx.getObject("configurationEventListener"));
    }
}
