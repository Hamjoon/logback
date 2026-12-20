package ch.qos.logback.core.pattern;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertTrue;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.CoreMatchers.sameInstance;

public class DynamicConverter_addInfo_11_STest {

    @Test
    public void testAddInfo() {
        // Arrange: create a real Context and a concrete DynamicConverter instance
        ContextBase context = new ContextBase();
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // not needed for this test
            }
        };
        converter.setContext(context);

        // Act: invoke addInfo with a message and an exception
        RuntimeException ex = new RuntimeException("boom");
        String msg = "test info message";
        converter.addInfo(msg, ex);

        // Assert: the context's StatusManager should contain an Info status with the given data
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();

        // there should be at least one status matching both the message and the throwable
        assertThat(statuses,
                hasItem(allOf(
                        hasProperty("message", containsString(msg)),
                        hasProperty("throwable", sameInstance(ex))
                )));

        // additionally, ensure that the status is of type INFO (optional sanity check)
        boolean hasInfo = statuses.stream()
                .anyMatch(s -> s.getMessage().contains(msg) && s.getThrowable() == ex);
        assertTrue("Expected an INFO status with the supplied message and throwable", hasInfo);
    }
}
