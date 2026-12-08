package com.jwebmp.angular.forms;

import com.jwebmp.core.base.html.inputs.InputTextType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AngularFormBindingTest {
    @Test
    void bindsUnnamedInputsWithTheirIdsAndPreservesExplicitControlNames() {
        var email = new InputTextType<>().setID("customer-email");
        email.removeAttribute("name");
        var postcode = new InputTextType<>().setID("customer-postcode").setName("postalCode");

        assertSame(email, email.bind("customer.email"));
        postcode.bind("customer.postcode");

        assertEquals("customer-email", email.getAttribute("name"));
        assertEquals("postalCode", postcode.getAttribute("name"));

        var form = new AngularForm<>("customerForm", null);
        form.add(email);
        form.add(postcode);
        String template = form.toString(true);
        assertTrue(template.contains("[(ngModel)]=\"customer.email\""));
        assertTrue(template.contains("name=\"customer-email\""));
        assertTrue(template.contains("[(ngModel)]=\"customer.postcode\""));
        assertTrue(template.contains("name=\"postalCode\""));
    }
}
