package pl.karatiodev.cases.manager;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import pl.karatiodev.cases.CasePlugin;
import pl.karatiodev.cases.cases.CaseData;
import pl.karatiodev.cases.cases.CaseLocation;
import pl.karatiodev.cases.cases.CaseReward;
import pl.karatiodev.cases.utilities.CaseItemUtility;

import java.util.*;
import java.util.regex.Pattern;

@RequiredArgsConstructor
public class CaseManager {

    private final CasePlugin plugin;
    private final Map<String, CaseData> cases = new LinkedHashMap<>();

    @Getter
    private boolean loadedSuccessfully = false;

    @Getter
    private final RewardManager rewardManager = new RewardManager();

    private static final Pattern CASE_ID_PATTERN = Pattern.compile("^[a-zA-Z0-9_-]{1,32}$");

    public boolean isValidId(String id) {
        return id != null && CASE_ID_PATTERN.matcher(id).matches();
    }

    public void load(){
        loadedSuccessfully = false;

        Map<String, CaseData> loadedCases = new LinkedHashMap<>();

        Map<String, CaseData> configuredCases = plugin.getConfigs().getCasesConfig().getCases();
        if(configuredCases == null){
            plugin.getLogger().severe("Could not load cases.yml!");
            return;
        }

        for(Map.Entry<String, CaseData> entry : configuredCases.entrySet()){
            String id = normalizeId(entry.getKey());
            CaseData data = entry.getValue();

            if(id.isBlank() || data == null){
                plugin.getLogger().severe("Invalid case entry: " + entry.getKey());
                return;
            }

            if(loadedCases.containsKey(id)){
                plugin.getLogger().severe("Duplicated case ID: " + id);
                return;
            }

            if(data.getLocation() == null || data.getLocation().getWorld() == null || data.getBlockType() == null || !data.getBlockType().isBlock() || data.getBlockType().isAir()){
                plugin.getLogger().severe("Invalid case data: " + id);
                return;
            }

            data.setId(id);

            if(data.getRewards() == null) data.setRewards(new ArrayList<>());

            loadedCases.put(id, data);
        }

        cases.clear();
        cases.putAll(loadedCases);

        loadedSuccessfully = true;
    }

    public void save(){
        if(!loadedSuccessfully){
            plugin.getLogger().severe("Savind cases blocked beacuse configuration loading failed!");
            return;
        }

        Map<String, CaseData> configCases = plugin.getConfigs().getCasesConfig().getCases();
        configCases.clear();

        for(Map.Entry<String, CaseData> entry : cases.entrySet()){
            configCases.put(entry.getKey(), entry.getValue());
        }

        plugin.getConfigs().getCasesConfig().save();
    }

    public CaseData create(String id, String displayName, Material blockType, Location location){
        if(!loadedSuccessfully) return null;
        if(blockType == null || !blockType.isBlock() || blockType.isAir()) return null;
        if (location == null || location.getWorld() == null) return null;
        if (!isValidId(id)) return null;

        String normalizedId = normalizeId(id);

        if(cases.containsKey(normalizedId)) return null;
        if(findByLocation(location) != null) return null;

        CaseData caseData = new CaseData();

        caseData.setId(normalizedId);
        caseData.setDisplayName(displayName);
        caseData.setBlockType(blockType);
        caseData.setLocation(new CaseLocation(location));
        caseData.setRewards(new ArrayList<>());

        cases.put(normalizedId, caseData);

        save();

        return caseData;
    }

    public boolean delete(String id){
        if(!loadedSuccessfully) return false;

        String normalizedId = normalizeId(id);

        if(!cases.containsKey(normalizedId)) return false;
        cases.remove(normalizedId);

        save();

        return true;
    }

    public boolean exists(String id){
        return id != null && cases.containsKey(normalizeId(id));
    }

    public CaseData get(String id){
        if(id == null) return null;

        return cases.get(normalizeId(id));
    }

    public Collection<CaseData> getCases(){
        return cases.values();
    }

    public CaseData findByLocation(Location location){
        if(location == null) return null;

        for(CaseData caseData : cases.values()){
            CaseLocation caseLocation = caseData.getLocation();
            if(caseLocation == null) continue;
            if(caseLocation.matches(location)) return caseData;
        }

        return null;
    }

    public CaseData findByBlock(Block block){
        if(block == null) return null;

        return findByLocation(block.getLocation());
    }

    public boolean move(String id, Location newLocation){
        if(!loadedSuccessfully) return false;

        CaseData caseData = get(id);
        if(caseData == null || newLocation == null || newLocation.getWorld() == null) return false;

        CaseData existing = findByLocation(newLocation);
        if(existing != null && existing != caseData) return false;

        caseData.setLocation(new CaseLocation(newLocation));

        save();
        return true;
    }

    public CaseReward rollReward(String id){
        CaseData caseData = get(id);
        if(caseData == null) return null;

        return rewardManager.roll(caseData);
    }

    public CaseReward rollReward(CaseData caseData){
        return rewardManager.roll(caseData);
    }

    public ItemStack createRewardDisplay(CaseReward reward){
        if(reward == null || reward.getItem() == null) return null;

        return CaseItemUtility.createDisplayReward(reward.getItem(), reward.getChance());
    }

    public ItemStack createKey(String id){
        CaseData caseData = get(id);
        if(caseData == null) return null;

        return CaseItemUtility.createKey(caseData);
    }

    public boolean isCorrectKey(ItemStack item, CaseData caseData){
        return CaseItemUtility.isKeyForCase(item, caseData);
    }

    public boolean consumeKey(Player player, CaseData caseData){
        if(player == null || caseData == null) return false;

        for(ItemStack item : player.getInventory().getContents()){
            if(!isCorrectKey(item, caseData)) continue;

            CaseItemUtility.consumeOne(item);

            player.updateInventory();
            return true;
        }

        return false;
    }

    public boolean hasKey(Player player, CaseData caseData){
        if(player == null || caseData == null) return false;

        for(ItemStack item : player.getInventory().getContents()){
            if(isCorrectKey(item, caseData)) return true;
        }

        return false;
    }

    private String normalizeId(String id){
        if(id == null) return "";

        return id.trim().toLowerCase(Locale.ROOT);
    }
}
