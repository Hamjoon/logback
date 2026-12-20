package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertyModelHandler#checkResourceAttributeSanity(PropertyModel)}.
 */
public class PropertyModelHandler_checkResourceAttributeSanity_6_STest {

    @Test
    public void testCheckResourceAttributeSanity() {
        // Arrange – create the handler and inject a mock Context (the method does not use it,
        // but the handler expects a Context to be set).
        PropertyModelHandler handler = new PropertyModelHandler();
        Context mockContext = Mockito.mock(Context.class);
        handler.setContext(mockContext);

        // Positive case – a resource that exists on the classpath.
        PropertyModel goodModel = new PropertyModel();
        goodModel.setName("good");
        // "java/lang/String.class" is guaranteed to be present on any standard JDK classpath.
        goodModel.setResource("java/lang/String.class");

        // Act & Assert – the sanity check should succeed.
        assertTrue("Existing classpath resource should be considered sane",
                handler.checkResourceAttributeSanity(goodModel));

        // Negative case – a resource that does NOT exist.
        PropertyModel badModel = new PropertyModel();
        badModel.setName("bad");
        badModel.setResource("nonexistent/resource/does/not/exist.xyz");

        // Act & Assert – the sanity check should fail.
        assertFalse("Non‑existent classpath resource should be considered insane",
                handler.checkResourceAttributeSanity(badModel));
    }
}
