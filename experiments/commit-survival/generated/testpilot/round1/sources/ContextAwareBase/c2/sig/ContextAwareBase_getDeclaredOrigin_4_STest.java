package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextAwareBase#getDeclaredOrigin()}.
 */
public class ContextAwareBase_getDeclaredOrigin_4_STest {

    @Test
    public void testGetDeclaredOrigin() {
        // Create a concrete instance of ContextAwareBase via an anonymous subclass
        ContextAwareBase base = new ContextAwareBase() {};

        // By default the declared origin should be the instance itself
        assertSame("Default declared origin should be the instance itself",
                base, base.getDeclaredOrigin());

        // Change the declared origin to a custom object
        Object customOrigin = new Object();
        base.setDeclaredOrigin(customOrigin);

        // Verify that getDeclaredOrigin now returns the custom object
        assertSame("Declared origin should be the custom object after setting it",
                customOrigin, base.getDeclaredOrigin());

        // Setting the declared origin back to null should be reflected as well
        base.setDeclaredOrigin(null);
        assertNull("Declared origin should be null after setting it to null",
                base.getDeclaredOrigin());
    }
}
