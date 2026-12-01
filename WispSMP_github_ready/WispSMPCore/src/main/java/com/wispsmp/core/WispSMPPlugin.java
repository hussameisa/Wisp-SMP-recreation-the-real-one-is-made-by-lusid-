package com.wispsmp.core;

import com.wispsmp.core.commands.WispCommand;
import com.wispsmp.core.gui.KnowledgeBookGUI;
import com.wispsmp.core.gui.RestrictorGUI;
import com.wispsmp.core.items.CustomItemManager;
import com.wispsmp.core.listeners.GameMechanicsListener;
import com.wispsmp.core.managers.IndexManager;
import com.wispsmp.core.managers.LivesManager;
import com.wispsmp.core.managers.PedestalManager;
import com.wispsmp.core.managers.RestrictorManager;
import com.wispsmp.core.managers.SnorlaxManager;
import com.wispsmp.core.managers.TwinManager;
import com.wispsmp.core.world.MultiDimensionManager;
import com.wispsmp.core.world.PortDimensionManager;
import org.bukkit.plugin.java.JavaPlugin;

public class WispSMPPlugin extends JavaPlugin {
    private static WispSMPPlugin instance;
    private LivesManager livesManager;
    private PortDimensionManager portDimensionManager;
    private MultiDimensionManager multiDimensionManager;
    private CustomItemManager customItemManager;
    private PedestalManager pedestalManager;
    private RestrictorManager restrictorManager;
    private TwinManager twinManager;
    private SnorlaxManager snorlaxManager;
    private IndexManager indexManager;
    private KnowledgeBookGUI knowledgeBookGUI;
    private RestrictorGUI restrictorGUI;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        this.livesManager = new LivesManager(this);
        this.portDimensionManager = new PortDimensionManager(this);
        this.multiDimensionManager = new MultiDimensionManager(this);
        this.customItemManager = new CustomItemManager(this);
        this.pedestalManager = new PedestalManager(this);
        this.restrictorManager = new RestrictorManager(this);
        this.twinManager = new TwinManager(this);
        this.snorlaxManager = new SnorlaxManager(this);
        this.indexManager = new IndexManager(this);
        this.knowledgeBookGUI = new KnowledgeBookGUI(this);
        this.restrictorGUI = new RestrictorGUI(this);

        this.portDimensionManager.initPortDimension();
        this.multiDimensionManager.initDimensions();

        getServer().getPluginManager().registerEvents(new GameMechanicsListener(this), this);
        getServer().getPluginManager().registerEvents(this.knowledgeBookGUI, this);
        getServer().getPluginManager().registerEvents(this.restrictorManager, this);
        getServer().getPluginManager().registerEvents(this.snorlaxManager, this);
        getServer().getPluginManager().registerEvents(this.indexManager, this);
        getServer().getPluginManager().registerEvents(this.restrictorGUI, this);
        getServer().getPluginManager().registerEvents(this.multiDimensionManager, this);
        getServer().getPluginManager().registerEvents(this.pedestalManager, this);

        WispCommand cmd = new WispCommand(this);
        getCommand("wisp").setExecutor(cmd);
        getCommand("wisp").setTabCompleter(cmd);
        getCommand("twins").setExecutor(cmd);
        getCommand("restrictorgui").setExecutor(cmd);

        this.livesManager.startHudSyncTask();
        getLogger().info("WispSMPCore v10.0 Final initialized successfully for Paper 1.21.11!");
    }

    @Override
    public void onDisable() {
        if (livesManager != null) livesManager.saveAll();
        if (pedestalManager != null) pedestalManager.savePedestals();
        if (restrictorManager != null) restrictorManager.saveRestrictors();
        if (indexManager != null) indexManager.restoreAllStolenItems();
    }

    public static WispSMPPlugin getInstance() { return instance; }
    public LivesManager getLivesManager() { return livesManager; }
    public PortDimensionManager getPortDimensionManager() { return portDimensionManager; }
    public MultiDimensionManager getMultiDimensionManager() { return multiDimensionManager; }
    public CustomItemManager getCustomItemManager() { return customItemManager; }
    public PedestalManager getPedestalManager() { return pedestalManager; }
    public RestrictorManager getRestrictorManager() { return restrictorManager; }
    public TwinManager getTwinManager() { return twinManager; }
    public SnorlaxManager getSnorlaxManager() { return snorlaxManager; }
    public IndexManager getIndexManager() { return indexManager; }
    public KnowledgeBookGUI getKnowledgeBookGUI() { return knowledgeBookGUI; }
    public RestrictorGUI getRestrictorGUI() { return restrictorGUI; }
}
