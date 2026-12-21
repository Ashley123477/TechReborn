/*
 * This file is part of TechReborn, licensed under the MIT License (MIT).
 *
 * Copyright (c) 2020 TechReborn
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

package techreborn.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterBlockStateModels;
import net.neoforged.neoforge.client.event.RegisterItemModelsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterSelectItemModelPropertyEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.jspecify.annotations.Nullable;
import reborncore.client.ClientJumpEvent;
import reborncore.client.gui.GuiBase;
import reborncore.client.multiblock.MultiblockRenderer;
import techreborn.TechReborn;
import techreborn.client.events.ClientJumpHandler;
import techreborn.client.events.StackToolTipHandler;
import techreborn.client.keybindings.KeyBindings;
import techreborn.client.render.ActiveProperty;
import techreborn.client.render.ItemBucketModel;
import techreborn.client.render.ItemCellModel;
import techreborn.client.render.MachineCasingModel;
import techreborn.client.render.entitys.CableCoverRenderer;
import techreborn.client.render.entitys.NukeRenderer;
import techreborn.client.render.entitys.StorageUnitRenderer;
import techreborn.client.render.entitys.TurbineRenderer;
import techreborn.init.TRBlockEntities;
import techreborn.init.TRContent;


@Mod(value = TechReborn.MOD_ID, dist = Dist.CLIENT)
public class TechRebornClient {

	public TechRebornClient(IEventBus modBus) {
		modBus.addListener(RegisterBlockStateModels.class, event ->
			event.registerDefinition(MachineCasingModel.Definition.ID, MachineCasingModel.Definition.CODEC));
		modBus.addListener(RegisterItemModelsEvent.class, event -> {
			event.register(ItemCellModel.ID, ItemCellModel.Unbaked.CODEC);
			event.register(ItemBucketModel.ID, ItemBucketModel.Unbaked.CODEC);
		});
		modBus.addListener(RegisterSelectItemModelPropertyEvent.class, event ->
			event.register(ActiveProperty.ID, ActiveProperty.TYPE));
		modBus.addListener(KeyBindings::registerKeys);
		modBus.addListener(ClientboundPacketHandlers::register);
		modBus.addListener(RegisterMenuScreensEvent.class, ClientGuiType::registerScreens);
		modBus.addListener(TechRebornClient::registerRenderers);
		modBus.addListener(FMLClientSetupEvent.class, event -> event.enqueueWork(TechRebornClient::setup));

		NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> {
			while (KeyBindings.suitNightVision.consumeClick()) {
				KeyBindings.handleSuitNVToggle();
			}
			while (KeyBindings.quantumSuitSprint.consumeClick()) {
				KeyBindings.handleQuantumSuitSprintToggle();
			}
		});

		ClientJumpEvent.EVENT.register(new ClientJumpHandler());
	}

	private static void setup() {
		StackToolTipHandler.setup();

		GuiBase.wrenchStack = new ItemStackTemplate(TRContent.WRENCH);
		GuiBase.fluidCellProvider = fluid -> TRContent.Cells.getCellByFluid(fluid).getStack();

		// TODO 26.1: ChunkSectionLayerMap / BlockRenderLayerMap removed — render layers now defined in model JSON files
		// Arrays.stream(TRContent.Cables.values()).forEach(cable -> ChunkSectionLayerMap.putBlock(cable.block, ChunkSectionLayer.CUTOUT));
		// ChunkSectionLayerMap.putBlock(TRContent.Machine.LAMP_INCANDESCENT.block, ChunkSectionLayer.CUTOUT);
		// ChunkSectionLayerMap.putBlock(TRContent.Machine.LAMP_LED.block, ChunkSectionLayer.CUTOUT);
		// ChunkSectionLayerMap.putBlock(TRContent.Machine.ALARM.block, ChunkSectionLayer.CUTOUT);
		// ChunkSectionLayerMap.putBlock(TRContent.RUBBER_SAPLING, ChunkSectionLayer.CUTOUT);
		// ChunkSectionLayerMap.putBlock(TRContent.REINFORCED_GLASS, ChunkSectionLayer.CUTOUT);
		// ChunkSectionLayerMap.putBlock(TRContent.Machine.RESIN_BASIN.block, ChunkSectionLayer.CUTOUT);
		// ChunkSectionLayerMap.putBlock(TRContent.POTTED_RUBBER_SAPLING, ChunkSectionLayer.CUTOUT);
		// ChunkSectionLayerMap.putBlock(TRContent.Machine.FISHING_STATION.block, ChunkSectionLayer.CUTOUT);
		// ChunkSectionLayerMap.putBlock(TRContent.RUBBER_LEAVES, ChunkSectionLayer.CUTOUT);
		// for (ModFluids fluid : ModFluids.values()) {
		// 	ChunkSectionLayerMap.putFluid(fluid.getFluid(), ChunkSectionLayer.TRANSLUCENT);
		// 	ChunkSectionLayerMap.putFluid(fluid.getFlowingFluid(), ChunkSectionLayer.TRANSLUCENT);
		// }

		// TODO 26.1: MachineFaceElementRenderer.BLACKLIST — check if MachineFaceElementRenderer still exists in RebornCore
		// MachineFaceElementRenderer.BLACKLIST.add(Identifier.fromNamespaceAndPath("techreborn", "block/machines/tier2_machines/fishing_station_net"));
		// MachineFaceElementRenderer.BLACKLIST.add(Identifier.fromNamespaceAndPath("techreborn", "block/machines/tier2_machines/fishing_station_net_side"));
	}

	private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerBlockEntityRenderer(TRBlockEntities.INDUSTRIAL_GRINDER, MultiblockRenderer::new);
		event.registerBlockEntityRenderer(TRBlockEntities.FUSION_CONTROL_COMPUTER, MultiblockRenderer::new);
		event.registerBlockEntityRenderer(TRBlockEntities.INDUSTRIAL_BLAST_FURNACE, MultiblockRenderer::new);
		event.registerBlockEntityRenderer(TRBlockEntities.VACUUM_FREEZER, MultiblockRenderer::new);
		event.registerBlockEntityRenderer(TRBlockEntities.FLUID_REPLICATOR, MultiblockRenderer::new);
		event.registerBlockEntityRenderer(TRBlockEntities.INDUSTRIAL_SAWMILL, MultiblockRenderer::new);
		event.registerBlockEntityRenderer(TRBlockEntities.DISTILLATION_TOWER, MultiblockRenderer::new);
		event.registerBlockEntityRenderer(TRBlockEntities.IMPLOSION_COMPRESSOR, MultiblockRenderer::new);
		event.registerBlockEntityRenderer(TRBlockEntities.GREENHOUSE_CONTROLLER, MultiblockRenderer::new);
		event.registerBlockEntityRenderer(TRBlockEntities.NUCLEAR_REACTOR, MultiblockRenderer::new);
		event.registerBlockEntityRenderer(TRBlockEntities.STORAGE_UNIT, StorageUnitRenderer::new);
		event.registerBlockEntityRenderer(TRBlockEntities.CABLE, CableCoverRenderer::new);
		event.registerBlockEntityRenderer(TRBlockEntities.WIND_MILL, TurbineRenderer::new);

		event.registerEntityRenderer(TRContent.ENTITY_NUKE, NukeRenderer::new);
	}

	//Need the item instance in a few places, this makes it easier
	private interface ItemModelPredicateProvider<T extends Item> {

		float call(T item, ItemStack stack, @Nullable ClientLevel world, @Nullable LivingEntity entity, int seed);

		default float unclampedCall(ItemStack stack, @Nullable ClientLevel world, @Nullable LivingEntity entity, int seed) {
			//noinspection unchecked
			return call((T) stack.getItem(), stack, world, entity, seed);
		}

	}
}
