package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class AppenderModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an original AppenderModel instance
        AppenderModel original = new AppenderModel();

        // Act: invoke the protected makeNewInstance method
        AppenderModel copy = original.makeNewInstance();

        // Assert: a new, non‑null instance is returned and it is a different object
        assertNotNull("makeNewInstance should not return null", copy);
        assertNotSame("makeNewInstance should return a different instance", original, copy);
        assertThat(copy, Matchers.instanceOf(AppenderModel.class));
    }
}
