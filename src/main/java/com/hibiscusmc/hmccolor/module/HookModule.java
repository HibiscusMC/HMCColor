package com.hibiscusmc.hmccolor.module;

import com.hibiscusmc.hmccolor.hook.Hook;
import com.hibiscusmc.hmccolor.hook.hibiscuscommons.HibiscusCommonsHook;
import team.unnamed.inject.AbstractModule;

public class HookModule extends AbstractModule {

    @Override
    public void configure() {
        multibind(Hook.class)
                .asSet()
                .to(HibiscusCommonsHook.class);
    }
}
