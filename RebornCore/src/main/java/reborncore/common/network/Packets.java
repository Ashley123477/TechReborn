/*
 * This file is part of RebornCore, licensed under the MIT License (MIT).
 *
 * Copyright (c) 2024 TeamReborn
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

package reborncore.common.network;

import reborncore.common.network.clientbound.ChunkSyncPayload;
import reborncore.common.network.clientbound.CustomDescriptionPayload;
import reborncore.common.network.clientbound.FluidConfigSyncPayload;
import reborncore.common.network.clientbound.QueueItemStacksPayload;
import reborncore.common.network.clientbound.ScreenHandlerUpdatePayload;
import reborncore.common.network.clientbound.SlotSyncPayload;
import reborncore.common.network.serverbound.ChunkLoaderRequestPayload;
import reborncore.common.network.serverbound.FluidConfigSavePayload;
import reborncore.common.network.serverbound.FluidIoSavePayload;
import reborncore.common.network.serverbound.IoSavePayload;
import reborncore.common.network.serverbound.SetRedstoneStatePayload;
import reborncore.common.network.serverbound.SlotConfigSavePayload;
import reborncore.common.network.serverbound.SlotSavePayload;

public class Packets {
	public static void register() {
		clientbound();
		serverbound();
	}

	private static void clientbound() {
		NetworkManager.registerClientbound(ChunkSyncPayload.ID, ChunkSyncPayload.PACKET_CODEC);
		NetworkManager.registerClientbound(CustomDescriptionPayload.ID, CustomDescriptionPayload.PACKET_CODEC);
		NetworkManager.registerClientbound(FluidConfigSyncPayload.ID, FluidConfigSyncPayload.PACKET_CODEC);
		NetworkManager.registerClientbound(QueueItemStacksPayload.ID, QueueItemStacksPayload.PACKET_CODEC);
		NetworkManager.registerClientbound(ScreenHandlerUpdatePayload.ID, ScreenHandlerUpdatePayload.PACKET_CODEC);
		NetworkManager.registerClientbound(SlotSyncPayload.ID, SlotSyncPayload.PACKET_CODEC);
	}

	private static void serverbound() {
		NetworkManager.registerServerbound(ChunkLoaderRequestPayload.ID, ChunkLoaderRequestPayload.PACKET_CODEC);
		NetworkManager.registerServerbound(FluidConfigSavePayload.ID, FluidConfigSavePayload.PACKET_CODEC);
		NetworkManager.registerServerbound(FluidIoSavePayload.ID, FluidIoSavePayload.PACKET_CODEC);
		NetworkManager.registerServerbound(IoSavePayload.ID, IoSavePayload.PACKET_CODEC);
		NetworkManager.registerServerbound(SetRedstoneStatePayload.ID, SetRedstoneStatePayload.CODEC);
		NetworkManager.registerServerbound(SlotConfigSavePayload.ID, SlotConfigSavePayload.PACKET_CODEC);
		NetworkManager.registerServerbound(SlotSavePayload.ID, SlotSavePayload.PACKET_CODEC);
	}
}
