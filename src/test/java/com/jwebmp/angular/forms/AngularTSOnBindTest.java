package com.jwebmp.angular.forms;

import com.jwebmp.angular.forms.implementations.AngularTSOnBind;
import com.jwebmp.core.base.html.DivSimple;
import com.jwebmp.core.base.html.Paragraph;
import com.jwebmp.core.base.html.inputs.InputTextType;
import com.jwebmp.core.databind.IOnDataBind;
import org.junit.jupiter.api.Test;


import static org.junit.jupiter.api.Assertions.*;

class AngularTSOnBindTest {

    @Test
    void aBoundInputGetsTwoWayNgModelAndANameTakenFromItsId() {
        InputTextType<?> input = new InputTextType<>().setID("surname");
        input.removeAttribute("name");

        new AngularTSOnBind().onBind(input, "person.surname");

        assertEquals("person.surname", input.getAttribute("[(ngModel)]"));
        assertEquals("surname", input.getAttribute("name"));
    }

    @Test
    void anExplicitInputNameIsPreserved() {
        InputTextType<?> input = new InputTextType<>().setID("surname").setName("lastName");

        new AngularTSOnBind().onBind(input, "person.surname");

        assertEquals("lastName", input.getAttribute("name"));
    }

    @Test
    void bindingNullRemovesTheNgModelFromTheInput() {
        InputTextType<?> input = new InputTextType<>().setID("surname");
        new AngularTSOnBind().onBind(input, "person.surname");
        assertNotNull(input.getAttribute("[(ngModel)]"));

        new AngularTSOnBind().onBind(input, null);

        assertFalse(input.toString(true).contains("ngModel"), input.toString(true));
    }

    @Test
    void aBoundParagraphInterpolatesTheValueAfterItsExistingText() {
        Paragraph<?> paragraph = new Paragraph<>().setText("Hello ");

        new AngularTSOnBind().onBind(paragraph, "user.name");

        assertEquals("Hello {{user.name}}", paragraph.getText(0).toString());
    }

    @Test
    void aParagraphBindingThatAlreadyUsesInterpolationIsNotWrappedTwice() {
        Paragraph<?> paragraph = new Paragraph<>().setText("Total: ");

        new AngularTSOnBind().onBind(paragraph, "{{order.total}}");

        assertEquals("Total: {{order.total}}", paragraph.getText(0).toString());
    }

    @Test
    void anyOtherComponentIsBoundWithNgModel() {
        DivSimple<?> div = new DivSimple<>();

        new AngularTSOnBind().onBind(div, "state.value");

        assertEquals("state.value", div.getAttribute("[(ngModel)]"));
    }

    @Test
    void theBindingIsRegisteredAsADataBindingService() {
        java.lang.module.ModuleDescriptor descriptor = AngularTSOnBind.class.getModule().getDescriptor();
        assertNotNull(descriptor);
        assertTrue(descriptor.provides().stream()
                .anyMatch(p -> p.service().equals(IOnDataBind.class.getName())
                        && p.providers().contains(AngularTSOnBind.class.getName())));
    }

    @Test
    void theRegularExpressionProviderEmitsStaticPatternFieldsWithBackticksEscaped() {
        var fields = new FormRegexProvider().fields().stream().filter(f -> !f.isEmpty()).toList();

        assertFalse(fields.isEmpty(), "the core regular expression registry is exposed to the form");
        for (String field : fields) {
            assertTrue(field.startsWith("public static "), field);
            assertTrue(field.contains(" : string = `") && field.endsWith("`"), field);
            String pattern = field.substring(field.indexOf('`') + 1, field.length() - 1);
            // a raw backtick would end the TypeScript template literal early
            assertFalse(pattern.replace("\\`", "").contains("`"), field);
        }
        assertTrue(fields.stream().anyMatch(f -> f.startsWith("public static emailField : string = `")));
        assertTrue(fields.stream().anyMatch(f -> f.contains("\\`")), "the e-mail pattern contains an escaped backtick");
    }
}
