// Use this package and copy the imports your test needs.
package ch.qos.logback.core;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.FilterAttachableImpl;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// ch.qos.logback.core.AppenderBase
// public String getName()
public class AppenderBase_getName_1_STest {

    @Test
    public void testGetName() {
        // Create a concrete instance of the abstract AppenderBase
        AppenderBase<Object> appender = new AppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }
        };

        // 1. Default name should be null
        assertNull("Default name should be null", appender.getName());

        // 2. After setting a name, getName should return it
        String firstName = "myAppender";
        appender.setName(firstName);
        assertEquals("Name should be set correctly", firstName, appender.getName());

        // 3. Changing the name should be reflected
        String secondName = "anotherName";
        appender.setName(secondName);
        assertEquals("Name should be updated", secondName, appender.getName());

        // 4. Setting the name back to null should result in a null return
        appender.setName(null);
        assertNull("Name should be null after setting null", appender.getName());
    }
}
