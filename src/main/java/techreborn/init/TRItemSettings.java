/*
 * This file is part of TechReborn, licensed under the MIT License (MIT).
 *
 * Copyright (c) 2024 TechReborn
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package techreborn.init;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.component.Unbreakable;
import net.minecraft.world.level.block.Block;

public class TRItemSettings {
	private static final Unbreakable UNBREAKABLE_HIDE = new Unbreakable(false);

	public static Item.Properties item(String name) {
		return new Item.Properties();
	}

	public static Item.Properties unbreakable(String name) {
		return item(name).component(DataComponents.UNBREAKABLE, UNBREAKABLE_HIDE);
	}

	public static Item.Properties reactorComponent(String name) {
		return item(name);
	}

	public static Item.Properties armor(String name, Holder<ArmorMaterial> material, ArmorItem.Type type) {
		return item(name).durability(type.getDurability(TRArmorMaterials.getDurability(material)));
	}

	public static Item.Properties unbreakableArmor(String name, Holder<ArmorMaterial> material, ArmorItem.Type type) {
		return unbreakable(name).durability(type.getDurability(TRArmorMaterials.getDurability(material)));
	}

	public static Item.Properties unbreakableTool(String name, Tier tier, TagKey<Block> mineable, float attackDamage, float attackSpeed) {
		return unbreakable(name)
			.durability(tier.getUses())
			.component(DataComponents.TOOL, tier.createToolProperties(mineable))
			.attributes(DiggerItem.createAttributes(tier, attackDamage, attackSpeed));
	}

	public static Item.Properties unbreakableSword(String name, Tier tier, float attackDamage, float attackSpeed) {
		return unbreakable(name)
			.durability(tier.getUses())
			.component(DataComponents.TOOL, SwordItem.createToolProperties())
			.attributes(SwordItem.createAttributes(tier, attackDamage, attackSpeed));
	}
}
