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
        // 1. Default construction – origin should be the instance itself.
        ContextAwareBase defaultBase = new ContextAwareBase();
        Object defaultOrigin = defaultBase.getDeclaredOrigin();
        assertSame("Default origin should be the instance itself", defaultBase, defaultOrigin);

        // 2. Construction with an explicit origin via a subclass that forwards the protected constructor.
        // The origin must be a ContextAware, not a plain Object.
        ContextAware explicitOrigin = Mockito.mock(ContextAware.class);

        class CustomAware extends ContextAwareBase {
            CustomAware(ContextAware origin) {
                super(origin);
            }
        }

        CustomAware customAware = new CustomAware(explicitOrigin);
        Object retrievedOrigin = customAware.getDeclaredOrigin();
        assertSame("Explicit origin should be returned unchanged", explicitOrigin, retrievedOrigin);
    }
}
