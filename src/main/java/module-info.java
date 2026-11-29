module com.jwebmp.plugins.materialdesignicons {
    exports com.jwebmp.plugins.materialdesignicons;

    requires com.jwebmp.core;
    requires com.jwebmp.core.base.angular.client;
    requires com.guicedee.guicedinjection;

    provides com.jwebmp.core.services.IPageConfigurator with
            com.jwebmp.plugins.materialdesignicons.MaterialDesignIconsPageConfigurator;
    provides com.guicedee.client.services.config.IGuiceScanModuleExclusions with
            com.jwebmp.plugins.materialdesignicons.implementations.MaterialDesignIconsExclusionsModule;

    opens com.jwebmp.plugins.materialdesignicons to
            tools.jackson.databind,
            com.jwebmp.core;

    provides com.guicedee.client.services.config.IGuiceScanJarExclusions with
            com.jwebmp.plugins.materialdesignicons.implementations.MaterialDesignIconsExclusionsModule;
}
