package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.AllowModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link AllowModelFilter#decide(Model)}.
 */
public class AllowModelFilter_decide_1_SBTest {

    @Test
    public void testDecide() throws Exception {
        // Create a mock Model that will be the *allowed* instance.
        Model allowedMock = Mockito.mock(Model.class);
        Class<? extends Model> allowedClass = allowedMock.getClass();

        // Create a different Model instance (a dynamic proxy) that must be rejected.
        Model otherModel = (Model) java.lang.reflect.Proxy.newProxyInstance(
                Model.class.getClassLoader(),
                new Class[]{Model.class},
                (proxy, method, args) -> null);

        // Instantiate the filter and inject the allowed model type via reflection.
        AllowModelFilter filter = new AllowModelFilter();
        Field field = AllowModelFilter.class.getDeclaredField("allowedModelType");
        field.setAccessible(true);
        field.set(filter, allowedClass);

        // The mock whose class matches the allowed type should be ACCEPTED.
        FilterReply replyForAllowed = filter.decide(allowedMock);
        assertEquals("Model of allowed type should be ACCEPTED", FilterReply.ACCEPT, replyForAllowed);

        // The proxy (different class) should be NEUTRAL.
        FilterReply replyForOther = filter.decide(otherModel);
        assertEquals("Model of non‑allowed type should be NEUTRAL", FilterReply.NEUTRAL, replyForOther);
    }
}
