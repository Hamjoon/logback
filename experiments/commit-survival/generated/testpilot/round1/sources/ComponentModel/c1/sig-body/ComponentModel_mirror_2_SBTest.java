package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the protected {@code mirror(Model)} method of {@link ComponentModel}.
 * The method is exercised via a small public subclass that simply forwards the
 * call to the protected implementation.
 */
public class ComponentModel_mirror_2_SBTest {

    /**
     * Verifies that {@code ComponentModel.mirror(Model)} copies the {@code className}
     * field from the source model to the target model.
     */
    @Test
    public void testMirror() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a source ComponentModel and set its className field.
        // --------------------------------------------------------------------
        ComponentModel source = new ComponentModel();

        // The field {@code className} is declared in ComponentModel (protected).
        // Use reflection to set a distinctive value.
        Field classNameField = ComponentModel.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        String expectedClassName = "com.example.MyComponent";
        classNameField.set(source, expectedClassName);

        // --------------------------------------------------------------------
        // Act – invoke the protected mirror method via a public wrapper subclass.
        // --------------------------------------------------------------------
        class TestableComponentModel extends ComponentModel {
            /** Exposes the protected {@code mirror} method for testing. */
            void callMirror(Model that) {
                super.mirror(that);
            }
        }

        TestableComponentModel target = new TestableComponentModel();
        target.callMirror(source);

        // --------------------------------------------------------------------
        // Assert – the target's className must now equal the source's value.
        // --------------------------------------------------------------------
        String actualClassName = (String) classNameField.get(target);
        assertEquals("The className field should be copied by mirror()", expectedClassName, actualClassName);
    }
}
