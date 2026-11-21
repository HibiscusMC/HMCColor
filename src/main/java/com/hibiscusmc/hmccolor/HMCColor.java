package com.hibiscusmc.hmccolor;

import com.hibiscusmc.hmccolor.color.Dyer;
import com.hibiscusmc.hmccolor.color.PaletteRegistry;
import com.hibiscusmc.hmccolor.hook.Hook;
import com.hibiscusmc.hmccolor.item.ItemResolver;
import com.hibiscusmc.hmccolor.menu.ColorMenuFactory;
import com.hibiscusmc.hmccolor.menu.MenuLayout;
import com.hibiscusmc.hmccolor.menu.MenuTracker;
import com.hibiscusmc.hmccolor.module.CommandModule;
import com.hibiscusmc.hmccolor.module.ConfigModule;
import com.hibiscusmc.hmccolor.module.HookModule;
import com.hibiscusmc.hmccolor.module.ServiceModule;
import com.hibiscusmc.hmccolor.service.MenuService;
import com.hibiscusmc.hmccolor.service.Service;
import com.hibiscusmc.hmccolor.util.SchedulerUtil;
import com.hibiscusmc.hmccolor.util.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import team.unnamed.inject.Binder;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Injector;
import team.unnamed.inject.Module;

import java.util.Set;

public final class HMCColor extends JavaPlugin implements Module {

    @Inject
    private Set<Service> services;

    @Inject
    private Set<Hook> hooks;

    @Override
    public void onEnable() {
        Injector injector = Injector.create(this);
        injector.injectMembers(this);

        HMCColorAPI.instance(injector.getInstance(HMCColorAPI.class));

        for (Service service : services) {
            service.start();
        }

        Bukkit.getScheduler().runTask(this, () -> {
            PluginManager plugMan = getServer().getPluginManager();

            for (Hook hook : hooks) {
                if (hook.loadStrategy() != Hook.LoadStrategy.PLUGIN_ENABLE) {
                    hook.registerLoader();
                    continue;
                }

                if (plugMan.getPlugin(hook.dependsOn()) == null) {
                    continue;
                }

                if (!plugMan.isPluginEnabled(hook.dependsOn())) {
                    continue;
                }

                hook.register();
            }
        });
    }

    @Override
    public void onDisable() {
        for (Service service : services) {
            service.stop();
        }

        for (Hook hook : hooks) {
            hook.unregister();
        }
    }

    @Override
    public void configure(Binder binder) {
        binder.bind(HMCColor.class).toInstance(this);
        binder.bind(JavaPlugin.class).to(HMCColor.class);
        binder.bind(Plugin.class).to(HMCColor.class);

        binder.bind(SchedulerUtil.class).to(SchedulerUtil.class);
        binder.bind(TextUtil.class).to(TextUtil.class);

        binder.install(
                new ServiceModule(),
                new CommandModule(),
                new ConfigModule(this),
                new HookModule()
        );

        binder.bind(ItemResolver.class).to(ItemResolver.class);
        binder.bind(Dyer.class).to(Dyer.class);
        binder.bind(PaletteRegistry.class).to(PaletteRegistry.class);
        binder.bind(MenuLayout.class).to(MenuLayout.class);
        binder.bind(MenuTracker.class).to(MenuTracker.class);
        binder.bind(ColorMenuFactory.class).to(ColorMenuFactory.class);
        binder.bind(MenuService.class).to(MenuService.class);
        binder.bind(HMCColorAPI.class).to(HMCColorAPI.class);
    }
}
