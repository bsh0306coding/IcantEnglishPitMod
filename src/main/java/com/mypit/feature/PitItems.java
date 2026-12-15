package com.mypit.feature;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

/** 미스틱 아이템에 붙어 있는 정보(인챈트, 남은 수명)를 읽는다. */
public final class PitItems {
    private static final int COMPOUND = 10;

    private PitItems() {}

    private static NBTTagCompound attributes(ItemStack stack) {
        if (stack == null || !stack.hasTagCompound()) return null;
        NBTTagCompound tag = stack.getTagCompound();
        return tag.hasKey("ExtraAttributes", COMPOUND) ? tag.getCompoundTag("ExtraAttributes") : null;
    }

    public static int enchantLevel(ItemStack stack, String key) {
        NBTTagCompound attributes = attributes(stack);
        if (attributes == null) return 0;
        NBTTagList enchants = attributes.getTagList("CustomEnchants", COMPOUND);
        for (int i = 0; i < enchants.tagCount(); i++) {
            NBTTagCompound enchant = enchants.getCompoundTagAt(i);
            if (key.equals(enchant.getString("Key"))) return enchant.getInteger("Level");
        }
        return 0;
    }

    /** 인챈트된 미스틱의 남은 수명. 미스틱이 아니면 -1. */
    public static int lives(ItemStack stack) {
        NBTTagCompound attributes = attributes(stack);
        if (attributes == null || attributes.getInteger("MaxLives") <= 0) return -1;
        if (attributes.getTagList("CustomEnchants", COMPOUND).tagCount() == 0) return -1;
        return attributes.getInteger("Lives");
    }
}
