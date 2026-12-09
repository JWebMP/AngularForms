package com.jwebmp.angular.forms;

import com.guicedee.client.IGuiceContext;
import com.jwebmp.core.base.angular.client.annotations.components.NgInput;
import com.jwebmp.core.base.angular.client.annotations.references.NgComponentReference;
import com.jwebmp.core.base.angular.client.annotations.references.NgImportModule;
import com.jwebmp.core.base.angular.client.annotations.references.NgImportReference;
import com.jwebmp.core.base.angular.client.annotations.structures.NgField;
import com.jwebmp.core.base.angular.client.services.AnnotationHelper;
import com.jwebmp.core.base.angular.client.services.EventBusListenerDirective;
import com.jwebmp.core.base.angular.client.services.interfaces.IComponent;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.core.base.angular.client.services.interfaces.INgServiceProvider;
import com.jwebmp.core.base.html.Form;

import java.util.List;
import java.util.Set;

import static com.jwebmp.core.base.angular.client.services.interfaces.AnnotationUtils.getNgComponentReference;

@NgComponentReference(FormRegexProvider.class)
@NgField("regex = FormRegexProvider;")
@NgImportReference(value = "FormsModule", reference = "@angular/forms")
@NgImportModule("FormsModule")
@NgComponentReference(EventBusListenerDirective.class)
/**
 * An Angular template-driven {@code <form>} (see the <a href="https://html.spec.whatwg.org/multipage/forms.html#the-form-element">WHATWG HTML form element</a>)
 * that exposes itself as an {@code ngForm} template reference and, when a form data provider is set, generates an
 * {@code onSubmit()} method that sends the provider's data through its service.
 *
 * @param <J> the self type, for fluent chaining
 */
public class AngularForm<J extends AngularForm<J>> extends Form<J> implements INgComponent<J> {
    private INgServiceProvider<?> formDataProvider;

    AngularForm() {}

    /**
     * Creates a form with the given id, which is also used as the template reference name ({@code #id="ngForm"}).
     *
     * @param id               the id and template reference name of the form
     * @param formDataProvider the provider whose data the generated {@code onSubmit()} sends, or null for none
     */
    public AngularForm(String id, INgServiceProvider<?> formDataProvider) {
        setID(id);
        setFormDataProvider(formDataProvider);
    }

    @Override
    protected void init() {
        addAttribute("#" + getID(), "ngForm");
        super.init();
    }

    /**
     * Sets the provider whose data is sent by the generated {@code onSubmit()} method.
     *
     * @param formDataProvider the provider, or null to generate no submit method
     * @return this form
     */
    @SuppressWarnings("unchecked")
    public J setFormDataProvider(INgServiceProvider<?> formDataProvider) {
        this.formDataProvider = formDataProvider;
        if (this.formDataProvider != null) {
            addConfiguration(getNgComponentReference((Class<? extends IComponent<?>>) formDataProvider.getClass()));
        }
        return (J) this;
    }

    @Override
    public List<String> methods() {
        List<String> out = INgComponent.super.methods();
        if (formDataProvider == null) {
            return out;
        }

        StringBuilder sendDataString = new StringBuilder();

        sendDataString.append("onSubmit() {\n");

        List<NgInput> inputList =
                IGuiceContext.get(AnnotationHelper.class).getAnnotationFromClass(getClass(), NgInput.class);
        StringBuilder inputs = new StringBuilder();
        for (NgInput ngInput : inputList) {
            if (ngInput.additionalData()) {
                inputs.append(
                        "\t\tthis." + getFormDataProvider().getAnnotation().referenceName() + ".additionalData."
                                + ngInput.value() + " = this." + ngInput.value() + ";\n");
            }
        }
        sendDataString.append(inputs.toString());

        sendDataString.append("""
                 this.%s.sendData(this.%s.%s);
                }
                """.formatted(
                        getFormDataProvider().getAnnotation().referenceName(),
                        getFormDataProvider().getAnnotation().referenceName(),
                        getFormDataProvider().getAnnotation().variableName()));
        out.add(sendDataString.toString());

        return out;
    }

    /**
     * Returns the form data provider.
     *
     * @return the form data provider, or null when it has not been set
     */
    public INgServiceProvider<?> getFormDataProvider() {
        return formDataProvider;
    }

    /**
     * Returns the name under which the provider's data service is injected in the generated component.
     *
     * @return the provider's reference name, or {@code formDataProvider} when no provider is set
     */
    public String getServiceName() {
        if (formDataProvider == null) {
            return "formDataProvider";
        }
        return getFormDataProvider().getAnnotation().referenceName();
    }
}
