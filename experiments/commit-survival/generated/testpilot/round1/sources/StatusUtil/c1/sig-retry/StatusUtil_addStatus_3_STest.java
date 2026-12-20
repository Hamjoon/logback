package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Test for {@link StatusUtil#addStatus(Status)}.
 */
public class StatusUtil_addStatus_3_STest {

    /**
     * Verifies that a {@link Status} added via {@code StatusUtil.addStatus}
     * is stored in the internal status list.
     */
    @Test
    public void testAddStatus() throws Exception {
        // Obtain the internal status list before the operation.
        List<Status> before = getInternalStatusList();
        int initialSize = before.size();

        // Create a status instance and add it.
        Status testStatus = new ErrorStatus("test message", null);
        // addStatus is an instance method, so we need a StatusUtil object
        new StatusUtil().addStatus(testStatus);

        // Obtain the internal status list after the operation.
        List<Status> after = getInternalStatusList();

        // The list should have grown by exactly one element.
        assertEquals("Status list size should increase by one", initialSize + 1, after.size());

        // The newly added status must be present in the list.
        assertThat("Added status should be present in the list", after, Matchers.hasItem(testStatus));
    }

    /**
     * Uses reflection to retrieve the private static {@code statusList} field
     * from {@link StatusUtil}.
     *
     * @return the internal mutable list that stores statuses
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private List<Status> getInternalStatusList() throws Exception {
        Field field = StatusUtil.class.getDeclaredField("statusList");
        field.setAccessible(true);
        return (List<Status>) field.get(null);
    }
}
