package de.deinname.arena;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.potion.PotionType;

import java.util.*;

public class LotteryData {
    public List<ItemStack> amounts = new ArrayList<>();
    public List<EntityType> mobs = new ArrayList<>();
    public List<ItemStack> armors = new ArrayList<>();
    public List<ItemStack> weapons = new ArrayList<>();
    public List<ItemStack> effects = new ArrayList<>();

    public LotteryData() {
        fillAmounts(); fillMobs(); fillArmor(); fillWeapons(); fillEffects();
    }

    private void fillAmounts() {
        amounts.add(getCustomHead("1", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTBhMTllMjNkMjFmMmRiMDYzY2M1NWU5OWFlODc0ZGM4YjIzYmU3NzliZTM0ZTUyZTdjN2I5YTI1In19fQ=="));
        amounts.add(getCustomHead("2", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvY2M1OTZhNDFkYWVhNTFiZTJlOWZlYzdkZTJkODkwNjhlMmZhNjFjOWQ1N2E4YmRkZTQ0YjU1OTM3YjYwMzcifX19"));
        amounts.add(getCustomHead("3", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYjg1ZDRmZGE1NmJmZWI4NTEyNDQ2MGZmNzJiMjUxZGNhOGQxZGViNjU3ODA3MGQ2MTJiMmQzYWRiZjVhOCJ9fX0="));
        amounts.add(getCustomHead("4", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMzg1MmEyNWZlNjljYTg2ZmI5ODJmYjNjYzdhYzk3OTNmNzM1NmI1MGI5MmNiMGUxOTNkNmI0NjMyYTliZDYyOSJ9fX0="));
        amounts.add(getCustomHead("5", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNzRlZTdkOTU0ZWIxNGE1Y2NkMzQ2MjY2MjMxYmY5YTY3MTY1MjdiNTliYmNkNzk1NmNlZjA0YTlkOWIifX19"));
        amounts.add(getCustomHead("6", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMjY4MmEzYWU5NDgzNzRlMDM3ZTNkN2RkNjg3ZDU5ZDE4NWRkMmNjOGZjMDlkZmViNDJmOThmOGQyNTllNWMzIn19fQ=="));
        amounts.add(getCustomHead("7", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNGVhMzBjMjRjNjBiM2JjMWFmNjU4ZWY2NjFiNzcxYzQ4ZDViOWM5ZTI4MTg4Y2Y5ZGU5ZjgzMjQyMmU1MTAifX19"));
        amounts.add(getCustomHead("8", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNjZhYmFmZDAyM2YyMzBlNDQ4NWFhZjI2ZTE5MzY4ZjU5ODBkNGYxNGE1OWZjYzZkMTFhNDQ2Njk5NDg5MiJ9fX0="));
        amounts.add(getCustomHead("9", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOGQ3OTEwZTEwMzM0Zjg5MGE2MjU0ODNhYzBjODI0YjVlNGExYTRiMTVhOTU2MzI3YTNlM2FlNDU4ZDllYTQifX19"));
        amounts.add(getCustomHead("10", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOTExNWE4ODYxZDY1NTdkMjg3M2ZlYzgyMzI3ZWExZDQ2NDNlMmZmMTkxZGJmMWVmOTE5Zjk0YTU0NSJ9fX0="));
        amounts.add(getCustomHead("11", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYjRiYzk1ZmJlZDUzNWY1Yzk0NmI4NmQ5ODE2ZGE0NTFlNGY2NjIyMTY4NDBiOGUwZmRiN2Q0MWI0ZDQ5ODAifX19"));
        amounts.add(getCustomHead("12", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZGI0ZWI1ZjhlMWY2ZDJhZGFkMmZlMTcxMmY5YmRkMjQ4OTlkZWNmOTU3ZmFkZWMxMWIyZDhmOGZhYTVhN2QifX19"));
        amounts.add(getCustomHead("13", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMmUyMGEyMTJkOWE2OTRhOWIxMGNhNzY0NTFhZGU0NDFlMWRkMzk0YjQ3MzYzYmY1ZWQ1M2ZkZmM2YTdlNTYifX19"));
        amounts.add(getCustomHead("14", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNWY1NmIxOTM1MjJlOTUzM2YyMWJiYjViNGZlOWQyNjMyYWFjYTE5NTY3NWFjYTUzMGNiMWFkNzdiNmVmNmJiIn19fQ=="));
        amounts.add(getCustomHead("15", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNjNmMTJmMTIzNWZkZTJhYTZhZTlhYTFhZjVjYzNhNDJmZGU4YTljOTI2OGZjNmNhZWUyNDE5ZTgzMzU2ZWUifX19"));
        amounts.add(getCustomHead("16", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZDhmZTQ2YWY0OGVjY2FkYjFmNzU3MmUzZmViOGRlYTg4YTkyZjQ1NzdkM2NhNmY2ZjdmZGVkYWJhYmZmMmYifX19"));
        amounts.add(getCustomHead("17", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNTAwYWUyOGQ0NDhlMWE0NzNiZDIyZmUzMWNmOTYzYmI5YWQ2ZWUxNjhhZWU5ZjA5OTdiYTcxZTgxNjdlZiJ9fX0="));
        amounts.add(getCustomHead("18", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZGU5YmFhN2U3OWU3MzA2ZmUyNjJhYjQ2YWY2MWE4YjNlYmYzYzUxMDM5NTU1MTIyNjM3MDM0MTI4OWQ5MmYifX19"));
        amounts.add(getCustomHead("19", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTI5ZWE2YjlmNzE3YTM3MDNjNzJkYWJkOGY5ZTk4M2Q0NGY0MTM3MjJkZDEzMzhkZjM5NzlhOTZiYmI4OGUifX19"));
        amounts.add(getCustomHead("20", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNzNmZDVlOTA1NWMyNjU4NjQ4NmY1Y2NlZWVkYzM3NTFhZmJkOTdkMDMwYjliNTdiM2IyMzUyMzZmODNlNCJ9fX0="));

        Collections.shuffle(amounts);
    }

    private ItemStack getCustomHead(String name, String base64) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        meta.displayName(net.kyori.adventure.text.Component.text("§eAnzahl: " + name));
        try {
            PlayerProfile profile = Bukkit.createProfile(UUID.randomUUID());
            profile.setProperty(new ProfileProperty("textures", base64));
            meta.setPlayerProfile(profile);
        } catch (Exception e) {}

        head.setItemMeta(meta);
        head.setAmount(1);

        return head;
    }

    private void fillMobs() {
        Set<EntityType> bl = Set.of(EntityType.ENDER_DRAGON, EntityType.WITHER, EntityType.WARDEN);
        Set<EntityType> aggro = Set.of(EntityType.ZOMBIFIED_PIGLIN, EntityType.IRON_GOLEM,  EntityType.WOLF, EntityType.POLAR_BEAR, EntityType.BEE, EntityType.PANDA, EntityType.LLAMA);

        for (EntityType type : EntityType.values()) {
            if (type.getEntityClass() == null || !type.isSpawnable() || bl.contains(type)) continue;
            boolean isMonster = org.bukkit.entity.Monster.class.isAssignableFrom(type.getEntityClass());
            boolean isSlime = org.bukkit.entity.Slime.class.isAssignableFrom(type.getEntityClass());
            if (isMonster || isSlime || aggro.contains(type)) mobs.add(type);
        }
    }

    private void fillArmor() {
        armors.add(new ItemStack(Material.BARRIER));
        armors.add(new ItemStack(Material.LEATHER_CHESTPLATE));
        armors.add(new ItemStack(Material.CHAINMAIL_CHESTPLATE));
        armors.add(new ItemStack(Material.GOLDEN_CHESTPLATE));
        armors.add(new ItemStack(Material.IRON_CHESTPLATE));
        armors.add(new ItemStack(Material.DIAMOND_CHESTPLATE));
        ItemStack netherite = new ItemStack(Material.NETHERITE_CHESTPLATE);
        netherite.addEnchantment(Enchantment.PROTECTION, 4);
        armors.add(netherite);
        armors.add(new ItemStack(Material.TURTLE_HELMET));
    }

    private void fillWeapons() {
        weapons.add(new ItemStack(Material.WOODEN_SWORD));
        weapons.add(new ItemStack(Material.NETHERITE_SWORD));
        weapons.add(new ItemStack(Material.BOW));
        weapons.add(new ItemStack(Material.CROSSBOW));
        weapons.add(new ItemStack(Material.FLINT_AND_STEEL));

        ItemStack trident = new ItemStack(Material.TRIDENT);
        trident.addEnchantment(Enchantment.LOYALTY, 3);
        weapons.add(trident);

        ItemStack mace = new ItemStack(Material.MACE);
        try {
            Enchantment windBurst = Registry.ENCHANTMENT.get(NamespacedKey.minecraft("wind_burst"));
            if (windBurst != null) {
                mace.addEnchantment(windBurst, 3);
            }
        } catch (Exception e) {
        }
        weapons.add(mace);

        weapons.add(createPotion(PotionType.HARMING, 16));
        weapons.add(new ItemStack(Material.TNT, 64));
        weapons.add(new ItemStack(Material.LAVA_BUCKET));
    }

    private void fillEffects() {
        PotionType[] types = {
                PotionType.SWIFTNESS,
                PotionType.STRENGTH,
                PotionType.REGENERATION,
                PotionType.FIRE_RESISTANCE,
                PotionType.LEAPING,
                PotionType.SLOWNESS,
                PotionType.WEAKNESS,
                PotionType.POISON,
                PotionType.TURTLE_MASTER
        };
        for(PotionType t : types) effects.add(createPotion(t, 1));
    }

    private ItemStack createPotion(PotionType type, int amount) {
        ItemStack pot = new ItemStack(type == PotionType.HARMING ? Material.SPLASH_POTION : Material.POTION, amount);
        PotionMeta meta = (PotionMeta) pot.getItemMeta();

        meta.setBasePotionType(type);

        pot.setItemMeta(meta);
        return pot;
    }
}