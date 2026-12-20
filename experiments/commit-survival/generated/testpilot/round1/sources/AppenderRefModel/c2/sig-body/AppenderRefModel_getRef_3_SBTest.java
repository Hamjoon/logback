package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderRefModel_getRef_3_SBTest {

    @Test
    public void testGetRef() {
        // Arrange: create a model and set a known reference value
        AppenderRefModel model = new AppenderRefModel();
        String expectedRef = "myAppender";
        model.setRef(expectedRef);

        // Act: retrieve the reference via the getter
        String actualRef = model.getRef();

        // Assert: the getter should return the value that was set
        assertEquals("AppenderRefModel#getRef() should return the value set via setRef()", 
                     expectedRef, actualRef);
    }
}
