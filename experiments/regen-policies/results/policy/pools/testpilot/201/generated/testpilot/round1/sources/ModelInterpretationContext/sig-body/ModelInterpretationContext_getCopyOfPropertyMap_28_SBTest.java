package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ModelInterpretationContext_getCopyOfPropertyMap_28_SBTest {

    @Test
    public void testGetCopyOfPropertyMap() {
        // Arrange: create a minimal Context and a ModelInterpretationContext instance.
        Context context = new ContextBase();
        Model dummyModel = null; // Model is not needed for this test.
        ModelInterpretationContext mic = new ModelInterpretationContext(context, dummyModel);

        // Act: put a property and obtain a copy of the internal map.
        mic.putProperty("testKey", "testValue");
        Map<String, String> copy1 = mic.getCopyOfPropertyMap();

        // Assert: the copy contains the property we just added.
        assertThat(copy1, hasEntry("testKey", "testValue"));

        // Modify the returned map and ensure it does not affect the internal state.
        copy1.remove("testKey");
        Map<String, String> copy2 = mic.getCopyOfPropertyMap();

        // The internal map should still contain the original entry.
        assertThat(copy2, hasEntry("testKey", "testValue"));
        // The first copy should no longer contain the entry (prove it is a separate instance).
        assertThat(copy1, not(hasKey("testKey")));
    }
}
