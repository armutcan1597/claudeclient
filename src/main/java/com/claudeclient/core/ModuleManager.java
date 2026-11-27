package com.claudeclient.core;

import com.claudeclient.modules.HudModules;
import com.claudeclient.modules.UtilityModules;
import com.claudeclient.modules.VisualModules;
import java.util.ArrayList;
import java.util.List;

public final class ModuleManager {
    public static final List<Module> MODULES = new ArrayList<Module>();

    public static void init() {
        HudModules.register(MODULES);
        VisualModules.register(MODULES);
        UtilityModules.register(MODULES);
    }

    private ModuleManager() {}
}
