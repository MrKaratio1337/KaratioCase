package pl.karatiodev.cases.config;

import eu.okaeri.configs.OkaeriConfig;
import lombok.Getter;

@Getter
public class MessagesConfig extends OkaeriConfig {

    private String caseExist = "<red>Case with ID <yellow>%id%</yellow> exists";
    private String errorCreate = "<red>Failed to create case.";
    private String caseCreated = "<green>Case created with ID <yellow>%id%</yellow>. Block: <yellow>%type%";
    private String caseNotFound = "<red>Case with ID <yellow>%id%</yellow> not found.";
    private String caseDeleted = "<green>Case with ID <yellow>%id%</yellow> deleted.";
    private String positionCantChanged = "<red>Failed to change the case position.";
    private String positionChanged = "<green>Case position with ID <yellow>%id%</yellow> changed.";
    private String noChests = "<red>No configured chests.";
    private String outOfBound = "<red>Amount must be in 1 to 2304";
    private String cantCreateKey = "<red>Failed to create the key.";
    private String keyGived = "<green>Transferred <yellow>%amount%</yellow> for keys <yellow>%id%</yellow> to <yellow>%player%</yellow>";
    private String keyAllGived = "<green>Transferred <yellow>%amount%</yellow> for keys <yellow>%id%</yellow> to all players";
    private String configReload = "<green>Configuration reloaded.";
    private String animationRunning = "<red>Animation is running";
    private String caseEmpty = "<red>That case is empty";
    private String noKey = "<red>You do not have key";
    private String rewardSaved = "<green>Rewards saved.";
    private String changesCancelled = "<red>Changes cancelled.";
    private String editing = "<red>You are now in editing session";
    private String animationDisabled = "<red>Animation disabled";
    private String handEmpty = "<red>Your hand cant be empty.";
    private String playerOffline = "<red>Player with name <yellow>%player%</yellow> is offline.";
    private String editorInventoryFull = "<red>Editor inventory is full!";
    private String caseIsEditingNow = "<red>Another administrator is editing this case!";
    private String cantDeleteCaseWhileEditing = "<red>You cannot delete a case while it is being edited!";
    private String sessionIsActive = "<red>Close all case editors before reloading!";
    private String blockMustBePlaceable = "<red>You must hold a block in your hand!";
    private String invalidPattern = "<red>Invalid case ID! Use letters, numbers, _ or - (1-32 characters).";
    private String caseAlreadyInLocation = "<red>There is already a case at this location!";
}
