package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import java.net.URL;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class IncludeAction_resourceAsURL_5_STest {

    @Test
    public void testResourceAsURL() {
        // ------------------------------------------------------------
        // Set up an IncludeAction with a real ContextBase so that
        // status messages (errors) are recorded and can be inspected.
        // ------------------------------------------------------------
        ContextBase context = new ContextBase();
        IncludeAction action = new IncludeAction();
        action.setContext(context);

        // ------------------------------------------------------------
        // 1) Positive case – a known class‑path resource.
        // ------------------------------------------------------------
        String classpathResource = "ch/qos/logback/core/joran/action/IncludeAction.class";
        URL url = action.resourceAsURL(classpathResource);
        assertNotNull("URL should not be null for an existing class‑path resource", url);
        // The URL string should end with the resource path we asked for.
        assertTrue("URL should point to the requested resource",
                url.toString().endsWith(classpathResource));

        // ------------------------------------------------------------
        // 2) Negative case – null resource attribute.
        // ------------------------------------------------------------
        URL nullUrl = action.resourceAsURL(null);
        assertNull("URL should be null when the resource attribute is null", nullUrl);

        // Verify that an error status was recorded for the missing attribute.
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        assertFalse("Status list should contain at least one entry", statusList.isEmpty());
        boolean hasMissingAttrError = statusList.stream()
                .anyMatch(s -> s.getMessage() != null && s.getMessage().contains("Missing resource attribute"));
        assertTrue("An error about a missing resource attribute should have been logged", hasMissingAttrError);
    }
}
