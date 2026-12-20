package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;

public class DependencyDefinition_getDepender_2_SBTest {

    @Test
    public void testGetDepender() throws Exception {
        // Arrange: create a mock Model and a fresh DependencyDefinition instance
        Model mockModel = Mockito.mock(Model.class);
        DependencyDefinition dd = new DependencyDefinition();

        // Use reflection to inject the mock into the private 'depender' field
        Field dependerField = DependencyDefinition.class.getDeclaredField("depender");
        dependerField.setAccessible(true);
        dependerField.set(dd, mockModel);

        // Act: retrieve the depender via the getter
        Model actual = dd.getDepender();

        // Assert: the getter should return the exact instance we injected
        assertSame("The returned depender should be the same instance that was set", mockModel, actual);
    }
}
