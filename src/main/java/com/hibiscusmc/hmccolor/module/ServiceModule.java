package com.hibiscusmc.hmccolor.module;

import com.hibiscusmc.hmccolor.service.CommandService;
import com.hibiscusmc.hmccolor.service.MenuService;
import com.hibiscusmc.hmccolor.service.Service;
import team.unnamed.inject.AbstractModule;

public class ServiceModule extends AbstractModule {

    @Override
    protected void configure() {
        multibind(Service.class)
                .asSet()
                .to(MenuService.class)
                .to(CommandService.class);
    }
}
