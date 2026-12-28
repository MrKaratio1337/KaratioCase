package pl.karatiodev.cases;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import pl.karatiodev.cases.commands.CaseCommand;
import pl.karatiodev.cases.config.Configs;
import pl.karatiodev.cases.listeners.CaseInventoryListener;
import pl.karatiodev.cases.listeners.UpdateListener;
import pl.karatiodev.cases.manager.AnimationManager;
import pl.karatiodev.cases.manager.CaseEditorManager;
import pl.karatiodev.cases.manager.CaseManager;

import java.util.logging.Level;

public class CasePlugin extends JavaPlugin {

    @Getter
    private static CasePlugin instance;

    @Getter
    private Configs configs;

    @Getter
    private CaseManager caseManager;

    @Getter
    private AnimationManager animationManager;

    @Getter
    private CaseEditorManager caseEditorManager;

    @Getter
    private UpdateChecker updateChecker;

    @Override
    public void onEnable() {
        instance = this;

        try{
            this.configs = new Configs(this);

            this.caseManager = new CaseManager(this);
            this.caseManager.load();
        } catch (RuntimeException e){
            getLogger().log(Level.SEVERE, "Failed to load configuration files. Disabling KaratioCase.", e);
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        if (!caseManager.isLoadedSuccessfully()) {
            getLogger().severe("Invalid cases.yml. Disabling KaratioCase.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        this.animationManager = new AnimationManager(this);
        this.caseEditorManager = new CaseEditorManager(this);

        this.updateChecker = new UpdateChecker(this);
        updateChecker.checkForUpdates();

        this.registerCommands();
        this.registerListeners();

        getLogger().info("KaratioCase enabled. Loaded " + caseManager.getCases().size() + " cases.");
    }

    @Override
    public void onDisable() {
        if(animationManager != null) animationManager.shutdown();

        instance = null;
    }

    private void registerCommands(){
        this.getCommand("karatiocase").setExecutor(new CaseCommand(this));
        this.getCommand("karatiocase").setTabCompleter(new CaseCommand(this));
    }

    private void registerListeners(){
        PluginManager pluginManager = Bukkit.getPluginManager();

        pluginManager.registerEvents(new UpdateListener(this), this);
        pluginManager.registerEvents(new CaseInventoryListener(this), this);
    }
}
