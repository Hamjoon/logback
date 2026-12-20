package ch.qos.logback.core.encoder;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link LayoutWrappingEncoder#setImmediateFlush(boolean)}.
 */
public class LayoutWrappingEncoder_setImmediateFlush_5_SBDTest {

    @Test
    public void testSetImmediateFlush() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create encoder, give it a dummy layout and a real context
        // -----------------------------------------------------------------
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        Layout<String> dummyLayout = Mockito.mock(Layout.class);
        encoder.setLayout(dummyLayout);

        // a real Context supplies a functional StatusManager
        encoder.setContext(new ContextBase());

        // ---------------------------------------------------------------
        // Assert – default value of immediateFlush is true (via reflection)
        // ---------------------------------------------------------------
        Field immediateFlushField = LayoutWrappingEncoder.class.getDeclaredField("immediateFlush");
        immediateFlushField.setAccessible(true);
        assertTrue("default immediateFlush should be true", (Boolean) immediateFlushField.get(encoder));

        // ---------------------------------------------------------------
        // Act – change the flag
        // ---------------------------------------------------------------
        encoder.setImmediateFlush(false);

        // ---------------------------------------------------------------
        // Assert – the field has been updated
        // ---------------------------------------------------------------
        assertFalse("immediateFlush should be false after setter", (Boolean) immediateFlushField.get(encoder));

        // ---------------------------------------------------------------
        // Assert – two WARN messages have been added by the setter
        // ---------------------------------------------------------------
        List<Status> warnStatuses = encoder.getStatusManager()
                                            .getCopyOfStatusList()
                                            .stream()
                                            .filter(s -> s.getLevel() == Status.WARN)
                                            .collect(Collectors.toList());

        assertEquals("setter should emit exactly two WARN messages", 2, warnStatuses.size());

        // Both messages must contain the word "immediateFlush"
        for (Status s : warnStatuses) {
            assertThat(s.getMessage(), containsString("immediateFlush"));
        }

        // One of the messages must contain the guidance about moving the property
        assertThat(
                warnStatuses.stream().map(Status::getMessage).collect(Collectors.toList()),
                hasItem(containsString("Please move \"immediateFlush\" property into the enclosing appender"))
        );
    }
}
