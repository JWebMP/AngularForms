import com.guicedee.client.services.config.IGuiceScanModuleInclusions;
import com.jwebmp.angular.forms.implementations.AngularFormScanModule;
import com.jwebmp.angular.forms.implementations.AngularTSOnBind;
import com.jwebmp.core.databind.IOnDataBind;

module com.jwebmp.angular.forms {
    exports com.jwebmp.angular.forms;
    exports com.jwebmp.angular.forms.enumerations;

    requires transitive com.jwebmp.core.angular;

    provides IOnDataBind with
            AngularTSOnBind;
    provides IGuiceScanModuleInclusions with
            AngularFormScanModule;

    opens com.jwebmp.angular.forms to
            com.google.guice,
            com.jwebmp.core,
            com.jwebmp.core.angular,
            tools.jackson.databind;
    opens com.jwebmp.angular.forms.implementations to
            com.google.guice,
            com.jwebmp.core,
            com.jwebmp.core.angular,
            tools.jackson.databind;
}
